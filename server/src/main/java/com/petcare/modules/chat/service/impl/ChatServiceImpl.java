package com.petcare.modules.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petcare.common.constant.RedisConstants;
import com.petcare.common.exception.BizException;
import com.petcare.common.util.RedisUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.chat.entity.ChatMessage;
import com.petcare.modules.chat.mapper.ChatMessageMapper;
import com.petcare.modules.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 聊天服务实现类，提供消息发送、分页查询和消息计数等功能。
 * 消息计数使用Redis缓存以提升性能。
 */
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    /** 聊天消息Mapper，用于数据库操作 */
    private final ChatMessageMapper chatMessageMapper;

    /** Redis工具类，用于缓存操作 */
    private final RedisUtil redisUtil;

    /** 应用配置，包含聊天消息上限等配置 */
    private final PetCareConfig petCareConfig;

    /**
     * 发送聊天消息。先检查消息数量是否达到上限，再计算下一条消息序号，
     * 保存消息到数据库并更新Redis中的消息计数。
     *
     * @param orderId  关联的订单ID
     * @param senderId 发送者用户ID
     * @param content  消息内容
     * @return 保存后的聊天消息对象
     * @throws BizException 若消息数量已达上限
     */
    @Override
    public ChatMessage sendMessage(Long orderId, Long senderId, String content) {
        int count = getMessageCount(orderId);
        if (count >= petCareConfig.getChat().getMaxCount()) {
            throw new BizException("聊天消息数量已达上限");
        }

        LambdaQueryWrapper<ChatMessage> seqWrapper = new LambdaQueryWrapper<>();
        seqWrapper.eq(ChatMessage::getOrderId, orderId).orderByDesc(ChatMessage::getSeq).last("LIMIT 1");
        ChatMessage lastMsg = chatMessageMapper.selectOne(seqWrapper);
        int nextSeq = (lastMsg == null) ? 1 : lastMsg.getSeq() + 1;

        ChatMessage message = new ChatMessage();
        message.setOrderId(orderId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setSeq(nextSeq);
        chatMessageMapper.insert(message);

        String countKey = RedisConstants.CHAT_COUNT_PREFIX + orderId;
        redisUtil.incr(countKey);

        return message;
    }

    /**
     * 分页查询指定订单的聊天消息，按消息序号升序排列。
     *
     * @param orderId 订单ID
     * @param page    页码（从1开始）
     * @param size    每页大小
     * @return 分页结果
     */
    @Override
    public IPage<ChatMessage> getMessages(Long orderId, int page, int size) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getOrderId, orderId).orderByAsc(ChatMessage::getSeq);
        return chatMessageMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 获取指定订单的聊天消息总数。
     * 优先从Redis缓存获取，缓存不存在时从数据库查询并回写缓存。
     *
     * @param orderId 订单ID
     * @return 消息总数
     */
    @Override
    public int getMessageCount(Long orderId) {
        String countKey = RedisConstants.CHAT_COUNT_PREFIX + orderId;
        Object countObj = redisUtil.get(countKey);
        if (countObj != null) {
            return ((Number) countObj).intValue();
        }
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getOrderId, orderId);
        Long dbCount = chatMessageMapper.selectCount(wrapper);
        if (dbCount > 0) {
            redisUtil.set(countKey, dbCount);
        }
        return dbCount.intValue();
    }
}
