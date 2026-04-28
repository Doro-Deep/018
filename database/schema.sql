-- =====================================================
-- 校园全局日志审计分析平台 - 数据库设计
-- 数据库类型: MySQL 5.7+
-- 版本: 1.0.0
-- 日期: 2024-04-28
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_log_audit 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_general_ci;

USE campus_log_audit;

-- =====================================================
-- 一、用户权限管理模块
-- =====================================================

-- 1.1 用户表
-- 存储系统用户信息，支持三级权限
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `dept_id` BIGINT(20) DEFAULT NULL COMMENT '部门ID',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `password_update_time` DATETIME DEFAULT NULL COMMENT '密码修改时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 1.2 角色表
-- 定义系统角色，支持三级权限：超级管理员、审计管理员、普通用户
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色代码：SUPER_ADMIN-超级管理员 AUDIT_ADMIN-审计管理员 USER-普通用户',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `sort` INT(11) DEFAULT 0 COMMENT '排序',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 1.3 权限表
-- 定义系统操作权限
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `parent_id` BIGINT(20) DEFAULT 0 COMMENT '父权限ID，0表示顶级',
    `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限代码',
    `permission_type` TINYINT(1) DEFAULT 1 COMMENT '权限类型：1-菜单 2-按钮 3-接口',
    `path` VARCHAR(255) DEFAULT NULL COMMENT '路由路径（菜单类型）',
    `component` VARCHAR(255) DEFAULT NULL COMMENT '组件路径（菜单类型）',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标（菜单类型）',
    `sort` INT(11) DEFAULT 0 COMMENT '排序',
    `visible` TINYINT(1) DEFAULT 1 COMMENT '是否可见：0-隐藏 1-显示',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 1.4 用户角色关联表
-- 建立用户和角色的多对多关系
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `role_id` BIGINT(20) NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`),
    CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 1.5 角色权限关联表
-- 建立角色和权限的多对多关系
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT(20) NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT(20) NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`),
    CONSTRAINT `fk_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 1.6 部门表
-- 存储学校部门信息
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    `parent_id` BIGINT(20) DEFAULT 0 COMMENT '父部门ID，0表示顶级',
    `dept_name` VARCHAR(50) NOT NULL COMMENT '部门名称',
    `dept_code` VARCHAR(50) DEFAULT NULL COMMENT '部门编码',
    `leader` VARCHAR(50) DEFAULT NULL COMMENT '负责人',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `sort` INT(11) DEFAULT 0 COMMENT '排序',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- =====================================================
-- 二、日志管理模块
-- =====================================================

-- 2.1 操作日志表
-- 存储系统操作日志，记录用户的所有操作行为
DROP TABLE IF EXISTS `log_operation`;
CREATE TABLE `log_operation` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路追踪ID',
    `user_id` BIGINT(20) DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `dept_id` BIGINT(20) DEFAULT NULL COMMENT '用户部门ID',
    `dept_name` VARCHAR(50) DEFAULT NULL COMMENT '用户部门名称',
    `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型：LOGIN-登录 LOGOUT-登退出 CREATE-新增 UPDATE-修改 DELETE-删除 QUERY-查询 EXPORT-导出 IMPORT-导入 OTHER-其他',
    `operation_module` VARCHAR(100) NOT NULL COMMENT '操作模块：用户管理 角色管理 日志管理 告警管理 系统管理等',
    `operation_name` VARCHAR(255) NOT NULL COMMENT '操作名称',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式：GET POST PUT DELETE等',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数（JSON格式）',
    `response_data` TEXT DEFAULT NULL COMMENT '响应数据（JSON格式，可选）',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '操作IP地址',
    `ip_location` VARCHAR(255) DEFAULT NULL COMMENT 'IP归属地',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器/设备信息',
    `execution_time` BIGINT(20) DEFAULT NULL COMMENT '执行耗时（毫秒）',
    `operation_status` TINYINT(1) DEFAULT 1 COMMENT '操作状态：0-失败 1-成功',
    `error_msg` TEXT DEFAULT NULL COMMENT '失败时的错误信息',
    `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    `is_archived` TINYINT(1) DEFAULT 0 COMMENT '是否已归档：0-未归档 1-已归档',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_trace_id` (`trace_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_operation_module` (`operation_module`),
    KEY `idx_request_method` (`request_method`),
    KEY `idx_operation_time` (`operation_time`),
    KEY `idx_operation_status` (`operation_status`),
    KEY `idx_is_archived` (`is_archived`),
    KEY `idx_composite_1` (`operation_type`, `operation_time`),
    KEY `idx_composite_2` (`username`, `operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 2.2 登录日志表
