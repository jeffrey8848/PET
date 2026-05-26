package com.petcare.modules.chat.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天消息实体类，对应数据库 chat_message 表。
 * 用于存储订单相关的聊天消息，包括发送者、内容和消息序号等。
 */
@Data
@TableName("chat_message")
public class ChatMessage {

    /** 消息主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的订单ID */
    private Long orderId;

    /** 消息发送者用户ID */
    private Long senderId;

    /** 消息文本内容 */
    private String content;

    /** 消息序号，用于同一订单下的消息排序 */
    private Integer seq;

    /** 消息创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
