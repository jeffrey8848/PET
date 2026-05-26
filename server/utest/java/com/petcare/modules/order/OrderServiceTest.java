package com.petcare.modules.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petcare.common.constant.RedisConstants;
import com.petcare.common.enums.OrderStatus;
import com.petcare.common.exception.BizException;
import com.petcare.common.util.OrderNoUtil;
import com.petcare.common.util.RedisUtil;
import com.petcare.modules.order.entity.Order;
import com.petcare.modules.order.mapper.OrderMapper;
import com.petcare.modules.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 订单服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    /** 被测订单Mapper */
    @Mock
    private OrderMapper orderMapper;

    /** Redis工具Mock */
    @Mock
    private RedisUtil redisUtil;

    /** 被测订单服务实例 */
    @InjectMocks
    private OrderServiceImpl orderService;

    /**
     * 测试创建订单 - 应生成订单号，状态为待支付，并正确设置用户ID和宠物ID
     */
    @Test
    void testCreateOrder() {
        when(orderMapper.insert(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return 1;
        });

        Order result = orderService.createOrder(1L, 2L, 1, LocalDateTime.now(), "test address", new BigDecimal("50.00"));

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertNotNull(result.getOrderNo());
        assertEquals(OrderStatus.WAIT_PAY.getCode(), result.getStatus());
        assertEquals(1L, result.getUserId());
        assertEquals(2L, result.getPetId());
        verify(orderMapper).insert(any(Order.class));
    }

    /**
     * 测试接单 - 待接单状态下应成功接单，设置陪护员ID并释放分布式锁
     */
    @Test
    void testAcceptOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.WAIT_ACCEPT.getCode());

        when(redisUtil.setNx(anyString(), any(), anyLong(), any())).thenReturn(true);
        when(orderMapper.selectById(1L)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        Order result = orderService.acceptOrder(10L, 1L);

        assertEquals(OrderStatus.ACCEPTED.getCode(), result.getStatus());
        assertEquals(10L, result.getSitterId());
        verify(redisUtil).delete(anyString());
    }

    /**
     * 测试接单（重复抢锁） - 获取分布式锁失败时应抛出业务异常
     */
    @Test
    void testAcceptOrder_DuplicateLock() {
        when(redisUtil.setNx(anyString(), any(), anyLong(), any())).thenReturn(false);

        assertThrows(BizException.class, () -> orderService.acceptOrder(10L, 1L));
    }

    /**
     * 测试开始服务 - 已接单状态下应将订单状态更新为服务中
     */
    @Test
    void testStartService() {
        Order order = new Order();
        order.setId(1L);
        order.setSitterId(10L);
        order.setStatus(OrderStatus.ACCEPTED.getCode());

        when(orderMapper.selectById(1L)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        Order result = orderService.startService(10L, 1L);

        assertEquals(OrderStatus.SERVICING.getCode(), result.getStatus());
    }

    /**
     * 测试完成服务 - 服务中状态下应将订单状态更新为待评价
     */
    @Test
    void testFinishService() {
        Order order = new Order();
        order.setId(1L);
        order.setSitterId(10L);
        order.setStatus(OrderStatus.SERVICING.getCode());

        when(orderMapper.selectById(1L)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        Order result = orderService.finishService(10L, 1L);

        assertEquals(OrderStatus.WAIT_COMMENT.getCode(), result.getStatus());
    }

    /**
     * 测试取消订单 - 待支付状态下用户应能成功取消订单
     */
    @Test
    void testCancelOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(1L);
        order.setStatus(OrderStatus.WAIT_PAY.getCode());

        when(orderMapper.selectById(1L)).thenReturn(order);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        Order result = orderService.cancelOrder(1L, 1L);

        assertEquals(OrderStatus.CANCELLED.getCode(), result.getStatus());
    }
}
