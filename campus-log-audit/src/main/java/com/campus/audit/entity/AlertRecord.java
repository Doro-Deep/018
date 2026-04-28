package com.campus.audit.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 告警记录实体类
 * 对应数据库表：alert_record
 * 
 * 功能说明：
 * - 存储触发的告警信息
 * - 支持风险行为识别结果记录
 * - 异常告警通知
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("alert_record")
@ApiModel(description = "告警记录实体")
public class AlertRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 告警ID
     */
    @ApiModelProperty(value = "告警ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 告警编号
     */
    @ApiModelProperty(value = "告警编号")
    @TableField("alert_no")
    private String alertNo;

    /**
     * 触发的规则ID
     */
    @ApiModelProperty(value = "触发的规则ID")
    @TableField("rule_id")
    private Long ruleId;

    /**
     * 规则名称
     */
    @ApiModelProperty(value = "规则名称")
    @TableField("rule_name")
    private String ruleName;

    /**
     * 告警类型：
     * LOGIN-登录异常 
     * OPERATION-操作异常 
     * SYSTEM-系统异常
     */
    @ApiModelProperty(value = "告警类型：LOGIN-登录异常 OPERATION-操作异常 SYSTEM-系统异常")
    @TableField("alert_type")
    private String alertType;

    /**
     * 告警级别：1-低 2-中 3-高 4-紧急
     */
    @ApiModelProperty(value = "告警级别：1-低 2-中 3-高 4-紧急")
    @TableField("alert_level")
    private Integer alertLevel;

    /**
     * 告警标题
     */
    @ApiModelProperty(value = "告警标题")
    @TableField("alert_title")
    private String alertTitle;

    /**
     * 告警详细内容
     */
    @ApiModelProperty(value = "告警详细内容")
    @TableField("alert_content")
    private String alertContent;

    /**
     * 触发源（如：日志ID、用户ID等）
     */
    @ApiModelProperty(value = "触发源")
    @TableField("trigger_source")
    private String triggerSource;

    /**
     * 触发源类型：LOG_LOGIN LOG_OPERATION LOG_EXCEPTION USER
     */
    @ApiModelProperty(value = "触发源类型")
    @TableField("trigger_source_type")
    private String triggerSourceType;

    /**
     * 关联用户ID
     */
    @ApiModelProperty(value = "关联用户ID")
    @TableField("related_user_id")
    private Long relatedUserId;

    /**
     * 关联用户名
     */
    @ApiModelProperty(value = "关联用户名")
    @TableField("related_username")
    private String relatedUsername;

    /**
     * 关联IP地址
     */
    @ApiModelProperty(value = "关联IP地址")
    @TableField("related_ip")
    private String relatedIp;

    /**
     * 关联地理位置
     */
    @ApiModelProperty(value = "关联地理位置")
    @TableField("related_location")
    private String relatedLocation;

    /**
     * 通知状态：0-未通知 1-已通知 2-通知失败
     */
    @ApiModelProperty(value = "通知状态：0-未通知 1-已通知 2-通知失败")
    @TableField("notify_status")
    private Integer notifyStatus;

    /**
     * 通知时间
     */
    @ApiModelProperty(value = "通知时间")
    @TableField("notify_time")
    private LocalDateTime notifyTime;

    /**
     * 通知失败原因
     */
    @ApiModelProperty(value = "通知失败原因")
    @TableField("notify_error")
    private String notifyError;

    /**
     * 处理状态：0-待处理 1-处理中 2-已处理 3-已忽略
     */
    @ApiModelProperty(value = "处理状态：0-待处理 1-处理中 2-已处理 3-已忽略")
    @TableField("process_status")
    private Integer processStatus;

    /**
     * 处理人ID
     */
    @ApiModelProperty(value = "处理人ID")
    @TableField("process_by")
    private Long processBy;

    /**
     * 处理时间
     */
    @ApiModelProperty(value = "处理时间")
    @TableField("process_time")
    private LocalDateTime processTime;

    /**
     * 处理备注
     */
    @ApiModelProperty(value = "处理备注")
    @TableField("process_note")
    private String processNote;

    /**
     * 触发时间
     */
    @ApiModelProperty(value = "触发时间")
    @TableField("trigger_time")
    private LocalDateTime triggerTime;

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
     * 触发开始时间（查询条件）
     */
    @ApiModelProperty(value = "触发开始时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime startTime;

    /**
     * 触发结束时间（查询条件）
     */
    @ApiModelProperty(value = "触发结束时间（查询条件）")
    @TableField(exist = false)
    private LocalDateTime endTime;

    /**
     * 关键词（用于搜索）
     */
    @ApiModelProperty(value = "关键词（用于搜索）")
    @TableField(exist = false)
    private String keyword;

    /**
     * 告警级别描述
     */
    @ApiModelProperty(value = "告警级别描述")
    @TableField(exist = false)
    private String alertLevelDesc;

    /**
     * 处理状态描述
     */
    @ApiModelProperty(value = "处理状态描述")
    @TableField(exist = false)
    private String processStatusDesc;

    /**
     * 处理人姓名
     */
    @ApiModelProperty(value = "处理人姓名")
    @TableField(exist = false)
    private String processByName;

    // ========================================
    // 常量定义
    // ========================================

    /**
     * 告警级别：低
     */
    public static final int ALERT_LEVEL_LOW = 1;

    /**
     * 告警级别：中
     */
    public static final int ALERT_LEVEL_MEDIUM = 2;

    /**
     * 告警级别：高
     */
    public static final int ALERT_LEVEL_HIGH = 3;

    /**
     * 告警级别：紧急
     */
    public static final int ALERT_LEVEL_URGENT = 4;

    /**
     * 通知状态：未通知
     */
    public static final int NOTIFY_STATUS_PENDING = 0;

    /**
     * 通知状态：已通知
     */
    public static final int NOTIFY_STATUS_SUCCESS = 1;

    /**
     * 通知状态：通知失败
     */
    public static final int NOTIFY_STATUS_FAILED = 2;

    /**
     * 处理状态：待处理
     */
    public static final int PROCESS_STATUS_PENDING = 0;

    /**
     * 处理状态：处理中
     */
    public static final int PROCESS_STATUS_PROCESSING = 1;

    /**
     * 处理状态：已处理
     */
    public static final int PROCESS_STATUS_COMPLETED = 2;

    /**
     * 处理状态：已忽略
     */
    public static final int PROCESS_STATUS_IGNORED = 3;
}