-- 存储登录登出日志，用于安全审计
DROP TABLE IF EXISTS `log_login`;
CREATE TABLE `log_login` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路追踪ID',
    `user_id` BIGINT(20) DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `dept_id` BIGINT(20) DEFAULT NULL COMMENT '部门ID',
    `dept_name` VARCHAR(50) DEFAULT NULL COMMENT '部门名称',
    `login_type` TINYINT(1) NOT NULL COMMENT '登录类型：1-登录 2-登出',
    `login_status` TINYINT(1) NOT NULL COMMENT '登录状态：0-失败 1-成功',
    `failure_reason` VARCHAR(255) DEFAULT NULL COMMENT '失败原因（如：密码错误 账号锁定等）',
    `ip_address` VARCHAR(50) NOT NULL COMMENT '登录IP地址',
    `ip_location` VARCHAR(255) DEFAULT NULL COMMENT 'IP归属地',
    `browser` VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
    `browser_version` VARCHAR(50) DEFAULT NULL COMMENT '浏览器版本',
    `os` VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
    `device_type` VARCHAR(50) DEFAULT NULL COMMENT '设备类型：PC 手机 平板 其他',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '完整User-Agent',
    `login_location` VARCHAR(255) DEFAULT NULL COMMENT '登录地理位置',
    `session_id` VARCHAR(100) DEFAULT NULL COMMENT '会话ID',
    `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录/登出时间',
    `is_abnormal` TINYINT(1) DEFAULT 0 COMMENT '是否异常登录：0-正常 1-异常',
    `abnormal_type` VARCHAR(100) DEFAULT NULL COMMENT '异常类型：异地登录 凌晨登录 频繁登录等',
    `risk_level` TINYINT(1) DEFAULT 0 COMMENT '风险等级：0-无风险 1-低风险 2-中风险 3-高风险',
    `is_archived` TINYINT(1) DEFAULT 0 COMMENT '是否已归档：0-未归档 1-已归档',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_trace_id` (`trace_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_login_type` (`login_type`),
    KEY `idx_login_status` (`login_status`),
    KEY `idx_ip_address` (`ip_address`),
    KEY `idx_login_time` (`login_time`),
    KEY `idx_is_abnormal` (`is_abnormal`),
    KEY `idx_risk_level` (`risk_level`),
    KEY `idx_is_archived` (`is_archived`),
    KEY `idx_composite_1` (`username`, `login_time`),
    KEY `idx_composite_2` (`login_status`, `login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 2.3 异常日志表
-- 存储系统异常报错日志，用于错误追踪
DROP TABLE IF EXISTS `log_exception`;
CREATE TABLE `log_exception` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路追踪ID',
    `user_id` BIGINT(20) DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `exception_type` VARCHAR(100) NOT NULL COMMENT '异常类型：NullPointerException SQLException IOException等',
    `exception_message` TEXT DEFAULT NULL COMMENT '异常消息',
    `exception_stack` LONGTEXT DEFAULT NULL COMMENT '异常堆栈信息',
    `exception_cause` TEXT DEFAULT NULL COMMENT '异常原因',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数（JSON格式）',
    `request_headers` TEXT DEFAULT NULL COMMENT '请求头（JSON格式）',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '操作IP地址',
    `ip_location` VARCHAR(255) DEFAULT NULL COMMENT 'IP归属地',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器/设备信息',
    `service_name` VARCHAR(100) DEFAULT NULL COMMENT '服务名称',
    `method_name` VARCHAR(255) DEFAULT NULL COMMENT '发生异常的方法名',
    `class_name` VARCHAR(255) DEFAULT NULL COMMENT '发生异常的类名',
    `line_number` INT(11) DEFAULT NULL COMMENT '发生异常的行号',
    `error_level` TINYINT(1) DEFAULT 2 COMMENT '错误级别：1-INFO 2-WARN 3-ERROR 4-FATAL',
    `is_resolved` TINYINT(1) DEFAULT 0 COMMENT '是否已解决：0-未解决 1-已解决',
    `resolved_by` BIGINT(20) DEFAULT NULL COMMENT '解决人ID',
    `resolved_time` DATETIME DEFAULT NULL COMMENT '解决时间',
    `resolved_note` TEXT DEFAULT NULL COMMENT '解决备注',
    `exception_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '异常发生时间',
    `is_archived` TINYINT(1) DEFAULT 0 COMMENT '是否已归档：0-未归档 1-已归档',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_trace_id` (`trace_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_username` (`username`),
    KEY `idx_exception_type` (`exception_type`),
    KEY `idx_error_level` (`error_level`),
    KEY `idx_is_resolved` (`is_resolved`),
    KEY `idx_exception_time` (`exception_time`),
    KEY `idx_is_archived` (`is_archived`),
    KEY `idx_composite_1` (`exception_type`, `exception_time`),
    KEY `idx_composite_2` (`error_level`, `exception_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常日志表';

-- =====================================================
-- 三、告警管理模块
-- =====================================================

-- 3.1 告警规则配置表
-- 定义风险行为识别规则
DROP TABLE IF EXISTS `alert_rule`;
CREATE TABLE `alert_rule` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '规则ID',
    `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
    `rule_code` VARCHAR(100) NOT NULL COMMENT '规则代码',
    `rule_type` VARCHAR(50) NOT NULL COMMENT '规则类型：LOGIN-登录异常 OPERATION-操作异常 SYSTEM-系统异常 CUSTOM-自定义',
    `rule_level` TINYINT(1) NOT NULL COMMENT '告警级别：1-低 2-中 3-高 4-紧急',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '规则描述',
    `trigger_condition` TEXT NOT NULL COMMENT '触发条件（JSON格式存储规则表达式）',
    `threshold_value` INT(11) DEFAULT NULL COMMENT '阈值（如：登录失败次数）',
    `time_window` INT(11) DEFAULT NULL COMMENT '时间窗口（分钟）',
    `notification_type` VARCHAR(50) DEFAULT NULL COMMENT '通知方式：EMAIL-邮件 SMS-短信 DINGTALK-钉钉 WECHAT-微信 SYS_MESSAGE-系统消息',
    `notification_target` VARCHAR(500) DEFAULT NULL COMMENT '通知目标（多个用逗号分隔）',
    `notification_template` TEXT DEFAULT NULL COMMENT '通知模板',
    `is_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用：0-禁用 1-启用',
    `trigger_count` INT(11) DEFAULT 0 COMMENT '触发次数',
    `last_trigger_time` DATETIME DEFAULT NULL COMMENT '最后触发时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rule_code` (`rule_code`),
    KEY `idx_rule_type` (`rule_type`),
    KEY `idx_rule_level` (`rule_level`),
    KEY `idx_is_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警规则配置表';

-- 3.2 告警记录表
-- 存储触发的告警信息
DROP TABLE IF EXISTS `alert_record`;
CREATE TABLE `alert_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '告警ID',
    `alert_no` VARCHAR(32) NOT NULL COMMENT '告警编号',
    `rule_id` BIGINT(20) DEFAULT NULL COMMENT '触发的规则ID',
    `rule_name` VARCHAR(100) DEFAULT NULL COMMENT '规则名称',
    `alert_type` VARCHAR(50) NOT NULL COMMENT '告警类型：LOGIN-登录异常 OPERATION-操作异常 SYSTEM-系统异常',
    `alert_level` TINYINT(1) NOT NULL COMMENT '告警级别：1-低 2-中 3-高 4-紧急',
    `alert_title` VARCHAR(255) NOT NULL COMMENT '告警标题',
    `alert_content` TEXT DEFAULT NULL COMMENT '告警详细内容',
    `trigger_source` VARCHAR(500) DEFAULT NULL COMMENT '触发源（如：日志ID、用户ID等）',
    `trigger_source_type` VARCHAR(50) DEFAULT NULL COMMENT '触发源类型：LOG_LOGIN LOG_OPERATION LOG_EXCEPTION USER',
    `related_user_id` BIGINT(20) DEFAULT NULL COMMENT '关联用户ID',
    `related_username` VARCHAR(50) DEFAULT NULL COMMENT '关联用户名',
    `related_ip` VARCHAR(50) DEFAULT NULL COMMENT '关联IP地址',
    `related_location` VARCHAR(255) DEFAULT NULL COMMENT '关联地理位置',
    `notify_status` TINYINT(1) DEFAULT 0 COMMENT '通知状态：0-未通知 1-已通知 2-通知失败',
    `notify_time` DATETIME DEFAULT NULL COMMENT '通知时间',
    `notify_error` VARCHAR(500) DEFAULT NULL COMMENT '通知失败原因',
    `process_status` TINYINT(1) DEFAULT 0 COMMENT '处理状态：0-待处理 1-处理中 2-已处理 3-已忽略',
    `process_by` BIGINT(20) DEFAULT NULL COMMENT '处理人ID',
    `process_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `process_note` TEXT DEFAULT NULL COMMENT '处理备注',
    `trigger_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '触发时间',
    `is_archived` TINYINT(1) DEFAULT 0 COMMENT '是否已归档：0-未归档 1-已归档',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_alert_no` (`alert_no`),
    KEY `idx_rule_id` (`rule_id`),
    KEY `idx_alert_type` (`alert_type`),
    KEY `idx_alert_level` (`alert_level`),
    KEY `idx_process_status` (`process_status`),
    KEY `idx_trigger_time` (`trigger_time`),
    KEY `idx_related_user_id` (`related_user_id`),
    KEY `idx_is_archived` (`is_archived`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录表';

-- 3.3 告警通知记录表
-- 存储告警通知发送记录
DROP TABLE IF EXISTS `alert_notification`;
CREATE TABLE `alert_notification` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `alert_id` BIGINT(20) NOT NULL COMMENT '告警ID',
    `notification_type` VARCHAR(50) NOT NULL COMMENT '通知方式：EMAIL-邮件 SMS-短信 DINGTALK-钉钉 WECHAT-微信',
    `notification_target` VARCHAR(255) NOT NULL COMMENT '通知目标',
    `notification_title` VARCHAR(255) DEFAULT NULL COMMENT '通知标题',
    `notification_content` TEXT DEFAULT NULL COMMENT '通知内容',
    `send_status` TINYINT(1) NOT NULL COMMENT '发送状态：0-发送中 1-成功 2-失败',
    `send_time` DATETIME DEFAULT NULL COMMENT '发送时间',
    `error_msg` VARCHAR(500) DEFAULT NULL COMMENT '失败原因',
    `retry_count` INT(11) DEFAULT 0 COMMENT '重试次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_alert_id` (`alert_id`),
    KEY `idx_notification_type` (`notification_type`),
    KEY `idx_send_status` (`send_status`),
    CONSTRAINT `fk_notification_alert` FOREIGN KEY (`alert_id`) REFERENCES `alert_record` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警通知记录表';

-- =====================================================
-- 四、归档管理模块
-- =====================================================

-- 4.1 归档配置表
-- 定义日志归档策略
DROP TABLE IF EXISTS `archive_config`;
CREATE TABLE `archive_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `log_type` VARCHAR(50) NOT NULL COMMENT '日志类型：OPERATION-操作日志 LOGIN-登录日志 EXCEPTION-异常日志 ALL-全部',
    `archive_mode` VARCHAR(20) NOT NULL COMMENT '归档模式：TIME_BASED-按时间 QUANTITY_BASED-按数量',
    `retention_days` INT(11) DEFAULT 90 COMMENT '保留天数（超过此天数的日志归档）',
    `max_quantity` BIGINT(20) DEFAULT NULL COMMENT '最大数量（超过此数量的日志归档）',
    `archive_interval_hours` INT(11) DEFAULT 24 COMMENT '执行间隔（小时）',
    `target_storage` VARCHAR(50) DEFAULT 'DATABASE' COMMENT '目标存储：DATABASE-数据库表 FILE-文件 S3-云存储',
    `file_path` VARCHAR(500) DEFAULT NULL COMMENT '文件存储路径（FILE模式时）',
    `file_format` VARCHAR(20) DEFAULT 'CSV' COMMENT '文件格式：CSV JSON SQL',
    `is_compressed` TINYINT(1) DEFAULT 1 COMMENT '是否压缩：0-否 1-是',
    `delete_after_archive` TINYINT(1) DEFAULT 0 COMMENT '归档后是否删除原数据：0-否 1-是',
    `is_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用：0-禁用 1-启用',
    `last_execute_time` DATETIME DEFAULT NULL COMMENT '最后执行时间',
    `next_execute_time` DATETIME DEFAULT NULL COMMENT '下次执行时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_log_type` (`log_type`),
    KEY `idx_is_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档配置表';

-- 4.2 归档记录表
-- 记录每次归档操作
DROP TABLE IF EXISTS `archive_record`;
CREATE TABLE `archive_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '归档ID',
    `archive_no` VARCHAR(32) NOT NULL COMMENT '归档编号',
    `config_id` BIGINT(20) DEFAULT NULL COMMENT '配置ID',
    `log_type` VARCHAR(50) NOT NULL COMMENT '日志类型',
    `archive_start_time` DATETIME DEFAULT NULL COMMENT '归档数据开始时间',
    `archive_end_time` DATETIME DEFAULT NULL COMMENT '归档数据结束时间',
    `archive_count` BIGINT(20) DEFAULT 0 COMMENT '归档数量',
    `archive_size` BIGINT(20) DEFAULT 0 COMMENT '归档大小（字节）',
    `storage_type` VARCHAR(50) NOT NULL COMMENT '存储类型',
    `storage_location` VARCHAR(500) DEFAULT NULL COMMENT '存储位置',
    `file_name` VARCHAR(255) DEFAULT NULL COMMENT '文件名',
    `is_compressed` TINYINT(1) DEFAULT 0 COMMENT '是否压缩',
    `checksum` VARCHAR(64) DEFAULT NULL COMMENT '校验和',
    `archive_status` TINYINT(1) NOT NULL COMMENT '归档状态：0-进行中 1-成功 2-失败',
    `error_msg` TEXT DEFAULT NULL COMMENT '失败原因',
    `start_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `duration_seconds` BIGINT(20) DEFAULT NULL COMMENT '耗时（秒）',
    `operator_id` BIGINT(20) DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `is_restored` TINYINT(1) DEFAULT 0 COMMENT '是否已还原：0-否 1-是',
    `restore_time` DATETIME DEFAULT NULL COMMENT '还原时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_archive_no` (`archive_no`),
    KEY `idx_config_id` (`config_id`),
    KEY `idx_log_type` (`log_type`),
    KEY `idx_archive_status` (`archive_status`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档记录表';

-- 4.3 归档日志表（归档后的数据存储）
-- 存储已归档的日志数据
DROP TABLE IF EXISTS `archive_log_operation`;
CREATE TABLE `archive_log_operation` (
    `id` BIGINT(20) NOT NULL COMMENT '原日志ID',
    `archive_record_id` BIGINT(20) NOT NULL COMMENT '归档记录ID',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路追踪ID',
    `user_id` BIGINT(20) DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `dept_id` BIGINT(20) DEFAULT NULL COMMENT '用户部门ID',
    `dept_name` VARCHAR(50) DEFAULT NULL COMMENT '用户部门名称',
    `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型',
    `operation_module` VARCHAR(100) NOT NULL COMMENT '操作模块',
    `operation_name` VARCHAR(255) NOT NULL COMMENT '操作名称',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
    `response_data` TEXT DEFAULT NULL COMMENT '响应数据',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '操作IP地址',
    `ip_location` VARCHAR(255) DEFAULT NULL COMMENT 'IP归属地',
    `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '浏览器/设备信息',
    `execution_time` BIGINT(20) DEFAULT NULL COMMENT '执行耗时',
    `operation_status` TINYINT(1) DEFAULT 1 COMMENT '操作状态',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `operation_time` DATETIME NOT NULL COMMENT '操作时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_archive_record_id` (`archive_record_id`),
    KEY `idx_operation_time` (`operation_time`),
    KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档操作日志表';

DROP TABLE IF EXISTS `archive_log_login`;
CREATE TABLE `archive_log_login` (
    `id` BIGINT(20) NOT NULL COMMENT '原日志ID',
    `archive_record_id` BIGINT(20) NOT NULL COMMENT '归档记录ID',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路追踪ID',
    `user_id` BIGINT(20) DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `dept_id` BIGINT(20) DEFAULT NULL COMMENT '部门ID',
    `dept_name` VARCHAR(50) DEFAULT NULL COMMENT '部门名称',
    `login_type` TINYINT(1) NOT NULL COMMENT '登录类型',
    `login_status` TINYINT(1) NOT NULL COMMENT '登录状态',
    `failure_reason` VARCHAR(255) DEFAULT NULL COMMENT '失败原因',
    `ip_address` VARCHAR(50) NOT NULL COMMENT '登录IP地址',
    `ip_location` VARCHAR(255) DEFAULT NULL COMMENT 'IP归属地',
    `browser` VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
    `os` VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
    `device_type` VARCHAR(50) DEFAULT NULL COMMENT '设备类型',
    `login_time` DATETIME NOT NULL COMMENT '登录/登出时间',
    `is_abnormal` TINYINT(1) DEFAULT 0 COMMENT '是否异常登录',
    `risk_level` TINYINT(1) DEFAULT 0 COMMENT '风险等级',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_archive_record_id` (`archive_record_id`),
    KEY `idx_login_time` (`login_time`),
    KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档登录日志表';

DROP TABLE IF EXISTS `archive_log_exception`;
CREATE TABLE `archive_log_exception` (
    `id` BIGINT(20) NOT NULL COMMENT '原日志ID',
    `archive_record_id` BIGINT(20) NOT NULL COMMENT '归档记录ID',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路追踪ID',
    `user_id` BIGINT(20) DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
    `exception_type` VARCHAR(100) NOT NULL COMMENT '异常类型',
    `exception_message` TEXT DEFAULT NULL COMMENT '异常消息',
    `exception_stack` LONGTEXT DEFAULT NULL COMMENT '异常堆栈信息',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '操作IP地址',
    `error_level` TINYINT(1) DEFAULT 2 COMMENT '错误级别',
    `is_resolved` TINYINT(1) DEFAULT 0 COMMENT '是否已解决',
    `exception_time` DATETIME NOT NULL COMMENT '异常发生时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_archive_record_id` (`archive_record_id`),
    KEY `idx_exception_time` (`exception_time`),
    KEY `idx_exception_type` (`exception_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档异常日志表';

-- =====================================================
-- 五、报表统计模块
-- =====================================================

-- 5.1 报表配置表
-- 定义统计报表配置
DROP TABLE IF EXISTS `report_config`;
CREATE TABLE `report_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '报表ID',
    `report_name` VARCHAR(100) NOT NULL COMMENT '报表名称',
    `report_code` VARCHAR(100) NOT NULL COMMENT '报表代码',
    `report_type` VARCHAR(50) NOT NULL COMMENT '报表类型：OPERATION-操作统计 LOGIN-登录统计 EXCEPTION-异常统计 ALERT-告警统计 CUSTOM-自定义',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '报表描述',
    `chart_type` VARCHAR(50) DEFAULT 'LINE' COMMENT '图表类型：LINE-折线图 BAR-柱状图 PIE-饼图 TABLE-表格',
    `query_config` TEXT NOT NULL COMMENT '查询配置（JSON格式）',
    `dimensions` VARCHAR(500) DEFAULT NULL COMMENT '统计维度（多个用逗号分隔）',
    `metrics` VARCHAR(500) DEFAULT NULL COMMENT '统计指标（多个用逗号分隔）',
    `default_time_range` VARCHAR(50) DEFAULT '7d' COMMENT '默认时间范围：1d-1天 7d-7天 30d-30天 90d-90天',
    `is_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用：0-禁用 1-启用',
    `is_public` TINYINT(1) DEFAULT 0 COMMENT '是否公开：0-私有 1-公开',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_report_code` (`report_code`),
    KEY `idx_report_type` (`report_type`),
    KEY `idx_is_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报表配置表';

-- 5.2 报表导出记录表
-- 记录报表导出操作
DROP TABLE IF EXISTS `report_export`;
CREATE TABLE `report_export` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '导出ID',
    `export_no` VARCHAR(32) NOT NULL COMMENT '导出编号',
    `report_id` BIGINT(20) DEFAULT NULL COMMENT '报表ID',
    `report_name` VARCHAR(100) DEFAULT NULL COMMENT '报表名称',
    `export_type` VARCHAR(50) NOT NULL COMMENT '导出类型：EXCEL PDF CSV',
    `export_name` VARCHAR(255) DEFAULT NULL COMMENT '导出文件名',
    `query_params` TEXT DEFAULT NULL COMMENT '查询参数（JSON格式）',
    `data_count` BIGINT(20) DEFAULT 0 COMMENT '数据条数',
    `file_size` BIGINT(20) DEFAULT 0 COMMENT '文件大小（字节）',
    `file_path` VARCHAR(500) DEFAULT NULL COMMENT '文件路径',
    `export_status` TINYINT(1) NOT NULL COMMENT '导出状态：0-处理中 1-成功 2-失败',
    `error_msg` VARCHAR(500) DEFAULT NULL COMMENT '失败原因',
    `start_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `duration_seconds` BIGINT(20) DEFAULT NULL COMMENT '耗时（秒）',
    `operator_id` BIGINT(20) NOT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `is_downloaded` TINYINT(1) DEFAULT 0 COMMENT '是否已下载：0-否 1-是',
    `download_time` DATETIME DEFAULT NULL COMMENT '下载时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_export_no` (`export_no`),
    KEY `idx_report_id` (`report_id`),
    KEY `idx_export_status` (`export_status`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报表导出记录表';

-- =====================================================
-- 六、系统配置模块
-- =====================================================

-- 6.1 系统配置表
-- 存储系统参数配置
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT DEFAULT NULL COMMENT '配置值',
    `config_type` VARCHAR(50) DEFAULT 'STRING' COMMENT '配置类型：STRING-字符串 NUMBER-数字 BOOLEAN-布尔 JSON-JSON格式',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '配置描述',
    `is_system` TINYINT(1) DEFAULT 0 COMMENT '是否系统内置：0-否 1-是（内置配置不可删除）',
    `sort` INT(11) DEFAULT 0 COMMENT '排序',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_config_type` (`config_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 6.2 操作日志表（系统本身的操作记录，区别于log_operation）
-- 这里已经有log_operation了，不需要重复

-- =====================================================
-- 七、初始化数据
-- =====================================================

-- 7.1 初始化部门数据
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_name`, `dept_code`, `leader`, `phone`, `email`, `sort`, `status`) VALUES
(1, 0, '校园信息中心', 'INFO_CENTER', '张主任', '010-12345678', 'info@campus.edu', 1, 1),
(2, 1, '技术开发部', 'DEV_DEPT', '李开发', '010-12345679', 'dev@campus.edu', 1, 1),
(3, 1, '运维管理部', 'OPS_DEPT', '王运维', '010-12345680', 'ops@campus.edu', 2, 1),
(4, 1, '安全审计部', 'AUDIT_DEPT', '赵审计', '010-12345681', 'audit@campus.edu', 3, 1),
(5, 0, '计算机学院', 'CS_COLLEGE', '钱院长', '010-12345682', 'cs@campus.edu', 2, 1),
(6, 0, '经济管理学院', 'ECON_COLLEGE', '孙院长', '010-12345683', 'economics@campus.edu', 3, 1);

-- 7.2 初始化角色数据
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `sort`, `status`) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有系统所有权限，可管理所有模块', 1, 1),
(2, '审计管理员', 'AUDIT_ADMIN', '负责日志审计、告警处理、报表查看', 2, 1),
(3, '普通用户', 'USER', '仅可查看本人相关日志和基础统计', 3, 1),
(4, '运维人员', 'OPS_USER', '可查看系统日志、处理异常告警', 4, 1);

-- 7.3 初始化用户数据（密码：123456，使用BCrypt加密）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `dept_id`, `status`, `password_update_time`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '超级管理员', 'admin@campus.edu', '13800138001', 1, 1, NOW()),
(2, 'audit', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '审计管理员', 'audit@campus.edu', '13800138002', 4, 1, NOW()),
(3, 'ops', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '运维人员', 'ops@campus.edu', '13800138003', 3, 1, NOW()),
(4, 'user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '普通用户', 'user@campus.edu', '13800138004', 5, 1, NOW());

-- 7.4 初始化用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),  -- admin -> 超级管理员
(2, 2),  -- audit -> 审计管理员
(3, 4),  -- ops -> 运维人员
(4, 3);  -- user -> 普通用户

-- 7.5 初始化权限数据
INSERT INTO `sys_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
-- 一级菜单
(1, 0, '仪表盘', 'dashboard', 1, '/dashboard', 'dashboard/index', 'Dashboard', 1, 1, 1),
(2, 0, '日志管理', 'log', 1, '/log', NULL, 'Document', 2, 1, 1),
(3, 0, '告警管理', 'alert', 1, '/alert', NULL, 'Bell', 3, 1, 1),
(4, 0, '报表统计', 'report', 1, '/report', NULL, 'Chart', 4, 1, 1),
(5, 0, '归档管理', 'archive', 1, '/archive', NULL, 'Folder', 5, 1, 1),
(6, 0, '系统管理', 'system', 1, '/system', NULL, 'Setting', 6, 1, 1),

-- 日志管理子菜单
(21, 2, '操作日志', 'log:operation', 1, '/log/operation', 'log/operation/index', 'Operation', 1, 1, 1),
(22, 2, '登录日志', 'log:login', 1, '/log/login', 'log/login/index', 'Login', 2, 1, 1),
(23, 2, '异常日志', 'log:exception', 1, '/log/exception', 'log/exception/index', 'Bug', 3, 1, 1),

-- 告警管理子菜单
(31, 3, '告警规则', 'alert:rule', 1, '/alert/rule', 'alert/rule/index', 'Setting', 1, 1, 1),
(32, 3, '告警记录', 'alert:record', 1, '/alert/record', 'alert/record/index', 'List', 2, 1, 1),

-- 报表统计子菜单
(41, 4, '报表配置', 'report:config', 1, '/report/config', 'report/config/index', 'Setting', 1, 1, 1),
(42, 4, '报表中心', 'report:center', 1, '/report/center', 'report/center/index', 'Chart', 2, 1, 1),
(43, 4, '导出记录', 'report:export', 1, '/report/export', 'report/export/index', 'Download', 3, 1, 1),

-- 归档管理子菜单
(51, 5, '归档配置', 'archive:config', 1, '/archive/config', 'archive/config/index', 'Setting', 1, 1, 1),
(52, 5, '归档记录', 'archive:record', 1, '/archive/record', 'archive/record/index', 'List', 2, 1, 1),
(53, 5, '归档查询', 'archive:query', 1, '/archive/query', 'archive/query/index', 'Search', 3, 1, 1),

-- 系统管理子菜单
(61, 6, '用户管理', 'system:user', 1, '/system/user', 'system/user/index', 'User', 1, 1, 1),
(62, 6, '角色管理', 'system:role', 1, '/system/role', 'system/role/index', 'Team', 2, 1, 1),
(63, 6, '部门管理', 'system:dept', 1, '/system/dept', 'system/dept/index', 'Apartment', 3, 1, 1),
(64, 6, '系统配置', 'system:config', 1, '/system/config', 'system/config/index', 'Setting', 4, 1, 1);

-- 7.6 初始化角色权限关联
-- 超级管理员拥有所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;

-- 审计管理员权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(2, 1),   -- 仪表盘
(2, 2),   -- 日志管理
(2, 21),  -- 操作日志
(2, 22),  -- 登录日志
(2, 23),  -- 异常日志
(2, 3),   -- 告警管理
(2, 31),  -- 告警规则
(2, 32),  -- 告警记录
(2, 4),   -- 报表统计
(2, 41),  -- 报表配置
(2, 42),  -- 报表中心
(2, 43),  -- 导出记录
(2, 5),   -- 归档管理
(2, 51),  -- 归档配置
(2, 52),  -- 归档记录
(2, 53);  -- 归档查询

-- 运维人员权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(3, 1),   -- 仪表盘
(3, 2),   -- 日志管理
(3, 21),  -- 操作日志
(3, 22),  -- 登录日志
(3, 23),  -- 异常日志
(3, 3),   -- 告警管理
(3, 32),  -- 告警记录
(3, 4),   -- 报表统计
(3, 42);  -- 报表中心

-- 普通用户权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(4, 1),   -- 仪表盘
(4, 2),   -- 日志管理
(4, 21),  -- 操作日志
(4, 22),  -- 登录日志
(4, 4),   -- 报表统计
(4, 42);  -- 报表中心

-- 7.7 初始化告警规则
INSERT INTO `alert_rule` (`id`, `rule_name`, `rule_code`, `rule_type`, `rule_level`, `description`, `trigger_condition`, `threshold_value`, `time_window`, `notification_type`, `notification_target`, `is_enabled`) VALUES
(1, '连续登录失败', 'LOGIN_FAILED_MULTIPLE', 'LOGIN', 3, '用户在指定时间内连续登录失败达到指定次数', '{"type":"login_failed","operator":"count","threshold":5}', 5, 10, 'SYS_MESSAGE,EMAIL', 'admin@campus.edu', 1),
(2, '异地登录', 'LOGIN_FROM_UNUSUAL_LOCATION', 'LOGIN', 3, '用户从非常用IP地址或地理位置登录', '{"type":"unusual_location","check_geo":true}', NULL, NULL, 'SYS_MESSAGE,EMAIL', 'admin@campus.edu,audit@campus.edu', 1),
(3, '凌晨登录', 'LOGIN_AT_NIGHT', 'LOGIN', 2, '用户在凌晨时段（00:00-06:00）登录系统', '{"type":"time_range","start":"00:00","end":"06:00"}', NULL, NULL, 'SYS_MESSAGE', NULL, 1),
(4, '频繁操作', 'FREQUENT_OPERATION', 'OPERATION', 2, '用户在短时间内执行大量操作', '{"type":"operation_count","operator":"count","threshold":100}', 100, 5, 'SYS_MESSAGE', NULL, 1),
(5, '系统异常', 'SYSTEM_EXCEPTION', 'SYSTEM', 3, '系统发生ERROR级别以上的异常', '{"type":"exception_level","min_level":3}', 3, NULL, 'SYS_MESSAGE,EMAIL', 'ops@campus.edu', 1),
(6, '异常频繁发生', 'EXCEPTION_FREQUENT', 'SYSTEM', 4, '同一类型异常在短时间内频繁发生', '{"type":"exception_count","operator":"count","threshold":10}', 10, 5, 'SYS_MESSAGE,EMAIL', 'admin@campus.edu,ops@campus.edu', 1),
(7, '敏感操作', 'SENSITIVE_OPERATION', 'OPERATION', 2, '用户执行敏感操作（如删除数据、修改权限等）', '{"type":"sensitive_operation","operations":["DELETE","PERMISSION_CHANGE","DATA_EXPORT"]}', NULL, NULL, 'SYS_MESSAGE', NULL, 1);

-- 7.8 初始化归档配置
INSERT INTO `archive_config` (`id`, `config_name`, `log_type`, `archive_mode`, `retention_days`, `archive_interval_hours`, `target_storage`, `file_format`, `is_compressed`, `delete_after_archive`, `is_enabled`) VALUES
(1, '操作日志自动归档', 'OPERATION', 'TIME_BASED', 90, 24, 'DATABASE', 'JSON', 1, 0, 1),
(2, '登录日志自动归档', 'LOGIN', 'TIME_BASED', 90, 24, 'DATABASE', 'JSON', 1, 0, 1),
(3, '异常日志自动归档', 'EXCEPTION', 'TIME_BASED', 180, 24, 'DATABASE', 'JSON', 1, 0, 1);

-- 7.9 初始化报表配置
INSERT INTO `report_config` (`id`, `report_name`, `report_code`, `report_type`, `description`, `chart_type`, `query_config`, `dimensions`, `metrics`, `default_time_range`, `is_enabled`, `is_public`) VALUES
(1, '操作日志统计', 'OPERATION_STAT', 'OPERATION', '按模块统计操作日志数量', 'BAR', '{"groupBy":"operation_module","orderBy":"count","orderType":"desc"}', 'operation_module', 'count', '7d', 1, 1),
(2, '登录趋势分析', 'LOGIN_TREND', 'LOGIN', '按时间统计登录趋势', 'LINE', '{"groupBy":"date","dateFormat":"YYYY-MM-DD"}', 'login_time', 'count', '30d', 1, 1),
(3, '异常类型分布', 'EXCEPTION_DISTRIBUTION', 'EXCEPTION', '统计各类型异常数量', 'PIE', '{"groupBy":"exception_type","orderBy":"count"}', 'exception_type', 'count', '7d', 1, 1),
(4, '告警级别统计', 'ALERT_LEVEL', 'ALERT', '统计各级别告警数量', 'BAR', '{"groupBy":"alert_level"}', 'alert_level', 'count', '7d', 1, 1);

-- 7.10 初始化系统配置
INSERT INTO `sys_config` (`id`, `config_name`, `config_key`, `config_value`, `config_type`, `description`, `is_system`, `sort`, `status`) VALUES
(1, '系统名称', 'system.name', '校园全局日志审计分析平台', 'STRING', '系统显示名称', 1, 1, 1),
(2, '系统版本', 'system.version', '1.0.0', 'STRING', '当前系统版本', 1, 2, 1),
(3, '登录失败锁定次数', 'login.maxFailedAttempts', '5', 'NUMBER', '连续登录失败次数达到此值将锁定账号', 0, 1, 1),
(4, '登录失败锁定时间', 'login.lockDurationMinutes', '30', 'NUMBER', '账号锁定时长（分钟）', 0, 2, 1),
(5, '会话超时时间', 'session.timeoutMinutes', '30', 'NUMBER', '用户会话超时时间（分钟）', 0, 3, 1),
(6, '密码最小长度', 'password.minLength', '6', 'NUMBER', '密码最小长度要求', 0, 1, 1),
(7, '密码过期天数', 'password.expireDays', '90', 'NUMBER', '密码过期天数，0表示永不过期', 0, 2, 1),
(8, '邮件服务器地址', 'mail.host', 'smtp.campus.edu', 'STRING', 'SMTP服务器地址', 0, 1, 1),
(9, '邮件服务器端口', 'mail.port', '465', 'NUMBER', 'SMTP服务器端口', 0, 2, 1),
(10, '是否启用邮件通知', 'mail.enabled', 'false', 'BOOLEAN', '是否启用邮件告警通知', 0, 3, 1);

-- =====================================================
-- 八、创建数据库用户（可选，用于权限控制）
-- =====================================================

-- 创建只读用户
-- CREATE USER IF NOT EXISTS 'log_reader'@'%' IDENTIFIED BY 'LogReader123!';
-- GRANT SELECT ON campus_log_audit.* TO 'log_reader'@'%';

-- 创建读写用户
-- CREATE USER IF NOT EXISTS 'log_writer'@'%' IDENTIFIED BY 'LogWriter123!';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON campus_log_audit.* TO 'log_writer'@'%';

-- FLUSH PRIVILEGES;

-- =====================================================
-- 数据库设计完成
-- =====================================================
