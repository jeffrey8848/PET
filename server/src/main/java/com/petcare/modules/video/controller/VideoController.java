package com.petcare.modules.video.controller;

import com.petcare.common.result.Result;
import com.petcare.modules.video.entity.VideoRecord;
import com.petcare.modules.video.service.VideoService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 视频控制器，提供视频上传签名获取、视频记录保存、视频播放和删除等REST接口。
 * 基础路径：/api/video
 */
@RestController
@RequestMapping("/api/video")
@RequiredArgsConstructor
public class VideoController {

    /** 视频服务 */
    private final VideoService videoService;

    /**
     * 获取视频上传签名，用于客户端直传对象存储。
     *
     * @param request HTTP请求，从中获取当前登录用户ID
     * @param body    请求体，包含orderId（订单ID）
     * @return 上传签名字符串
     */
    @PostMapping("/upload-sign")
    public Result<String> uploadSign(HttpServletRequest request, @RequestBody Map<String, Long> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long orderId = body.get("orderId");
        String sign = videoService.generateUploadSign(orderId, userId);
        return Result.success(sign);
    }

    /**
     * 保存视频记录信息到数据库。
     *
     * @param body    请求体，包含orderId、videoUrl、duration、size
     * @param request HTTP请求，从中获取当前登录用户ID
     * @return 保存后的视频记录
     */
    @PostMapping("/save")
    public Result<VideoRecord> save(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long orderId = Long.valueOf(body.get("orderId").toString());
        String videoUrl = (String) body.get("videoUrl");
        Integer duration = (Integer) body.get("duration");
        Long size = Long.valueOf(body.get("size").toString());
        VideoRecord record = videoService.saveVideoRecord(orderId, userId, videoUrl, duration, size);
        return Result.success(record);
    }

    /**
     * 获取视频播放的临时签名URL。
     *
     * @param orderId 订单ID，路径参数
     * @param request HTTP请求，从中获取当前登录用户ID
     * @return 带签名的临时访问URL
     */
    @GetMapping("/play/{orderId}")
    public Result<String> play(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String url = videoService.generateTempUrl(orderId, userId);
        return Result.success(url);
    }

    /**
     * 根据订单ID删除视频记录。
     *
     * @param orderId 订单ID，路径参数
     * @return 操作结果
     */
    @DeleteMapping("/{orderId}")
    public Result<Void> delete(@PathVariable Long orderId) {
        videoService.deleteVideo(orderId);
        return Result.success();
    }
}
