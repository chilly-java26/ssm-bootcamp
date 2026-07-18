package com.bootcamp.controller;

import com.bootcamp.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查 Controller
 * 
 * 不需要 Token 验证的公开接口
 */
@RestController
public class HealthController {
    
    /**
     * 健康检查接口
     * 
     * GET /health
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("service", "ssm-bootcamp");
        data.put("version", "1.0.0");
        data.put("timestamp", System.currentTimeMillis());
        
        return Result.success(data);
    }
    
    /**
     * 根路径
     * 
     * GET /
     */
    @GetMapping("/")
    public Result<String> index() {
        return Result.success("欢迎使用 SSM Bootcamp API");
    }
    
    /**
     * 获取 Token（模拟登录）
     * 
     * GET /public/token
     */
    @GetMapping("/public/token")
    public Result<Map<String, String>> getToken() {
        Map<String, String> data = new HashMap<>();
        data.put("token", "my-secret-token");
        data.put("expiresIn", "7200");  // 2小时
        data.put("tokenType", "Bearer");
        
        return Result.success("获取 Token 成功", data);
    }
}
