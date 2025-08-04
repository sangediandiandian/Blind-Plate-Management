package com.blindplate.mobile.controller;

import com.blindplate.common.response.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器 - 移动端
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {
    
    @GetMapping
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("timestamp", LocalDateTime.now());
        data.put("service", "blind-plate-mobile-api");
        data.put("version", "1.0.0");
        
        return Result.success("系统运行正常", data);
    }
}