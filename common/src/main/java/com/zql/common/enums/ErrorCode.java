package com.zql.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务错误码枚举
 *
 * @author zql
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    /**
     * 系统错误
     */
    SYSTEM_ERROR("B0001", "系统错误，请联系管理员"),

    /**
     * 参数校验失败
     */
    VALIDATION_ERROR("B0002", "参数校验失败"),

    /**
     * 数据不存在
     */
    DATA_NOT_EXIST("B0003", "数据不存在"),

    /**
     * 数据已存在
     */
    DATA_ALREADY_EXIST("B0004", "数据已存在"),

    /**
     * 数据操作失败
     */
    DATA_OPERATION_FAILED("B0005", "数据操作失败"),

    /**
     * 业务处理失败
     */
    BUSINESS_ERROR("B0006", "业务处理失败"),

    /**
     * 用户不存在
     */
    USER_NOT_EXIST("B0101", "用户不存在"),

    /**
     * 用户已存在
     */
    USER_ALREADY_EXIST("B0102", "用户已存在"),

    /**
     * 用户密码错误
     */
    USER_PASSWORD_ERROR("B0103", "用户密码错误"),

    /**
     * 用户已被禁用
     */
    USER_DISABLED("B0104", "用户已被禁用"),

    /**
     * 用户未登录
     */
    USER_NOT_LOGIN("B0105", "用户未登录"),

    /**
     * Token无效
     */
    TOKEN_INVALID("B0106", "Token无效"),

    /**
     * Token已过期
     */
    TOKEN_EXPIRED("B0107", "Token已过期");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误消息
     */
    private final String message;
}
