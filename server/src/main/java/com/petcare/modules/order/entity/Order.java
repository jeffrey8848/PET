package com.petcare.modules.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类，对应数据库orders表，用于存储宠物服务订单信息
 */
@Data
@TableName("orders")
public class Order {

    /**
     * 订单主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号，唯一标识一笔订单
     */
    private String orderNo;

    /**
     * 下单用户ID
     */
    private Long userId;

    /**
     * 接单宠物看护师ID
     */
    private Long sitterId;

    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 服务类型（如喂猫、遛狗、洗澡等）
     */
    private Integer serviceType;

    /**
     * 预约服务时间
     */
    private LocalDateTime serviceTime;

    /**
     * 服务地址
     */
    private String address;

    /**
     * 订单金额
     */
    private BigDecimal amount;

    /**
     * 订单状态（待支付、待接单、已接单、服务中、待评价、已取消等）
     */
    private Integer status;

    /**
     * 创建时间，插入时自动填充
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间，插入和更新时自动填充
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
