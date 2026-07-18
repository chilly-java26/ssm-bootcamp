package com.bootcamp.interceptor;

import com.bootcamp.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Token 拦截器
 * 
 * 功能：验证请求头中的 Token
 * 
 * 拦截器执行顺序：
 * 1. preHandle：Controller 方法执行前
 * 2. Controller 方法执行
 * 3. postHandle：Controller 方法执行后（如果有异常则不执行）
 * 4. afterCompletion：视图渲染后（无论是否有异常都执行）
 */
public class TokenInterceptor implements HandlerInterceptor {
    
    private static final Logger logger = LoggerFactory.getLogger(TokenInterceptor.class);
    
    /**
     * 简易的 Token 验证
     * 
     * 实际项目中应该：
     * 1. 从 Redis 中验证 Token
     * 2. 解析 JWT Token
     * 3. 校验 Token 过期时间
     * 4. 获取用户信息
     */
    private static final String VALID_TOKEN = "my-secret-token";
    
    /**
     * 前置处理：Controller 方法执行前
     * 
     * @return true：继续执行，false：中断请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) 
            throws Exception {
        
        // 获取请求 URL
        String uri = request.getRequestURI();
        logger.info("拦截器：{} {}", request.getMethod(), uri);
        
        // 白名单：不需要验证 Token 的接口
        if (uri.equals("/") || uri.equals("/health") || uri.startsWith("/public/")) {
            logger.info("白名单接口，放行");
            return true;
        }
        
        // 从请求头获取 Token
        String token = request.getHeader("Authorization");
        
        // Token 为空
        if (token == null || token.trim().isEmpty()) {
            logger.warn("Token 为空，拒绝访问");
            returnJson(response, 401, "未登录，请先登录");
            return false;
        }
        
        // Token 格式：Bearer {token}
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证 Token
        if (!VALID_TOKEN.equals(token)) {
            logger.warn("Token 无效：{}", token);
            returnJson(response, 401, "Token 无效，请重新登录");
            return false;
        }
        
        logger.info("Token 验证通过");
        
        // 实际项目中，可以将用户信息存入 ThreadLocal 或 Request Attribute
        // request.setAttribute("userId", userId);
        
        return true;
    }
    
    /**
     * 返回 JSON 响应
     */
    private void returnJson(HttpServletResponse response, Integer code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        
        Result<Void> result = Result.error(code, message);
        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(result);
        
        response.getWriter().write(json);
    }
}
