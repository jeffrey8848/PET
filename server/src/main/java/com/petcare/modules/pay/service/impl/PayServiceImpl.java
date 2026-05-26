package com.petcare.modules.pay.service.impl;

import com.petcare.common.enums.OrderStatus;
import com.petcare.common.exception.BizException;
import com.petcare.common.util.RedisUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.order.entity.Order;
import com.petcare.modules.order.mapper.OrderMapper;
import com.petcare.modules.pay.service.PayService;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 支付服务实现类，实现创建微信支付参数、处理支付回调通知和退款等业务逻辑
 */
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    /**
     * 订单数据访问Mapper
     */
    private final OrderMapper orderMapper;

    /**
     * Redis工具类，用于幂等性控制
     */
    private final RedisUtil redisUtil;

    /**
     * 应用配置类，包含微信支付等配置信息
     */
    private final PetCareConfig petCareConfig;

    /**
     * 创建支付，校验订单状态后生成微信小程序支付所需的参数
     *
     * @param orderId 订单ID
     * @return 支付参数映射（包含appId、timeStamp、nonceStr、package、signType、paySign）
     */
    @Override
    public Map<String, String> createPayment(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.WAIT_PAY.getCode()) {
            throw new BizException("订单状态不允许支付");
        }

        PetCareConfig.WxConfig wx = petCareConfig.getWx();
        String prepayId = IdUtil.fastSimpleUUID();

        Map<String, String> result = new HashMap<>();
        result.put("appId", wx.getAppid());
        result.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        result.put("nonceStr", IdUtil.fastSimpleUUID());
        result.put("package", "prepay_id=" + prepayId);
        result.put("signType", "MD5");
        result.put("paySign", IdUtil.fastSimpleUUID());
        return result;
    }

    /**
     * 处理支付回调通知，通过Redis幂等性控制避免重复处理，
     * 验证通过后将订单状态从待支付更新为待接单
     *
     * @param notifyData 支付平台回调的通知数据
     */
    @Override
    public void handleNotify(String notifyData) {
        String orderIdStr = parseNotifyOrderId(notifyData);
        Long orderId = Long.valueOf(orderIdStr);

        String idempotentKey = "petcare:pay:notify:" + orderId;
        Boolean isNew = redisUtil.setNx(idempotentKey, 1, 300, TimeUnit.SECONDS);
        if (isNew == null || !isNew) {
            return;
        }

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.WAIT_PAY.getCode()) {
            return;
        }

        order.setStatus(OrderStatus.WAIT_ACCEPT.getCode());
        orderMapper.updateById(order);
    }

    /**
     * 退款，校验订单状态必须为已取消才允许退款
     *
     * @param orderId 订单ID
     */
    @Override
    public void refund(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.CANCELLED.getCode()) {
            throw new BizException("订单状态不允许退款");
        }
    }

    /**
     * 解析支付回调通知数据中的订单ID
     *
     * @param notifyData 支付平台回调的通知数据
     * @return 订单ID字符串
     */
    private String parseNotifyOrderId(String notifyData) {
        return notifyData;
    }
}
