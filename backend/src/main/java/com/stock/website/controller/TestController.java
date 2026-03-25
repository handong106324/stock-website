package com.stock.website.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 */
@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "running");
        response.put("service", "stock-website-backend");
        response.put("version", "1.0.0");
        response.put("timestamp", System.currentTimeMillis());
        response.put("apis", new String[] {
            "GET /api/test/status - 服务状态",
            "POST /api/auth/register - 用户注册",
            "POST /api/auth/login - 用户登录",
            "GET /api/auth/me - 获取当前用户",
            "POST /api/auth/logout - 用户登出"
        });
        return response;
    }
    
    @GetMapping("/health")
    public Map<String, String> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "服务运行正常");
        return response;
    }
    
    @GetMapping("/demo/stocks")
    public Map<String, Object> getDemoStocks() {
        Map<String, Object> response = new HashMap<>();
        response.put("stocks", new Object[] {
            Map.of(
                "symbol", "000001.SH",
                "name", "上证指数",
                "price", 3200.15,
                "change", 15.25,
                "changePercent", 0.48
            ),
            Map.of(
                "symbol", "600519.SH",
                "name", "贵州茅台",
                "price", 1750.50,
                "change", -12.30,
                "changePercent", -0.70
            ),
            Map.of(
                "symbol", "300750.SZ",
                "name", "宁德时代",
                "price", 210.80,
                "change", 5.20,
                "changePercent", 2.53
            )
        });
        return response;
    }
}