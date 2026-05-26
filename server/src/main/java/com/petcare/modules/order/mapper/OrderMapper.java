package com.petcare.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petcare.modules.order.entity.Order;

/**
 * 订单数据访问接口，继承MyBatis-Plus的BaseMapper，提供订单表的CRUD操作
 */
public interface OrderMapper extends BaseMapper<Order> {
}
