package com.petcare.modules.pay;

import com.petcare.common.enums.OrderStatus;
import com.petcare.common.exception.BizException;
import com.petcare.common.util.RedisUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.order.entity.Order;
import com.petcare.modules.order.mapper.OrderMapper;
import com.petcare.modules.pay.service.impl.PayServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 支付服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class PayServiceTest {

    /** 被测订单Mapper */
    @Mock
    private OrderMapper orderMapper;

    /** Redis工具Mock */
    @Mock
    private RedisUtil redisUtil;

    /** 应用配置Mock */
    @Mock
    private PetCareConfig petCareConfig;

    /** 被测支付服务实例 */
    @InjectMocks
    private PayServiceImpl payService;

    /**
     * 测试创建支付 - 待支付订单应返回包含appId、预支付包和签名的支付参数
     */
    @Test
    void testCreatePayment() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.WAIT_PAY.getCode());

        PetCareConfig.WxConfig wxConfig = new PetCareConfig.WxConfig();
        wxConfig.setAppid("testAppId");

        when(orderMapper.selectById(1L)).thenReturn(order);
        when(petCareConfig.getWx()).thenReturn(wxConfig);

        Map<String, String> result = payService.createPayment(1L);

        assertNotNull(result);
        assertEquals("testAppId", result.get("appId"));
        assertNotNull(result.get("package"));
        assertNotNull(result.get("paySign"));
    }

    /**
     * 测试处理支付回调 - 支付成功后应将订单状态更新为待接单
     */
    @Test
    void testHandleNotify() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.WAIT_PAY.getCode());

        when(redisUtil.setNx(anyString(), any(), anyLong(), any())).thenReturn(true);
        when(orderMapper.selectById(1L)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        payService.handleNotify("1");

        verify(orderMapper).updateById(argThat(o ->
                o.getStatus().equals(OrderStatus.WAIT_ACCEPT.getCode())
        ));
    }

    /**
     * 测试处理支付回调（幂等） - 重复回调时获取锁失败，应跳过处理不更新订单
     */
    @Test
    void testHandleNotify_Idempotent() {
        when(redisUtil.setNx(anyString(), any(), anyLong(), any())).thenReturn(false);

        payService.handleNotify("1");

        verify(orderMapper, never()).selectById(anyLong());
        verify(orderMapper, never()).updateById(any());
    }

    /**
     * 测试退款 - 已取消订单应能正常发起退款
     */
    @Test
    void testRefund() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.CANCELLED.getCode());

        when(orderMapper.selectById(1L)).thenReturn(order);

        payService.refund(1L);

        verify(orderMapper).selectById(1L);
    }
}
