package com.petcare.common.exception;

import lombok.Getter;

/**
 * 业务异常类，用于抛出可预期的业务错误
 */
@Getter
public class BizException extends RuntimeException {

    /** 错误状态码 */
    private final int code;

    /**
     * 指定状态码和消息的构造方法
     * @param code 错误状态码
     * @param msg  错误消息
     */
    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    /**
     * 仅指定消息的构造方法，状态码默认400
     * @param msg 错误消息
     */
    public BizException(String msg) {
        super(msg);
        this.code = 400;
    }
}
