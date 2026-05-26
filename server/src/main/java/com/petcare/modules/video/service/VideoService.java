package com.petcare.modules.video.service;

import com.petcare.modules.video.entity.VideoRecord;

/**
 * 视频服务接口，定义视频上传签名生成、视频记录保存、查询和删除等操作。
 */
public interface VideoService {

    /**
     * 生成视频上传签名，用于客户端直传对象存储。
     *
     * @param orderId 订单ID，用于构造上传路径
     * @param userId  用户ID，用于构造上传路径
     * @return 上传签名字符串
     */
    String generateUploadSign(Long orderId, Long userId);

    /**
     * 保存视频记录到数据库。
     *
     * @param orderId  关联的订单ID
     * @param userId   上传用户ID
     * @param videoUrl 视频文件路径
     * @param duration 视频时长（秒）
     * @param size     视频文件大小（字节）
     * @return 保存后的视频记录对象
     */
    VideoRecord saveVideoRecord(Long orderId, Long userId, String videoUrl, Integer duration, Long size);

    /**
     * 根据订单ID查询最新的视频记录。
     *
     * @param orderId 订单ID
     * @return 对应的视频记录，若不存在则返回null
     */
    VideoRecord getVideoByOrderId(Long orderId);

    /**
     * 生成视频临时访问URL，带有签名和过期时间。
     *
     * @param orderId 订单ID
     * @param userId  用户ID（用于权限校验）
     * @return 带签名的临时访问URL
     */
    String generateTempUrl(Long orderId, Long userId);

    /**
     * 根据订单ID删除对应的视频记录。
     *
     * @param orderId 订单ID
     */
    void deleteVideo(Long orderId);
}
