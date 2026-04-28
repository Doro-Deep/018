package com.campus.audit.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录日志实体类
 * 对应数据库表：log_login
 * 
 * 功能说明：
 * - 存储登录登出日志，用于安全审计
 * - 支持风险行为识别（异地登录、凌晨登录、频繁登录等）
 * - 风险等级评估
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("log_login")
@ApiModel(description = "登录日志实体")
public class LogLogin implements Serializable {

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
     * 用户ID
     */
    @ApiModelProperty(value = "用户ID")
    @TableField("user_id")
    private Long userId;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    @TableField("username")
    private String username;

    /**
     * 昵称
     */
    @ApiModelProperty(value = "昵称")
    @TableField("nickname")
    private String nickname;

    /**
     * 部门ID
     */
    @ApiModelProperty(value = "部门ID")
    @TableField("dept_id")
    private Long deptId;

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    @TableField("dept_name")
    private String deptName;

    /**
     * 登录类型：1-登录 2-登出
     */
    @ApiModelProperty(value = "登录类型：1-登录 2-登出")
    @TableField("login_type")
    private Integer loginType;

    /**
     * 登录状态：0-失败 1-成功
     */
    @ApiModelProperty(value = "登录状态：0-失败 1-成功")
    @TableField("login_status")
    private Integer loginStatus;

    /**
     * 失败原因（如：密码错误 账号锁定等）
     */
    @ApiModelProperty(value = "失败原因")
    @TableField("failure_reason")
    private String failureReason;

    /**
     * 登录IP地址
     */
    @ApiModelProperty(value = "登录IP地址")
    @TableField("ip_address")
    private String ipAddress;

    /**
     * IP归属地
     */
    @ApiModelProperty(value = "IP归属地")
    @TableField("ip_location")
    private String ipLocation;

    /**
     * 浏览器
     */
    @ApiModelProperty(value = "浏览器")
    @TableField("browser")
    private String browser;

    /**
     * 浏览器版本
     */
    @ApiModelProperty(value = "浏览器版本")
    @TableField("browser_version")
    private String browserVersion;

    /**
     * 操作系统
     */
    @ApiModelProperty(value = "操作系统")
    @TableField("os")
    private String os;

    /**
     * 设备类型：PC 手机 平板 其他
     */
    @ApiModelProperty(value = "设备类型：PC 手机 平板 其他")
    @TableField("device_type")
    private String deviceType;

    /**
     * 完整User-Agent
     */
    @ApiModelProperty(value = "完整User-Agent")
    @TableField("user_agent")
    private String userAgent;

    /**
     * 登录地理位置
     */
    @ApiModelProperty(value = "登录地理位置")
    @TableField("login_location")
    private String loginLocation;

    /**
     * 会话ID
     */
    @ApiModelProperty(value = "会话ID")
    @TableField("session_id")
    private String sessionId;

    /**
     * 登录/登出时间
     */
    @ApiModelProperty(value = "登录/登出时间")
    @TableField("login_time")
    private LocalDateTime loginTime;

    /**
     * 是否异常登录：0-正常 1-异常
     */
    @ApiModelProperty(value = "是否异常登录：0-正常 1-异常")
    @TableField("is_abnormal")
    private Integer isAbnormal;

    /**
     * 异常类型：异地登录 凌晨登录 频繁登录等
     */
    @ApiModelProperty(value = "异常类型：异地登录 凌晨登录 频繁登录等")
    @TableField("abnormal_type")
    private String abnormalType;

    /**
     * 风险等级：0-无风险 1-低风险 2-中风险 3-高风险
     */
    @ApiModelProperty(value = "风险等级：0-无风险 1-低风险 2-中风险 3-高风险")
    @TableField("risk_level")
    private Integer riskLevel;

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
     * 登录开始时间（查询条件）
     */
    @ApiModelProperty(value = "登录开始时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime startTime;

    /**
     * 登录结束时间（查询条件）
     */
    @ApiModelProperty(value = "登录结束时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime endTime;

    /**
     * 关键词（用于搜索）
     */
    @ApiModelProperty(value = "关键词（用于搜索）")
    @TableField(exist = false)
    private String keyword;

    /**
     * 登录类型描述
     */
    @ApiModelProperty(value = "登录类型描述")
    @TableField(exist = false)
    private String loginTypeDesc;

    /**
     * 登录状态描述
     */
    @ApiModelProperty(value = "登录状态描述")
    @TableField(exist = false)
    private String loginStatusDesc;

    /**
     * 风险等级描述
     */
    @ApiModelProperty(value = "风险等级描述")
    @TableField(exist = false)
    private String riskLevelDesc;

    // ========================================
    // 常量定义
    // ========================================

    /**
     * 登录类型：登录
     */
    public static final int LOGIN_TYPE_LOGIN = 1;

    /**
     * 登录类型：登出
     */
    public static final int LOGIN_TYPE_LOGOUT = 2;

    /**
     * 登录状态：失败
     */
    public static final int LOGIN_STATUS_FAILED = 0;

    /**
     * 登录状态：成功
     */
    public static final int LOGIN_STATUS_SUCCESS = 1;

    /**
     * 风险等级：无风险
     */
    public static final int RISK_LEVEL_NONE = 0;

    /**
     * 风险等级：低风险
     */
    public static final int RISK_LEVEL_LOW = 1;

    /**
     * 风险等级：中风险
     */
    public static final int RISK_LEVEL_MEDIUM = 2;

    /**
     * 风险等级：高风险
     */
    public static final int RISK_LEVEL_HIGH = 3;
}
