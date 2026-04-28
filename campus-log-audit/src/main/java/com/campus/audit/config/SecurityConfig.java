package com.campus.audit.config;

import com.campus.audit.common.filter.JwtAuthenticationFilter;
import com.campus.audit.security.JwtAccessDeniedHandler;
import com.campus.audit.security.JwtAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security 安全配置类
 * 
 * 功能说明：
 * - 配置HTTP安全策略
 * - 配置用户认证方式
 * - 配置JWT认证过滤器
 * - 配置权限分级控制
 * 
 * 权限分级说明：
 * - SUPER_ADMIN (超级管理员)：拥有所有权限
 * - AUDIT_ADMIN (审计管理员)：负责日志审计、告警处理、报表查看
 * - OPS_USER (运维人员)：可查看系统日志、处理异常告警
 * - USER (普通用户)：仅可查看本人相关日志和基础统计
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    /**
     * 密码编码器
     * 使用BCrypt加密算法
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     * 用于处理登录认证
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    /**
     * 配置认证管理器
     * 使用自定义的UserDetailsService加载用户信息
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());
    }

    /**
     * 配置HTTP安全策略
     * 
     * @param http HTTP安全配置
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF（前后端分离项目不需要）
                .csrf().disable()
                // 启用CORS
                .cors().configurationSource(corsConfigurationSource())
                .and()
                
                // 配置异常处理
                .exceptionHandling()
                // 认证失败处理
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                // 授权失败处理
                .accessDeniedHandler(jwtAccessDeniedHandler)
                .and()
                
                // 配置会话管理（使用JWT，不使用Session）
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                
                // 配置URL权限
                .authorizeRequests()
                
                // ========== 公开访问的接口 ==========
                // 登录接口
                .antMatchers("/auth/login", "/auth/refresh-token").permitAll()
                // 验证码接口
                .antMatchers("/captcha/**").permitAll()
                // 接口文档
                .antMatchers("/doc.html", "/swagger-resources/**", "/webjars/**", "/v2/**", "/swagger-ui.html/**").permitAll()
                // 健康检查
                .antMatchers("/actuator/**").permitAll()
                // 错误页面
                .antMatchers("/error").permitAll()
                
                // ========== 超级管理员权限 ==========
                // 用户管理（增删改）
                .antMatchers("/api/system/user/**").hasAnyRole("SUPER_ADMIN")
                // 角色管理
                .antMatchers("/api/system/role/**").hasAnyRole("SUPER_ADMIN")
                // 部门管理
                .antMatchers("/api/system/dept/**").hasAnyRole("SUPER_ADMIN")
                // 系统配置
                .antMatchers("/api/system/config/**").hasAnyRole("SUPER_ADMIN")
                // 告警规则管理
                .antMatchers("/api/alert/rule/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN")
                // 归档配置管理
                .antMatchers("/api/archive/config/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN")
                // 报表配置管理
                .antMatchers("/api/report/config/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN")
                
                // ========== 审计管理员权限 ==========
                // 日志管理（所有日志的完整操作）
                .antMatchers("/api/log/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN")
                // 告警记录处理
                .antMatchers("/api/alert/record/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER")
                // 归档查询
                .antMatchers("/api/archive/query/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN")
                // 归档记录
                .antMatchers("/api/archive/record/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN")
                // 报表中心
                .antMatchers("/api/report/center/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER", "USER")
                // 导出记录
                .antMatchers("/api/report/export/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER")
                
                // ========== 运维人员权限 ==========
                // 异常日志查看
                .antMatchers("/api/log/exception/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER")
                
                // ========== 普通用户权限 ==========
                // 查看个人登录日志
                .antMatchers("/api/log/login/my").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER", "USER")
                // 查看个人操作日志
                .antMatchers("/api/log/operation/my").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER", "USER")
                // 仪表盘
                .antMatchers("/api/dashboard/**").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER", "USER")
                // 用户个人信息
                .antMatchers("/api/user/info", "/api/user/profile", "/api/user/password").hasAnyRole("SUPER_ADMIN", "AUDIT_ADMIN", "OPS_USER", "USER")
                
                // ========== 其他接口需要认证 ==========
                .anyRequest().authenticated()
                .and()
                
                // 添加JWT过滤器（在UsernamePasswordAuthenticationFilter之前）
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }

    /**
     * CORS配置
     * 允许跨域请求
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 允许的源
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        // 允许的请求方法
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许的请求头
        configuration.setAllowedHeaders(Arrays.asList("*"));
        // 允许携带凭证
        configuration.setAllowCredentials(true);
        // 预检请求的有效期（秒）
        configuration.setMaxAge(3600L);
        // 暴露的响应头
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Disposition"));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
