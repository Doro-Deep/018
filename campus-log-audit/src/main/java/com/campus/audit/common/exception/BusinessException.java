package com.campus.audit.common.exception;

import com.campus.audit.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常类
 * 用于抛出业务逻辑中的异常
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误消息
     */
    private String message;

    /**
     * 使用错误码和消息构造业务异常
     * 
     * @param code 错误码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 使用结果码枚举构造业务异常
     * 
     * @param resultCode 结果码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 使用消息构造业务异常（默认错误码）
     * 
     * @param message 错误消息
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.ERROR.getCode();
        this.message = message;
    }

    /**
     * 使用结果码枚举和自定义消息构造业务异常
     * 
     * @param resultCode 结果码枚举
     * @param message 自定义消息
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
        this.message = message;
    }

    /**
     * 使用消息和原因构造业务异常
     * 
     * @param message 错误消息
     * @param cause 原因
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCode.ERROR.getCode();
        this.message = message;
    }

    /**
     * 使用错误码、消息和原因构造业务异常
     * 
     * @param code 错误码
     * @param message 错误消息
     * @param cause 原因
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    // ========================================
    // 静态工厂方法
    // ========================================

    /**
     * 创建业务异常
     * 
     * @param message 错误消息
     * @return BusinessException
     */
    public static BusinessException of(String message) {
        return new BusinessException(message);
    }

    /**
     * 创建业务异常
     * 
     * @param code 错误码
     * @param message 错误消息
     * @return BusinessException
     */
    public static BusinessException of(Integer code, String message) {
        return new BusinessException(code, message);
    }

    /**
     * 创建业务异常
     * 
     * @param resultCode 结果码枚举
     * @return BusinessException
     */
    public static BusinessException of(ResultCode resultCode) {
        return new BusinessException(resultCode);
    }

    /**
     * 根据条件抛出异常
     * 
     * @param condition 条件
     * @param message 错误消息
     */
    public static void throwIf(boolean condition, String message) {
        if (condition) {
            throw new BusinessException(message);
        }
    }

    /**
     * 根据条件抛出异常
     * 
     * @param condition 条件
     * @param resultCode 结果码枚举
     */
    public static void throwIf(boolean condition, ResultCode resultCode) {
        if (condition) {
            throw new BusinessException(resultCode);
        }
    }

    /**
     * 如果对象为null则抛出异常
     * 
     * @param obj 对象
     * @param message 错误消息
     * @param <T> 对象类型
     * @return 对象本身
     */
    public static <T> T throwIfNull(T obj, String message) {
        if (obj == null) {
            throw new BusinessException(message);
        }
        return obj;
    }

    /**
     * 如果对象为null则抛出异常
     * 
     * @param obj 对象
     * @param resultCode 结果码枚举
     * @param <T> 对象类型
     * @return 对象本身
     */
    public static <T> T throwIfNull(T obj, ResultCode resultCode) {
        if (obj == null) {
            throw new BusinessException(resultCode);
        }
        return obj;
    }

    /**
     * 如果字符串为空则抛出异常
     * 
     * @param str 字符串
     * @param message 错误消息
     * @return 字符串本身
     */
    public static String throwIfBlank(String str, String message) {
        if (str == null || str.trim().isEmpty()) {
            throw new BusinessException(message);
        }
        return str;
    }
}
