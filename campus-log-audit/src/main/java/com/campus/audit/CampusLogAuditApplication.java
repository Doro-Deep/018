package com.campus.audit;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 校园全局日志审计分析平台 - 主启动类
 * 
 * 功能说明：
 * - 统一收集系统操作日志、登录日志、异常报错日志
 * - 支持日志分类存储、关键词检索、时间段筛选
 * - 风险行为识别、异常告警
 * - 日志归档清理
 * - 统计报表生成与数据导出
 * - 权限分级管理
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.campus.audit.mapper")
public class CampusLogAuditApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusLogAuditApplication.class, args);
        System.out.println("========================================");
        System.out.println("  校园全局日志审计分析平台启动成功！");
        System.out.println("  版本: 1.0.0");
        System.out.println("  访问地址: http://localhost:8080/api");
        System.out.println("  接口文档: http://localhost:8080/api/doc.html");
        System.out.println("========================================");
    }
}
