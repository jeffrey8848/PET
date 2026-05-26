package com.petcare.modules.chat.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petcare.modules.chat.entity.ChatMessage;

/**
 * 聊天服务接口，定义消息发送、消息分页查询和消息计数等操作。
 */
public interface ChatService {

    /**
     * 发送聊天消息，保存到数据库并更新Redis中的消息计数。
     *
     * @param orderId  关联的订单ID
     * @param senderId 发送者用户ID
     * @param content  消息内容
     * @return 保存后的聊天消息对象
     */
    ChatMessage sendMessage(Long orderId, Long senderId, String content);

    /**
     * 分页查询指定订单的聊天消息，按消息序号升序排列。
     *
     * @param orderId 订单ID
     * @param page    页码（从1开始）
     * @param size    每页大小
     * @return 分页结果
     */
    IPage<ChatMessage> getMessages(Long orderId, int page, int size);

    /**
     * 获取指定订单的聊天消息总数。
     * 优先从Redis缓存获取，缓存不存在时从数据库查询并回写缓存。
     *
     * @param orderId 订单ID
     * @return 消息总数
     */
    int getMessageCount(Long orderId);
}
