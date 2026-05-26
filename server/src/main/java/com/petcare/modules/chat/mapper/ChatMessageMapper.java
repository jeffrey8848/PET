package com.petcare.modules.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petcare.modules.chat.entity.ChatMessage;

/**
 * 聊天消息Mapper接口，继承MyBatis-Plus的BaseMapper。
 * 提供对 chat_message 表的基础CRUD操作。
 */
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}
