package com.petcare.modules.video.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视频记录实体类，对应数据库 video_record 表。
 * 用于存储宠物看护服务中上传的视频信息，包括视频地址、时长、大小和过期时间等。
 */
@Data
@TableName("video_record")
public class VideoRecord {

    /** 视频记录主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的订单ID */
    private Long orderId;

    /** 上传视频的用户ID */
    private Long userId;

    /** 视频文件在对象存储中的路径地址 */
    private String videoUrl;

    /** 视频时长，单位为秒 */
    private Integer duration;

    /** 视频文件大小，单位为字节 */
    private Long size;

    /** 视频过期时间，过期后不可访问 */
    private LocalDateTime expireTime;
}
