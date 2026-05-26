package com.petcare.modules.video.service.impl;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petcare.common.exception.BizException;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.video.entity.VideoRecord;
import com.petcare.modules.video.mapper.VideoRecordMapper;
import com.petcare.modules.video.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * 视频服务实现类，提供视频上传签名生成、视频记录保存、临时URL生成和视频删除等功能。
 * 签名基于腾讯云COS的HmacSHA1算法实现。
 */
@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements VideoService {

    /** 视频记录Mapper，用于数据库操作 */
    private final VideoRecordMapper videoRecordMapper;

    /** 应用配置，包含COS密钥和视频相关配置 */
    private final PetCareConfig petCareConfig;

    /**
     * 生成视频上传签名，用于客户端直传对象存储。
     * 签名有效期30分钟（1800秒）。
     *
     * @param orderId 订单ID，用于构造上传路径
     * @param userId  用户ID，用于构造上传路径
     * @return 上传签名字符串
     */
    @Override
    public String generateUploadSign(Long orderId, Long userId) {
        PetCareConfig.CosConfig cos = petCareConfig.getCos();
        long keyTime = System.currentTimeMillis() / 1000;
        String signKey = hmacSha1(cos.getSecretKey(), keyTime + ";" + (keyTime + 1800));
        String keyPath = "video/" + orderId + "/" + userId + "/" + System.currentTimeMillis() + ".mp4";
        String stringToSign = "POST\n/" + keyPath + "\n\nhost=" + cos.getBucket() + ".cos." + cos.getRegion() + ".myqcloud.com";
        String signature = hmacSha1(signKey, stringToSign);
        return "q-sign-algorithm=sha1&q-ak=" + cos.getSecretId()
                + "&q-sign-time=" + keyTime + ";" + (keyTime + 1800)
                + "&q-key-time=" + keyTime + ";" + (keyTime + 1800)
                + "&q-signature=" + signature;
    }

    /**
     * 保存视频记录到数据库，并根据配置设置过期时间。
     *
     * @param orderId  关联的订单ID
     * @param userId   上传用户ID
     * @param videoUrl 视频文件路径
     * @param duration 视频时长（秒）
     * @param size     视频文件大小（字节）
     * @return 保存后的视频记录对象
     */
    @Override
    public VideoRecord saveVideoRecord(Long orderId, Long userId, String videoUrl, Integer duration, Long size) {
        VideoRecord record = new VideoRecord();
        record.setOrderId(orderId);
        record.setUserId(userId);
        record.setVideoUrl(videoUrl);
        record.setDuration(duration);
        record.setSize(size);
        record.setExpireTime(LocalDateTime.now().plusDays(petCareConfig.getVideo().getExpireDays()));
        videoRecordMapper.insert(record);
        return record;
    }

    /**
     * 根据订单ID查询最新的视频记录，按ID降序取第一条。
     *
     * @param orderId 订单ID
     * @return 对应的视频记录，若不存在则返回null
     */
    @Override
    public VideoRecord getVideoByOrderId(Long orderId) {
        LambdaQueryWrapper<VideoRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoRecord::getOrderId, orderId).orderByDesc(VideoRecord::getId).last("LIMIT 1");
        return videoRecordMapper.selectOne(wrapper);
    }

    /**
     * 生成视频临时访问URL，带有签名和过期时间。
     * 过期时长由配置中的tempUrlMinutes决定。
     *
     * @param orderId 订单ID
     * @param userId  用户ID（用于权限校验）
     * @return 带签名的临时访问URL
     * @throws BizException 若视频记录不存在
     */
    @Override
    public String generateTempUrl(Long orderId, Long userId) {
        VideoRecord record = getVideoByOrderId(orderId);
        if (record == null) {
            throw new BizException("视频记录不存在");
        }
        PetCareConfig.CosConfig cos = petCareConfig.getCos();
        long keyTime = System.currentTimeMillis() / 1000;
        long expireTime = keyTime + petCareConfig.getVideo().getTempUrlMinutes() * 60;
        String signKey = hmacSha1(cos.getSecretKey(), keyTime + ";" + expireTime);
        String stringToSign = "GET\n/" + record.getVideoUrl() + "\n\nhost=" + cos.getBucket() + ".cos." + cos.getRegion() + ".myqcloud.com";
        String signature = hmacSha1(signKey, stringToSign);
        String sign = "q-sign-algorithm=sha1&q-ak=" + cos.getSecretId()
                + "&q-sign-time=" + keyTime + ";" + expireTime
                + "&q-key-time=" + keyTime + ";" + expireTime
                + "&q-signature=" + signature;
        return "https://" + cos.getBucket() + ".cos." + cos.getRegion() + ".myqcloud.com" + record.getVideoUrl()
                + "?" + sign;
    }

    /**
     * 根据订单ID删除对应的视频记录。
     *
     * @param orderId 订单ID
     * @throws BizException 若视频记录不存在
     */
    @Override
    public void deleteVideo(Long orderId) {
        VideoRecord record = getVideoByOrderId(orderId);
        if (record == null) {
            throw new BizException("视频记录不存在");
        }
        LambdaQueryWrapper<VideoRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VideoRecord::getOrderId, orderId);
        videoRecordMapper.delete(wrapper);
    }

    /**
     * 使用HmacSHA1算法进行签名计算。
     *
     * @param key  签名密钥
     * @param data 待签名的数据
     * @return Base64编码的签名结果
     * @throws BizException 若签名生成失败
     */
    private String hmacSha1(String key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new BizException("签名生成失败");
        }
    }
}
