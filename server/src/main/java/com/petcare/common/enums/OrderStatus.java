package com.petcare.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态枚举
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {

    /** 待支付 */
    WAIT_PAY(0, "待支付"),

    /** 待接单 */
    WAIT_ACCEPT(1, "待接单"),

    /** 已接单 */
    ACCEPTED(2, "已接单"),

    /** 服务中 */
    SERVICING(3, "服务中"),

    /** 待评价 */
    WAIT_COMMENT(4, "待评价"),

    /** 已完成 */
    FINISHED(5, "已完成"),

    /** 已取消 */
    CANCELLED(6, "已取消");

    /** 状态编码 */
    private final int code;

    /** 状态描述 */
    private final String desc;
}
