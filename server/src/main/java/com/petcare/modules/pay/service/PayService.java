package com.petcare.modules.pay.service;

import java.util.Map;

/**
 * 支付服务接口，定义创建支付、处理支付回调通知和退款等操作
 */
public interface PayService {

    /**
     * 创建支付，根据订单生成支付参数
     *
     * @param orderId 订单ID
     * @return 支付参数映射（包含appId、timeStamp、nonceStr、package、signType、paySign等）
     */
    Map<String, String> createPayment(Long orderId);

    /**
     * 处理支付回调通知，更新订单支付状态
     *
     * @param notifyData 支付平台回调的通知数据
     */
    void handleNotify(String notifyData);

    /**
     * 退款，对已取消的订单发起退款
     *
     * @param orderId 订单ID
     */
    void refund(Long orderId);
}
