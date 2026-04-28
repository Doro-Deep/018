package com.campus.audit.common.exception;

import com.campus.audit.common.result.ResultCode;
import lombok.Getter;

/**
 * JWT令牌异常类
 * 用于细分令牌相关的异常情况
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Getter
public class JwtTokenException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 令牌异常类型
     */
    private final TokenExceptionType type;

    /**
     * 令牌异常类型枚举
     */
    @Getter
    public enum TokenExceptionType {
        /** 令牌过期 */
        EXPIRED(ResultCode.TOKEN_EXPIRED),
        /** 令牌无效 */
        INVALID(ResultCode.TOKEN_INVALID),
        /** 令牌不匹配 */
        MISMATCH(ResultCode.TOKEN_INVALID),
        /** 令牌签名错误 */
        SIGNATURE_ERROR(ResultCode.TOKEN_INVALID),
        /** 令牌格式错误 */
        MALFORMED(ResultCode.TOKEN_INVALID),
        /** 令牌为空 */
        EMPTY(ResultCode.UNAUTHORIZED),
        /** 令牌被撤销 */
        REVOKED(ResultCode.TOKEN_INVALID);

        private final ResultCode resultCode;

        TokenExceptionType(ResultCode resultCode) {
            this.resultCode = resultCode;
        }
    }

    /**
     * 使用异常类型构造JWT令牌异常
     * 
     * @param type 令牌异常类型
     */
    public JwtTokenException(TokenExceptionType type) {
        super(type.getResultCode());
        this.type = type;
    }

    /**
     * 使用异常类型和自定义消息构造JWT令牌异常
     * 
     * @param type 令牌异常类型
     * @param message 自定义消息
     */
    public JwtTokenException(TokenExceptionType type, String message) {
        super(type.getResultCode().getCode(), message);
        this.type = type;
    }

    /**
     * 快速创建令牌过期异常
     */
    public static JwtTokenException expired() {
        return new JwtTokenException(TokenExceptionType.EXPIRED, "令牌已过期，请重新登录");
    }

    /**
     * 快速创建令牌无效异常
     */
    public static JwtTokenException invalid() {
        return new JwtTokenException(TokenExceptionType.INVALID, "无效的令牌");
    }

    /**
     * 快速创建令牌格式错误异常
     */
    public static JwtTokenException malformed() {
        return new JwtTokenException(TokenExceptionType.MALFORMED, "令牌格式错误");
    }

    /**
     * 快速创建令牌签名错误异常
     */
    public static JwtTokenException signatureError() {
        return new JwtTokenException(TokenExceptionType.SIGNATURE_ERROR, "令牌签名验证失败");
    }

    /**
     * 快速创建令牌为空异常
     */
    public static JwtTokenException empty() {
        return new JwtTokenException(TokenExceptionType.EMPTY, "未登录或令牌已过期");
    }

    /**
     * 是否为令牌过期异常
     */
    public boolean isExpired() {
        return type == TokenExceptionType.EXPIRED;
    }

    /**
     * 是否为令牌无效异常
     */
    public boolean isInvalid() {
        return type != TokenExceptionType.EXPIRED && type != TokenExceptionType.EMPTY;
    }
}
