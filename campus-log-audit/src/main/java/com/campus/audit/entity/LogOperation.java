package com.campus.audit.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 对应数据库表：log_operation
 * 
 * 功能说明：
 * - 存储系统操作日志，记录用户的所有操作行为
 * - 支持关键词检索、时间段筛选
 * - 用于审计分析
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("log_operation")
@ApiModel(description = "操作日志实体")
public class LogOperation implements Serializable {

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
     * 用户部门ID
     */
    @ApiModelProperty(value = "用户部门ID")
    @TableField("dept_id")
    private Long deptId;

    /**
     * 用户部门名称
     */
    @ApiModelProperty(value = "用户部门名称")
    @TableField("dept_name")
    private String deptName;

    /**
     * 操作类型：
     * LOGIN-登录 
     * LOGOUT-登出 
     * CREATE-新增 
     * UPDATE-修改 
     * DELETE-删除 
     * QUERY-查询 
     * EXPORT-导出 
     * IMPORT-导入 
     * OTHER-其他
     */
    @ApiModelProperty(value = "操作类型：LOGIN-登录 LOGOUT-登出 CREATE-新增 UPDATE-修改 DELETE-删除 QUERY-查询 EXPORT-导出 IMPORT-导入 OTHER-其他")
    @TableField("operation_type")
    private String operationType;

    /**
     * 操作模块：用户管理 角色管理 日志管理 告警管理 系统管理等
     */
    @ApiModelProperty(value = "操作模块")
    @TableField("operation_module")
    private String operationModule;

    /**
     * 操作名称
     */
    @ApiModelProperty(value = "操作名称")
    @TableField("operation_name")
    private String operationName;

    /**
     * 请求方式：GET POST PUT DELETE等
     */
    @ApiModelProperty(value = "请求方式：GET POST PUT DELETE等")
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
     * 响应数据（JSON格式，可选）
     */
    @ApiModelProperty(value = "响应数据（JSON格式）")
    @TableField("response_data")
    private String responseData;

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
     * 执行耗时（毫秒）
     */
    @ApiModelProperty(value = "执行耗时（毫秒）")
    @TableField("execution_time")
    private Long executionTime;

    /**
     * 操作状态：0-失败 1-成功
     */
    @ApiModelProperty(value = "操作状态：0-失败 1-成功")
    @TableField("operation_status")
    private Integer operationStatus;

    /**
     * 失败时的错误信息
     */
    @ApiModelProperty(value = "失败时的错误信息")
    @TableField("error_msg")
    private String errorMsg;

    /**
     * 操作时间
     */
    @ApiModelProperty(value = "操作时间")
    @TableField("operation_time")
    private LocalDateTime operationTime;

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

    // ========================================
    // 非数据库字段（用于查询和展示）
    // ========================================

    /**
     * 操作开始时间（查询条件）
     */
    @ApiModelProperty(value = "操作开始时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime startTime;

    /**
     * 操作结束时间（查询条件）
     */
    @ApiModelProperty(value = "操作结束时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime endTime;

    /**
     * 关键词（用于搜索）
     */
    @ApiModelProperty(value = "关键词（用于搜索）")
    @TableField(exist = false)
    private String keyword;

    /**
     * 执行耗时范围-最小值（查询条件）
     */
    @ApiModelProperty(value = "执行耗时最小值（毫秒）")
    @TableField(exist = false)
    private Long minExecutionTime;

    /**
     * 执行耗时范围-最大值（查询条件）
     */
    @ApiModelProperty(value = "执行耗时最大值（毫秒）")
    @TableField(exist = false)
    private Long maxExecutionTime;
}
