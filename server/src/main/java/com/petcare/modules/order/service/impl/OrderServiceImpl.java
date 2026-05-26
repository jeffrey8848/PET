package com.petcare.modules.order.service.impl;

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
import com.petcare.modules.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 订单服务实现类，实现订单的创建、接单、服务流转、取消及分页查询等业务逻辑
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    /**
     * 订单数据访问Mapper
     */
    private final OrderMapper orderMapper;

    /**
     * Redis工具类，用于分布式锁和缓存操作
     */
    private final RedisUtil redisUtil;

    /**
     * 创建订单，生成订单编号并设置初始状态为待支付
     *
     * @param userId      下单用户ID
     * @param petId       宠物ID
     * @param serviceType 服务类型
     * @param serviceTime 预约服务时间
     * @param address     服务地址
     * @param amount      订单金额
     * @return 创建成功的订单对象
     */
    @Override
    public Order createOrder(Long userId, Long petId, Integer serviceType, LocalDateTime serviceTime, String address, BigDecimal amount) {
        Order order = new Order();
        order.setOrderNo(OrderNoUtil.generate());
        order.setUserId(userId);
        order.setPetId(petId);
        order.setServiceType(serviceType);
        order.setServiceTime(serviceTime);
        order.setAddress(address);
        order.setAmount(amount);
        order.setStatus(OrderStatus.WAIT_PAY.getCode());
        orderMapper.insert(order);
        return order;
    }

    /**
     * 看护师接单，使用Redis分布式锁防止并发接单冲突
     *
     * @param sitterId 看护师ID
     * @param orderId  订单ID
     * @return 接单成功后的订单对象
     */
    @Override
    public Order acceptOrder(Long sitterId, Long orderId) {
        String lockKey = RedisConstants.ORDER_LOCK_PREFIX + orderId;
        Boolean locked = redisUtil.setNx(lockKey, sitterId, 30, TimeUnit.SECONDS);
        if (locked == null || !locked) {
            throw new BizException("订单正在被其他人接单，请稍后重试");
        }
        try {
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new BizException("订单不存在");
            }
            if (order.getStatus() != OrderStatus.WAIT_ACCEPT.getCode()) {
                throw new BizException("订单状态不允许接单");
            }
            order.setSitterId(sitterId);
            order.setStatus(OrderStatus.ACCEPTED.getCode());
            orderMapper.updateById(order);
            return order;
        } finally {
            redisUtil.delete(lockKey);
        }
    }

    /**
     * 开始服务，校验看护师身份和订单状态后将订单更新为服务中
     *
     * @param sitterId 看护师ID
     * @param orderId  订单ID
     * @return 状态更新后的订单对象
     */
    @Override
    public Order startService(Long sitterId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!sitterId.equals(order.getSitterId())) {
            throw new BizException("无权操作此订单");
        }
        if (order.getStatus() != OrderStatus.ACCEPTED.getCode()) {
            throw new BizException("订单状态不允许开始服务");
        }
        order.setStatus(OrderStatus.SERVICING.getCode());
        orderMapper.updateById(order);
        return order;
    }

    /**
     * 完成服务，校验看护师身份和订单状态后将订单更新为待评价
     *
     * @param sitterId 看护师ID
     * @param orderId  订单ID
     * @return 状态更新后的订单对象
     */
    @Override
    public Order finishService(Long sitterId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!sitterId.equals(order.getSitterId())) {
            throw new BizException("无权操作此订单");
        }
        if (order.getStatus() != OrderStatus.SERVICING.getCode()) {
            throw new BizException("订单状态不允许完成服务");
        }
        order.setStatus(OrderStatus.WAIT_COMMENT.getCode());
        orderMapper.updateById(order);
        return order;
    }

    /**
     * 用户取消订单，仅待支付和待接单状态允许取消
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 取消后的订单对象
     */
    @Override
    public Order cancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!userId.equals(order.getUserId())) {
            throw new BizException("无权操作此订单");
        }
        if (order.getStatus() != OrderStatus.WAIT_PAY.getCode() && order.getStatus() != OrderStatus.WAIT_ACCEPT.getCode()) {
            throw new BizException("当前订单状态不允许取消");
        }
        order.setStatus(OrderStatus.CANCELLED.getCode());
        orderMapper.updateById(order);
        return order;
    }

    /**
     * 根据ID查询订单，不存在则抛出业务异常
     *
     * @param id 订单ID
     * @return 订单对象
     */
    @Override
    public Order getOrderById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        return order;
    }

    /**
     * 分页查询指定用户的订单列表，按创建时间降序排列
     *
     * @param userId 用户ID
     * @param page   当前页码
     * @param size   每页条数
     * @return 分页订单结果
     */
    @Override
    public IPage<Order> listByUserId(Long userId, int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId).orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 分页查询指定看护师的订单列表，按创建时间降序排列
     *
     * @param sitterId 看护师ID
     * @param page     当前页码
     * @param size     每页条数
     * @return 分页订单结果
     */
    @Override
    public IPage<Order> listBySitterId(Long sitterId, int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSitterId, sitterId).orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 分页查询待接单的订单列表（接单大厅），按创建时间升序排列
     *
     * @param page 当前页码
     * @param size 每页条数
     * @return 分页订单结果
     */
    @Override
    public IPage<Order> listWaitAccept(int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, OrderStatus.WAIT_ACCEPT.getCode()).orderByAsc(Order::getCreateTime);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
