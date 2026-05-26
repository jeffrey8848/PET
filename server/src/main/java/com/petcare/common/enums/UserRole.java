package com.petcare.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户角色枚举
 */
@Getter
@AllArgsConstructor
public enum UserRole {

    /** 普通用户 */
    USER(0, "普通用户"),

    /** 伴宠师 */
    SITTER(1, "伴宠师"),

    /** 管理员 */
    ADMIN(2, "管理员");

    /** 角色编码 */
    private final int code;

    /** 角色描述 */
    private final String desc;
}
