package com.petcare.modules.pay.controller;

import com.petcare.common.result.Result;
import com.petcare.modules.pay.service.PayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 支付控制器，提供创建支付、处理支付回调通知和退款等REST API接口
 */
@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
public class PayController {

    /**
     * 支付服务实例
     */
    private final PayService payService;

    /**
     * 创建支付接口，根据订单ID生成支付参数
     *
     * @param body 请求体，包含orderId
     * @return 支付参数映射
     */
    @PostMapping("/create")
    public Result<Map<String, String>> create(@RequestBody Map<String, Long> body) {
        Long orderId = body.get("orderId");
        Map<String, String> result = payService.createPayment(orderId);
        return Result.success(result);
    }

    /**
     * 支付回调通知接口，接收支付平台的异步通知并处理
     *
     * @param notifyData 支付平台回调的通知数据
     * @return 操作结果
     */
    @PostMapping("/notify")
    public Result<Void> notify(@RequestBody String notifyData) {
        payService.handleNotify(notifyData);
        return Result.success();
    }

    /**
     * 退款接口，对指定订单发起退款
     *
     * @param orderId 订单ID（路径参数）
     * @return 操作结果
     */
    @PostMapping("/refund/{orderId}")
    public Result<Void> refund(@PathVariable Long orderId) {
        payService.refund(orderId);
        return Result.success();
    }
}
