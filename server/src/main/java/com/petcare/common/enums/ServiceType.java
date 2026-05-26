package com.petcare.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 服务类型枚举
 */
@Getter
@AllArgsConstructor
public enum ServiceType {

    /** 代喂猫 */
    FEED_CAT(1, "代喂猫"),

    /** 代遛狗 */
    WALK_DOG(2, "代遛狗"),

    /** 洗澡 */
    BATH(3, "洗澡"),

    /** 寄养 */
    FOSTER(4, "寄养"),

    /** 看护 */
    CARE(5, "看护");

    /** 类型编码 */
    private final int code;

    /** 类型描述 */
    private final String desc;
}
