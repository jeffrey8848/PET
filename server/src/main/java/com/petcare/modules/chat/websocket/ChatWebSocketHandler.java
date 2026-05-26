package com.petcare.modules.chat.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petcare.modules.chat.entity.ChatMessage;
import com.petcare.modules.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天WebSocket处理器，处理WebSocket连接的建立、消息接收和连接关闭。
 * 维护订单与WebSocket会话的映射关系，实现同一订单下的实时消息广播。
 */
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    /** 聊天服务，用于保存消息 */
    private final ChatService chatService;

    /** JSON序列化/反序列化工具 */
    private final ObjectMapper objectMapper;

    /** 订单ID到WebSocket会话集合的映射，用于同一订单内的消息广播 */
    private static final ConcurrentHashMap<Long, Set<WebSocketSession>> SESSION_MAP = new ConcurrentHashMap<>();

    /**
     * WebSocket连接建立后的回调，将当前会话加入对应订单的会话集合。
     *
     * @param session WebSocket会话
     * @throws Exception 可能的异常
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long orderId = getOrderId(session);
        SESSION_MAP.computeIfAbsent(orderId, k -> ConcurrentHashMap.newKeySet()).add(session);
    }

    /**
     * 处理接收到的文本消息。解析JSON获取订单ID、发送者ID和内容，
     * 保存消息到数据库，然后广播给同一订单下的其他在线会话。
     *
     * @param session 当前WebSocket会话
     * @param message 接收到的文本消息
     * @throws Exception 可能的异常
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode json = objectMapper.readTree(message.getPayload());
        Long orderId = json.get("orderId").asLong();
        Long senderId = json.get("senderId").asLong();
        String content = json.get("content").asText();

        ChatMessage chatMessage = chatService.sendMessage(orderId, senderId, content);
        String response = objectMapper.writeValueAsString(chatMessage);

        Set<WebSocketSession> sessions = SESSION_MAP.get(orderId);
        if (sessions != null) {
            TextMessage textMessage = new TextMessage(response);
            for (WebSocketSession s : sessions) {
                if (s.isOpen() && !s.getId().equals(session.getId())) {
                    try {
                        s.sendMessage(textMessage);
                    } catch (IOException e) {
                        sessions.remove(s);
                    }
                }
            }
        }
    }

    /**
     * WebSocket连接关闭后的回调，将当前会话从对应订单的会话集合中移除，
     * 若该订单已无在线会话则清除整个映射条目。
     *
     * @param session WebSocket会话
     * @param status  关闭状态
     * @throws Exception 可能的异常
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long orderId = getOrderId(session);
        Set<WebSocketSession> sessions = SESSION_MAP.get(orderId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                SESSION_MAP.remove(orderId);
            }
        }
    }

    /**
     * 从WebSocket会话的URI查询参数中提取订单ID。
     *
     * @param session WebSocket会话
     * @return 订单ID，若未找到则返回0
     */
    private Long getOrderId(WebSocketSession session) {
        String query = session.getUri().getQuery();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] kv = param.split("=");
                if ("orderId".equals(kv[0])) {
                    return Long.valueOf(kv[1]);
                }
            }
        }
        return 0L;
    }
}
