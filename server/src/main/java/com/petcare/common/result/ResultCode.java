package com.petcare.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应结果码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /** 成功 */
    SUCCESS(0, "success"),

    /** 请求失败 */
    FAIL(400, "fail"),

    /** 未认证 */
    UNAUTHORIZED(401, "unauthorized"),

    /** 无权限 */
    FORBIDDEN(403, "forbidden"),

    /** 资源未找到 */
    NOT_FOUND(404, "not found"),

    /** 服务器内部错误 */
    INTERNAL_ERROR(500, "internal error");

    /** 状态码 */
    private final int code;

    /** 提示信息 */
    private final String msg;
}
