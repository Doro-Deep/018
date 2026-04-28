package com.campus.audit.common.exception;

import cn.hutool.core.util.StrUtil;
import com.campus.audit.common.result.Result;
import com.campus.audit.common.result.ResultCode;
import com.campus.audit.common.result.ValidationError;
import com.campus.audit.common.util.RequestContextUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理所有控制器抛出的异常
 * 
 * 优化说明：
 * 1. 业务异常不打印完整堆栈，只打印消息
 * 2. 参数校验错误包含字段名，返回详细错误信息
 * 3. 移除RuntimeException中对SQL的判断，使用专门的DataAccessException处理器
 * 4. 认证异常细分JWT令牌过期、无效等情况
 * 5. 所有异常处理器记录请求上下文信息（URL、参数、IP等）
 * 
 * @author 校园项目组
 * @version 2.0.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ========================================
    // 业务异常处理
    // ========================================

    /**
     * 处理业务异常
     * 优化：不打印完整堆栈，只打印消息，日志更简洁
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        // 业务异常只打印消息，不打印堆栈，避免日志臃肿
        log.warn("业务异常 | {} | 错误码: {} | 消息: {}", 
                RequestContextUtil.getRequestContextSimple(),
                e.getCode(), 
                e.getMessage());
        
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理JWT令牌异常
     * 优化：细分令牌过期、无效等情况
     */
    @ExceptionHandler(JwtTokenException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleJwtTokenException(JwtTokenException e) {
        log.warn("JWT令牌异常 | {} | 类型: {} | 消息: {}",
                RequestContextUtil.getRequestContextSimple(),
                e.getType(),
                e.getMessage());
        
        // 返回细分的错误码
        return Result.error(e.getCode(), e.getMessage());
    }

    // ========================================
    // JWT库原生异常处理（JJWT）
    // ========================================

    /**
     * 处理JWT令牌过期异常
     */
    @ExceptionHandler(ExpiredJwtException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleExpiredJwtException(ExpiredJwtException e) {
        log.warn("JWT令牌过期 | {} | 过期时间: {}",
                RequestContextUtil.getRequestContextSimple(),
                e.getHeader());
        
        return Result.error(ResultCode.TOKEN_EXPIRED);
    }

    /**
     * 处理JWT令牌格式错误异常
     */
    @ExceptionHandler(MalformedJwtException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleMalformedJwtException(MalformedJwtException e) {
        log.warn("JWT令牌格式错误 | {}", RequestContextUtil.getRequestContextSimple());
        
        return Result.error(ResultCode.TOKEN_INVALID.getCode(), "令牌格式错误");
    }

    /**
     * 处理JWT令牌签名错误异常
     */
    @ExceptionHandler(SignatureException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleSignatureException(SignatureException e) {
        log.warn("JWT令牌签名验证失败 | {}", RequestContextUtil.getRequestContextSimple());
        
        return Result.error(ResultCode.TOKEN_INVALID.getCode(), "令牌签名验证失败");
    }

    /**
     * 处理不支持的JWT令牌异常
     */
    @ExceptionHandler(UnsupportedJwtException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleUnsupportedJwtException(UnsupportedJwtException e) {
        log.warn("不支持的JWT令牌格式 | {}", RequestContextUtil.getRequestContextSimple());
        
        return Result.error(ResultCode.TOKEN_INVALID.getCode(), "不支持的令牌格式");
    }

    // ========================================
    // Spring Security 异常处理
    // ========================================

    /**
     * 处理认证异常
     * 优化：细分令牌过期、凭证错误等情况，前端能看到具体提示
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleAuthenticationException(AuthenticationException e) {
        String requestContext = RequestContextUtil.getRequestContextSimple();
        
        // 细分认证异常类型
        if (e instanceof BadCredentialsException) {
            log.warn("凭证错误（用户名或密码错误）| {}", requestContext);
            return Result.error(ResultCode.LOGIN_ERROR);
        } else if (e instanceof DisabledException) {
            log.warn("账号已禁用 | {}", requestContext);
            return Result.error(ResultCode.ACCOUNT_DISABLED);
        } else if (e instanceof LockedException) {
            log.warn("账号已锁定 | {}", requestContext);
            return Result.error(ResultCode.ACCOUNT_LOCKED);
        } else if (e instanceof AccountExpiredException) {
            log.warn("账号已过期 | {}", requestContext);
            return Result.error(ResultCode.ACCOUNT_EXPIRED);
        } else if (e instanceof CredentialsExpiredException) {
            log.warn("凭证已过期 | {}", requestContext);
            return Result.error(ResultCode.LOGIN_ERROR.getCode(), "密码已过期，请修改密码");
        } else if (e instanceof InsufficientAuthenticationException) {
            log.warn("认证信息不足 | {}", requestContext);
            return Result.error(ResultCode.UNAUTHORIZED);
        }
        
        // 其他认证异常
        log.warn("认证异常 | {} | 消息: {}", requestContext, e.getMessage());
        return Result.error(ResultCode.UNAUTHORIZED);
    }

    /**
     * 处理权限不足异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限不足 | {} | 消息: {}", 
                RequestContextUtil.getRequestContextSimple(),
                e.getMessage());
        
        return Result.error(ResultCode.PERMISSION_DENIED);
    }

    // ========================================
    // 参数校验异常处理
    // ========================================

    /**
     * 处理请求参数校验异常
     * 优化：返回字段名 + 错误信息，用户能清楚知道哪个参数有问题
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<List<ValidationError>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        List<ValidationError> errors = new ArrayList<>();
        
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            ValidationError error = ValidationError.of(
                    fieldError.getField(),
                    fieldError.getDefaultMessage(),
                    fieldError.getRejectedValue()
            );
            errors.add(error);
        }
        
        // 打印日志，包含请求上下文
        log.warn("参数校验失败 | {} | 错误: {}",
                RequestContextUtil.getRequestContextSimple(),
                ValidationError.toSimpleMessage(errors));
        
        // 返回详细的错误信息，包含字段名
        return Result.error(
                ResultCode.PARAM_VALIDATION_FAILED.getCode(),
                ValidationError.toSimpleMessage(errors)
        ).setData(errors);
    }

    /**
     * 处理绑定异常
     * 优化：返回字段名 + 错误信息
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<List<ValidationError>> handleBindException(BindException e) {
        List<ValidationError> errors = new ArrayList<>();
        
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            ValidationError error = ValidationError.of(
                    fieldError.getField(),
                    fieldError.getDefaultMessage(),
                    fieldError.getRejectedValue()
            );
            errors.add(error);
        }
        
        log.warn("参数绑定异常 | {} | 错误: {}",
                RequestContextUtil.getRequestContextSimple(),
                ValidationError.toSimpleMessage(errors));
        
        return Result.error(
                ResultCode.PARAM_VALIDATION_FAILED.getCode(),
                ValidationError.toSimpleMessage(errors)
        ).setData(errors);
    }

    /**
     * 处理约束违反异常
     * 优化：返回字段名 + 错误信息
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<List<ValidationError>> handleConstraintViolationException(ConstraintViolationException e) {
        List<ValidationError> errors = new ArrayList<>();
        
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        for (ConstraintViolation<?> violation : violations) {
            // 从路径中提取字段名
            String fieldName = extractFieldName(violation.getPropertyPath());
            
            ValidationError error = ValidationError.of(
                    fieldName,
                    violation.getMessage(),
                    violation.getInvalidValue()
            );
            errors.add(error);
        }
        
        log.warn("约束违反异常 | {} | 错误: {}",
                RequestContextUtil.getRequestContextSimple(),
                ValidationError.toSimpleMessage(errors));
        
        return Result.error(
                ResultCode.PARAM_VALIDATION_FAILED.getCode(),
                ValidationError.toSimpleMessage(errors)
        ).setData(errors);
    }

    /**
     * 处理缺少请求参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<List<ValidationError>> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException e) {
        
        List<ValidationError> errors = new ArrayList<>();
        errors.add(ValidationError.of(e.getParameterName(), "缺少必要参数"));
        
        log.warn("缺少请求参数 | {} | 参数: {}",
                RequestContextUtil.getRequestContextSimple(),
                e.getParameterName());
        
        return Result.error(
                ResultCode.PARAM_NOT_COMPLETE.getCode(),
                ValidationError.toSimpleMessage(errors)
        ).setData(errors);
    }

    /**
     * 处理参数类型不匹配异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<List<ValidationError>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e) {
        
        String message = StrUtil.format("参数类型错误，应为 {}",
                e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "");
        
        List<ValidationError> errors = new ArrayList<>();
        errors.add(ValidationError.of(e.getName(), message, e.getValue()));
        
        log.warn("参数类型不匹配 | {} | 参数: {} | 期望值: {}",
                RequestContextUtil.getRequestContextSimple(),
                e.getName(),
                e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "");
        
        return Result.error(
                ResultCode.PARAM_TYPE_ERROR.getCode(),
                ValidationError.toSimpleMessage(errors)
        ).setData(errors);
    }

    // ========================================
    // HTTP请求异常处理
    // ========================================

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNoHandlerFoundException(NoHandlerFoundException e) {
        log.warn("资源不存在 | {} | {} {}",
                RequestContextUtil.getRequestContextSimple(),
                e.getHttpMethod(),
                e.getRequestURL());
        
        String message = StrUtil.format("资源不存在：{} {}", e.getHttpMethod(), e.getRequestURL());
        return Result.error(ResultCode.NOT_FOUND.getCode(), message);
    }

    /**
     * 处理请求方法不支持异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Void> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持 | {} | 方法: {}",
                RequestContextUtil.getRequestContextSimple(),
                e.getMethod());
        
        String message = StrUtil.format("不支持的请求方法：{}", e.getMethod());
        return Result.error(HttpStatus.METHOD_NOT_ALLOWED.value(), message);
    }

    // ========================================
    // 空指针异常处理
    // ========================================

    /**
     * 处理空指针异常
     * 优化：记录请求上下文信息
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleNullPointerException(NullPointerException e) {
        log.error("空指针异常 | {} \n异常堆栈:",
                RequestContextUtil.getRequestContext(),
                e);
        
        return Result.error(ResultCode.SYSTEM_ERROR);
    }

    // ========================================
    // 数据库异常处理
    // ========================================

    /**
     * 处理数据库访问异常
     * 优化：使用专门的DataAccessException处理器，不再在RuntimeException中判断
     */
    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleDataAccessException(DataAccessException e) {
        log.error("数据库访问异常 | {} \n异常信息: {}",
                RequestContextUtil.getRequestContext(),
                e.getMessage(),
                e);
        
        return Result.error(ResultCode.DATABASE_ERROR);
    }

    // ========================================
    // 运行时异常处理
    // ========================================

    /**
     * 处理运行时异常
     * 优化：
     * 1. 移除了对SQL的不稳定判断（已通过DataAccessException单独处理）
     * 2. 记录请求上下文信息
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleRuntimeException(RuntimeException e) {
        // 注意：这里不再判断消息中是否包含"SQL"来归类数据库异常
        // 数据库异常应该通过DataAccessException单独捕获，更加稳定可靠
        
        log.error("运行时异常 | {} \n异常信息: {}",
                RequestContextUtil.getRequestContext(),
                e.getMessage(),
                e);
        
        return Result.error(ResultCode.ERROR.getCode(), e.getMessage());
    }

    // ========================================
    // 全局异常处理（兜底）
    // ========================================

    /**
     * 处理所有未捕获的异常（兜底）
     * 优化：记录请求URL和参数，便于排查问题
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("未知异常 | {} \n异常信息: {}",
                RequestContextUtil.getRequestContext(),
                e.getMessage(),
                e);
        
        return Result.error(ResultCode.ERROR);
    }

    // ========================================
    // 私有工具方法
    // ========================================

    /**
     * 从ConstraintViolation的路径中提取字段名
     * 
     * @param path 路径对象
     * @return 字段名
     */
    private String extractFieldName(Path path) {
        if (path == null) {
            return "";
        }
        
        String pathStr = path.toString();
        // 路径格式通常是：方法名.参数名.字段名
        // 例如：createUser.user.username
        
        int lastDotIndex = pathStr.lastIndexOf('.');
        if (lastDotIndex != -1) {
            return pathStr.substring(lastDotIndex + 1);
        }
        
        return pathStr;
    }
}
