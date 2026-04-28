package com.campus.audit.common.util;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

/**
 * 请求上下文工具类
 * 用于获取当前请求的上下文信息（URL、参数、IP等）
 * 
 * @author 校园项目组
 * @version 1.0.0
 */
@Slf4j
public class RequestContextUtil {

    /**
     * 获取当前请求的HttpServletRequest
     * 
     * @return HttpServletRequest对象，如果不存在则返回null
     */
    public static HttpServletRequest getRequest() {
        try {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            if (requestAttributes == null) {
                return null;
            }
            return ((ServletRequestAttributes) requestAttributes).getRequest();
        } catch (Exception e) {
            log.debug("获取请求上下文失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取请求URL
     * 
     * @return 请求URL
     */
    public static String getRequestUrl() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "unknown";
        }
        return request.getRequestURL().toString();
    }

    /**
     * 获取请求URI
     * 
     * @return 请求URI
     */
    public static String getRequestUri() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "unknown";
        }
        return request.getRequestURI();
    }

    /**
     * 获取请求方法
     * 
     * @return 请求方法（GET/POST/PUT/DELETE等）
     */
    public static String getRequestMethod() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "unknown";
        }
        return request.getMethod();
    }

    /**
     * 获取请求IP地址
     * 
     * @return IP地址
     */
    public static String getRequestIp() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "unknown";
        }
        
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 对于通过多个代理的情况，第一个IP为客户端真实IP，多个IP按照','分割
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }

    /**
     * 获取请求参数（Query参数 + Form参数）
     * 
     * @return 参数Map
     */
    public static Map<String, String[]> getRequestParameters() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return new HashMap<>();
        }
        return request.getParameterMap();
    }

    /**
     * 获取请求参数的JSON字符串
     * 
     * @return JSON格式的参数字符串
     */
    public static String getRequestParametersJson() {
        Map<String, String[]> parameterMap = getRequestParameters();
        if (parameterMap.isEmpty()) {
            return "{}";
        }
        
        // 将String[]转换为String（取第一个值）
        Map<String, String> params = new HashMap<>();
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            String[] values = entry.getValue();
            if (ArrayUtil.isNotEmpty(values)) {
                params.put(entry.getKey(), values.length == 1 ? values[0] : JSONUtil.toJsonStr(values));
            }
        }
        
        return JSONUtil.toJsonStr(params);
    }

    /**
     * 获取请求体（Body）内容
     * 
     * @return 请求体字符串
     */
    public static String getRequestBody() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "";
        }
        
        try {
            // 只对Content-Type为application/json的请求尝试读取body
            String contentType = request.getContentType();
            if (contentType != null && contentType.contains("application/json")) {
                // 注意：如果Controller已经读取过输入流，这里可能读取不到
                // 实际项目中建议使用RequestBodyAdvice来保存请求体
                BufferedReader reader = request.getReader();
                if (reader != null) {
                    String body = IoUtil.read(reader);
                    // 截断过长的请求体，避免日志过大
                    if (body != null && body.length() > 2000) {
                        body = body.substring(0, 2000) + "...(已截断)";
                    }
                    return body;
                }
            }
        } catch (Exception e) {
            log.debug("读取请求体失败: {}", e.getMessage());
        }
        
        return "";
    }

    /**
     * 获取请求头信息
     * 
     * @param headerName 头名称
     * @return 头值
     */
    public static String getHeader(String headerName) {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return request.getHeader(headerName);
    }

    /**
     * 获取User-Agent
     * 
     * @return User-Agent字符串
     */
    public static String getUserAgent() {
        return getHeader("User-Agent");
    }

    /**
     * 获取完整的请求上下文信息（用于日志记录）
     * 
     * @return 格式化的请求上下文字符串
     */
    public static String getRequestContext() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "[无请求上下文]";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("\n┌─────────────────────────────────────────────────────────\n");
        sb.append("│ 请求上下文信息:\n");
        sb.append("├─────────────────────────────────────────────────────────\n");
        sb.append("│ 请求方法: ").append(getRequestMethod()).append("\n");
        sb.append("│ 请求URL: ").append(getRequestUrl()).append("\n");
        sb.append("│ 请求IP: ").append(getRequestIp()).append("\n");
        sb.append("│ User-Agent: ").append(getUserAgent()).append("\n");
        
        String params = getRequestParametersJson();
        if (!"{}".equals(params)) {
            sb.append("│ 请求参数: ").append(params).append("\n");
        }
        
        String body = getRequestBody();
        if (body != null && !body.isEmpty()) {
            sb.append("│ 请求体: ").append(body).append("\n");
        }
        
        sb.append("└─────────────────────────────────────────────────────────");
        
        return sb.toString();
    }

    /**
     * 获取简化的请求上下文信息（用于异常日志）
     * 
     * @return 简化的请求上下文字符串
     */
    public static String getRequestContextSimple() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "";
        }
        
        return String.format("[%s] %s | IP: %s",
                getRequestMethod(),
                getRequestUri(),
                getRequestIp());
    }
}
