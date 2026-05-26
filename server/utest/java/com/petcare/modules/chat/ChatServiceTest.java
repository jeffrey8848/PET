package com.petcare.modules.chat;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petcare.common.constant.RedisConstants;
import com.petcare.common.exception.BizException;
import com.petcare.common.util.RedisUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.chat.entity.ChatMessage;
import com.petcare.modules.chat.mapper.ChatMessageMapper;
import com.petcare.modules.chat.service.impl.ChatServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 聊天服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    /** 被测聊天消息Mapper */
    @Mock
    private ChatMessageMapper chatMessageMapper;

    /** Redis工具Mock */
    @Mock
    private RedisUtil redisUtil;

    /** 应用配置Mock */
    @Mock
    private PetCareConfig petCareConfig;

    /** 被测聊天服务实例 */
    @InjectMocks
    private ChatServiceImpl chatService;

    /**
     * 测试发送消息 - 未超限时应成功发送，设置序号并递增消息计数
     */
    @Test
    void testSendMessage() {
        PetCareConfig.ChatConfig chatConfig = new PetCareConfig.ChatConfig();
        chatConfig.setMaxCount(100);
        when(petCareConfig.getChat()).thenReturn(chatConfig);

        String countKey = RedisConstants.CHAT_COUNT_PREFIX + "1";
        when(redisUtil.get(countKey)).thenReturn(5);
        when(chatMessageMapper.selectOne(any())).thenReturn(null);
        when(chatMessageMapper.insert(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage msg = invocation.getArgument(0);
            msg.setId(1L);
            return 1;
        });
        when(redisUtil.incr(anyString())).thenReturn(6L);

        ChatMessage result = chatService.sendMessage(1L, 10L, "hello");

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        assertEquals(10L, result.getSenderId());
        assertEquals("hello", result.getContent());
        assertEquals(1, result.getSeq());
        verify(chatMessageMapper).insert(any(ChatMessage.class));
        verify(redisUtil).incr(anyString());
    }

    /**
     * 测试发送消息（超出限制） - 消息计数已达上限时应抛出业务异常
     */
    @Test
    void testSendMessage_ExceedLimit() {
        PetCareConfig.ChatConfig chatConfig = new PetCareConfig.ChatConfig();
        chatConfig.setMaxCount(10);
        when(petCareConfig.getChat()).thenReturn(chatConfig);

        String countKey = RedisConstants.CHAT_COUNT_PREFIX + "1";
        when(redisUtil.get(countKey)).thenReturn(10);

        assertThrows(BizException.class, () -> chatService.sendMessage(1L, 10L, "hello"));
    }

    /**
     * 测试分页获取消息列表 - 应返回分页结果
     */
    @Test
    void testGetMessages() {
        Page<ChatMessage> page = new Page<>(1, 10);
        when(chatMessageMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<ChatMessage> result = chatService.getMessages(1L, 1, 10);

        assertNotNull(result);
        verify(chatMessageMapper).selectPage(any(Page.class), any());
    }

    /**
     * 测试获取消息计数 - 应返回Redis中存储的消息数量
     */
    @Test
    void testGetMessageCount() {
        String countKey = RedisConstants.CHAT_COUNT_PREFIX + "1";
        when(redisUtil.get(countKey)).thenReturn(5);

        int count = chatService.getMessageCount(1L);

        assertEquals(5, count);
    }
}
