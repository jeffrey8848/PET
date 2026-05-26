package com.petcare.modules.chat.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petcare.common.result.Result;
import com.petcare.modules.chat.entity.ChatMessage;
import com.petcare.modules.chat.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 聊天控制器，提供聊天消息发送和消息列表分页查询等REST接口。
 * 基础路径：/api/chat
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    /** 聊天服务 */
    private final ChatService chatService;

    /**
     * 发送聊天消息。
     *
     * @param request HTTP请求，从中获取当前登录用户ID
     * @param body    请求体，包含orderId（订单ID）和content（消息内容）
     * @return 发送成功的聊天消息对象
     */
    @PostMapping("/send")
    public Result<ChatMessage> send(HttpServletRequest request, @RequestBody java.util.Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long orderId = Long.valueOf(body.get("orderId").toString());
        String content = (String) body.get("content");
        ChatMessage message = chatService.sendMessage(orderId, userId, content);
        return Result.success(message);
    }

    /**
     * 分页查询指定订单的聊天消息列表，按消息序号升序排列。
     *
     * @param orderId 订单ID，路径参数
     * @param page    页码，默认1
     * @param size    每页大小，默认10
     * @return 分页聊天消息结果
     */
    @GetMapping("/list/{orderId}")
    public Result<IPage<ChatMessage>> list(@PathVariable Long orderId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        IPage<ChatMessage> result = chatService.getMessages(orderId, page, size);
        return Result.success(result);
    }
}
