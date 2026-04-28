package com.campus.audit.common.result;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 参数校验错误信息
 * 用于返回详细的参数校验错误，包含字段名和错误信息
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "参数校验错误信息")
public class ValidationError implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 字段名
     */
    @ApiModelProperty(value = "字段名")
    private String field;

    /**
     * 错误消息
     */
    @ApiModelProperty(value = "错误消息")
    private String message;

    /**
     * 被拒绝的值（可选）
     */
    @ApiModelProperty(value = "被拒绝的值")
    private Object rejectedValue;

    /**
     * 将字段错误列表转换为简化的消息字符串
     * 格式：字段名1: 错误信息1; 字段名2: 错误信息2
     * 
     * @param errors 错误列表
     * @return 简化的错误消息字符串
     */
    public static String toSimpleMessage(List<ValidationError> errors) {
        if (errors == null || errors.isEmpty()) {
            return "参数校验失败";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < errors.size(); i++) {
            ValidationError error = errors.get(i);
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(error.getField()).append(": ").append(error.getMessage());
        }
        
        return sb.toString();
    }

    /**
     * 构建单个字段错误
     * 
     * @param field 字段名
     * @param message 错误消息
     * @return ValidationError对象
     */
    public static ValidationError of(String field, String message) {
        return ValidationError.builder()
                .field(field)
                .message(message)
                .build();
    }

    /**
     * 构建单个字段错误（带被拒绝的值）
     * 
     * @param field 字段名
     * @param message 错误消息
     * @param rejectedValue 被拒绝的值
     * @return ValidationError对象
     */
    public static ValidationError of(String field, String message, Object rejectedValue) {
        return ValidationError.builder()
                .field(field)
                .message(message)
                .rejectedValue(rejectedValue)
                .build();
    }

    /**
     * 构建参数校验失败的Result对象
     * 返回详细的字段错误信息
     * 
     * @param errors 错误列表
     * @return Result对象
     */
    public static Result<List<ValidationError>> buildResult(List<ValidationError> errors) {
        return Result.error(
                ResultCode.PARAM_VALIDATION_FAILED.getCode(),
                toSimpleMessage(errors)
        ).setData(errors);
    }

    /**
     * 构建参数校验失败的Result对象（简化版）
     * 
     * @param errors 错误列表
     * @return Result对象
     */
    public static Result<String> buildSimpleResult(List<ValidationError> errors) {
        return Result.error(
                ResultCode.PARAM_VALIDATION_FAILED.getCode(),
                toSimpleMessage(errors)
        );
    }

    /**
     * 创建空的错误列表
     * 
     * @return 空的错误列表
     */
    public static List<ValidationError> emptyList() {
        return new ArrayList<>();
    }
}
