package com.petcare.common.result;

import lombok.Data;

/**
 * 统一API响应结果封装类
 * @param <T> 响应数据类型
 */
@Data
public class Result<T> {

    /** 状态码 */
    private int code;

    /** 提示信息 */
    private String msg;

    /** 响应数据 */
    private T data;

    /** 无参私有构造 */
    private Result() {
    }

    /**
     * 全参私有构造
     * @param code 状态码
     * @param msg  提示信息
     * @param data 响应数据
     */
    private Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 成功结果（无数据）
     * @param <T> 响应数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), null);
    }

    /**
     * 成功结果（含数据）
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), data);
    }

    /**
     * 成功结果（自定义提示信息和数据）
     * @param msg  提示信息
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), msg, data);
    }

    /**
     * 失败结果（默认提示）
     * @param <T> 响应数据类型
     * @return 失败结果
     */
    public static <T> Result<T> fail() {
        return new Result<>(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg(), null);
    }

    /**
     * 失败结果（自定义提示）
     * @param msg 提示信息
     * @param <T> 响应数据类型
     * @return 失败结果
     */
    public static <T> Result<T> fail(String msg) {
        return new Result<>(ResultCode.FAIL.getCode(), msg, null);
    }

    /**
     * 失败结果（使用ResultCode）
     * @param resultCode 结果码枚举
     * @param <T>        响应数据类型
     * @return 失败结果
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMsg(), null);
    }

    /**
     * 内部错误结果（默认提示）
     * @param <T> 响应数据类型
     * @return 内部错误结果
     */
    public static <T> Result<T> error() {
        return new Result<>(ResultCode.INTERNAL_ERROR.getCode(), ResultCode.INTERNAL_ERROR.getMsg(), null);
    }

    /**
     * 内部错误结果（自定义提示）
     * @param msg 提示信息
     * @param <T> 响应数据类型
     * @return 内部错误结果
     */
    public static <T> Result<T> error(String msg) {
        return new Result<>(ResultCode.INTERNAL_ERROR.getCode(), msg, null);
    }
}
