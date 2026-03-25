package com.stock.website;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 股票投资网站后端主应用
 */
@SpringBootApplication
public class StockWebsiteApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(StockWebsiteApplication.class, args);
        System.out.println("=========================================");
        System.out.println("🚀 股票投资网站后端服务已启动!");
        System.out.println("📊 访问地址: http://localhost:8080");
        System.out.println("🔐 认证API: http://localhost:8080/api/auth");
        System.out.println("🧪 测试API: http://localhost:8080/api/test");
        System.out.println("💾 数据库控制台: http://localhost:8080/h2-console");
        System.out.println("=========================================");
    }
    
}