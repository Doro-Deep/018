package com.campus.audit.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：sys_user
 * 
 * 功能说明：
 * - 存储系统用户的基本信息
 * - 支持三级权限：超级管理员、审计管理员、普通用户
 * - 记录登录信息和状态
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_user")
@ApiModel(description = "用户实体")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @ApiModelProperty(value = "用户ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    @TableField("username")
    private String username;

    /**
     * 密码（加密存储）
     */
    @ApiModelProperty(value = "密码")
    @TableField("password")
    private String password;

    /**
     * 昵称
     */
    @ApiModelProperty(value = "昵称")
    @TableField("nickname")
    private String nickname;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱")
    @TableField("email")
    private String email;

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    @TableField("phone")
    private String phone;

    /**
     * 头像URL
     */
    @ApiModelProperty(value = "头像URL")
    @TableField("avatar")
    private String avatar;

    /**
     * 部门ID
     */
    @ApiModelProperty(value = "部门ID")
    @TableField("dept_id")
    private Long deptId;

    /**
     * 状态：0-禁用 1-启用
     */
    @ApiModelProperty(value = "状态：0-禁用 1-启用")
    @TableField("status")
    private Integer status;

    /**
     * 最后登录时间
     */
    @ApiModelProperty(value = "最后登录时间")
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    @ApiModelProperty(value = "最后登录IP")
    @TableField("last_login_ip")
    private String lastLoginIp;

    /**
     * 密码修改时间
     */
    @ApiModelProperty(value = "密码修改时间")
    @TableField("password_update_time")
    private LocalDateTime passwordUpdateTime;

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

    /**
     * 逻辑删除：0-未删除 1-已删除
     */
    @ApiModelProperty(value = "逻辑删除：0-未删除 1-已删除")
    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // ========================================
    // 非数据库字段
    // ========================================

    /**
     * 部门名称
     */
    @ApiModelProperty(value = "部门名称")
    @TableField(exist = false)
    private String deptName;

    /**
     * 角色ID列表
     */
    @ApiModelProperty(value = "角色ID列表")
    @TableField(exist = false)
    private Long[] roleIds;

    /**
     * 角色名称列表
     */
    @ApiModelProperty(value = "角色名称列表")
    @TableField(exist = false)
    private String[] roleNames;

    /**
     * 新密码（用于修改密码）
     */
    @ApiModelProperty(value = "新密码")
    @TableField(exist = false)
    private String newPassword;

    /**
     * 旧密码（用于修改密码）
     */
    @ApiModelProperty(value = "旧密码")
    @TableField(exist = false)
    private String oldPassword;
}
