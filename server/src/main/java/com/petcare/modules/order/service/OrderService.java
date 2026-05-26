package com.petcare.modules.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petcare.modules.order.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单服务接口，定义订单的创建、接单、服务流转、取消及查询等业务操作
 */
public interface OrderService {

    /**
     * 创建订单
     *
     * @param userId      下单用户ID
     * @param petId       宠物ID
     * @param serviceType 服务类型
     * @param serviceTime 预约服务时间
     * @param address     服务地址
     * @param amount      订单金额
     * @return 创建成功的订单对象
     */
    Order createOrder(Long userId, Long petId, Integer serviceType, LocalDateTime serviceTime, String address, BigDecimal amount);

    /**
     * 看护师接单
     *
     * @param sitterId 看护师ID
     * @param orderId  订单ID
     * @return 接单成功后的订单对象
     */
    Order acceptOrder(Long sitterId, Long orderId);

    /**
     * 开始服务
     *
     * @param sitterId 看护师ID
     * @param orderId  订单ID
     * @return 状态更新后的订单对象
     */
    Order startService(Long sitterId, Long orderId);

    /**
     * 完成服务
     *
     * @param sitterId 看护师ID
     * @param orderId  订单ID
     * @return 状态更新后的订单对象
     */
    Order finishService(Long sitterId, Long orderId);

    /**
     * 用户取消订单
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 取消后的订单对象
     */
    Order cancelOrder(Long userId, Long orderId);

    /**
     * 根据ID查询订单
     *
     * @param id 订单ID
     * @return 订单对象
     */
    Order getOrderById(Long id);

    /**
     * 分页查询指定用户的订单列表
     *
     * @param userId 用户ID
     * @param page   当前页码
     * @param size   每页条数
     * @return 分页订单结果
     */
    IPage<Order> listByUserId(Long userId, int page, int size);

    /**
     * 分页查询指定看护师的订单列表
     *
     * @param sitterId 看护师ID
     * @param page     当前页码
     * @param size     每页条数
     * @return 分页订单结果
     */
    IPage<Order> listBySitterId(Long sitterId, int page, int size);

    /**
     * 分页查询待接单的订单列表（接单大厅）
     *
     * @param page 当前页码
     * @param size 每页条数
     * @return 分页订单结果
     */
    IPage<Order> listWaitAccept(int page, int size);
}
