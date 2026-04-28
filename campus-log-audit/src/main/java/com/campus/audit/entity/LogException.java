package com.campus.audit.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 异常日志实体类
 * 对应数据库表：log_exception
 * 
 * 功能说明：
 * - 存储系统异常报错日志，用于错误追踪
 * - 支持异常等级分类（INFO、WARN、ERROR、FATAL）
 * - 记录异常堆栈信息，便于问题定位
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("log_exception")
@ApiModel(description = "异常日志实体")
public class LogException implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    @ApiModelProperty(value = "日志ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 链路追踪ID
     */
    @ApiModelProperty(value = "链路追踪ID")
    @TableField("trace_id")
    private String traceId;

    /**
     * 操作用户ID
     */
    @ApiModelProperty(value = "操作用户ID")
    @TableField("user_id")
    private Long userId;

    /**
     * 操作用户名
     */
    @ApiModelProperty(value = "操作用户名")
    @TableField("username")
    private String username;

    /**
     * 异常类型：NullPointerException SQLException IOException等
     */
    @ApiModelProperty(value = "异常类型")
    @TableField("exception_type")
    private String exceptionType;

    /**
     * 异常消息
     */
    @ApiModelProperty(value = "异常消息")
    @TableField("exception_message")
    private String exceptionMessage;

    /**
     * 异常堆栈信息
     */
    @ApiModelProperty(value = "异常堆栈信息")
    @TableField("exception_stack")
    private String exceptionStack;

    /**
     * 异常原因
     */
    @ApiModelProperty(value = "异常原因")
    @TableField("exception_cause")
    private String exceptionCause;

    /**
     * 请求方式
     */
    @ApiModelProperty(value = "请求方式")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 请求URL
     */
    @ApiModelProperty(value = "请求URL")
    @TableField("request_url")
    private String requestUrl;

    /**
     * 请求参数（JSON格式）
     */
    @ApiModelProperty(value = "请求参数（JSON格式）")
    @TableField("request_params")
    private String requestParams;

    /**
     * 请求头（JSON格式）
     */
    @ApiModelProperty(value = "请求头（JSON格式）")
    @TableField("request_headers")
    private String requestHeaders;

    /**
     * 操作IP地址
     */
    @ApiModelProperty(value = "操作IP地址")
    @TableField("ip_address")
    private String ipAddress;

    /**
     * IP归属地
     */
    @ApiModelProperty(value = "IP归属地")
    @TableField("ip_location")
    private String ipLocation;

    /**
     * 浏览器/设备信息
     */
    @ApiModelProperty(value = "浏览器/设备信息")
    @TableField("user_agent")
    private String userAgent;

    /**
     * 服务名称
     */
    @ApiModelProperty(value = "服务名称")
    @TableField("service_name")
    private String serviceName;

    /**
     * 发生异常的方法名
     */
    @ApiModelProperty(value = "发生异常的方法名")
    @TableField("method_name")
    private String methodName;

    /**
     * 发生异常的类名
     */
    @ApiModelProperty(value = "发生异常的类名")
    @TableField("class_name")
    private String className;

    /**
     * 发生异常的行号
     */
    @ApiModelProperty(value = "发生异常的行号")
    @TableField("line_number")
    private Integer lineNumber;

    /**
     * 错误级别：1-INFO 2-WARN 3-ERROR 4-FATAL
     */
    @ApiModelProperty(value = "错误级别：1-INFO 2-WARN 3-ERROR 4-FATAL")
    @TableField("error_level")
    private Integer errorLevel;

    /**
     * 是否已解决：0-未解决 1-已解决
     */
    @ApiModelProperty(value = "是否已解决：0-未解决 1-已解决")
    @TableField("is_resolved")
    private Integer isResolved;

    /**
     * 解决人ID
     */
    @ApiModelProperty(value = "解决人ID")
    @TableField("resolved_by")
    private Long resolvedBy;

    /**
     * 解决时间
     */
    @ApiModelProperty(value = "解决时间")
    @TableField("resolved_time")
    private LocalDateTime resolvedTime;

    /**
     * 解决备注
     */
    @ApiModelProperty(value = "解决备注")
    @TableField("resolved_note")
    private String resolvedNote;

    /**
     * 异常发生时间
     */
    @ApiModelProperty(value = "异常发生时间")
    @TableField("exception_time")
    private LocalDateTime exceptionTime;

    /**
     * 是否已归档：0-未归档 1-已归档
     */
    @ApiModelProperty(value = "是否已归档：0-未归档 1-已归档")
    @TableField("is_archived")
    private Integer isArchived;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ========================================
    // 非数据库字段
    // ========================================

    /**
     * 异常开始时间（查询条件）
     */
    @ApiModelProperty(value = "异常开始时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime startTime;

    /**
     * 异常结束时间（查询条件）
     */
    @ApiModelProperty(value = "异常结束时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime endTime;

    /**
     * 关键词（用于搜索）
     */
    @ApiModelProperty(value = "关键词（用于搜索）")
    @TableField(exist = false)
    private String keyword;

    /**
     * 错误级别描述
     */
    @ApiModelProperty(value = "错误级别描述")
    @TableField(exist = false)
    private String errorLevelDesc;

    /**
     * 解决状态描述
     */
    @ApiModelProperty(value = "解决状态描述")
    @TableField(exist = false)
    private String resolvedDesc;

    /**
     * 解决人姓名
     */
    @ApiModelProperty(value = "解决人姓名")
    @TableField(exist = false)
    private String resolvedByName;

    // ========================================
    // 常量定义
    // ========================================

    /**
     * 错误级别：INFO
     */
    public static final int ERROR_LEVEL_INFO = 1;

    /**
     * 错误级别：WARN
     */
    public static final int ERROR_LEVEL_WARN = 2;

    /**
     * 错误级别：ERROR
     */
    public static final int ERROR_LEVEL_ERROR = 3;

    /**
     * 错误级别：FATAL
     */
    public static final int ERROR_LEVEL_FATAL = 4;

    /**
     * 未解决
     */
    public static final int RESOLVED_NO = 0;

    /**
     * 已解决
     */
    public static final int RESOLVED_YES = 1;
}
