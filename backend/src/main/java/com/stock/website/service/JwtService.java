package com.stock.website.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT服务（简化版）
 */
@Service
public class JwtService {
    
    private final String secretKey = "dev-jwt-secret-key-change-in-production-for-stock-website-mvp";
    private final long jwtExpiration = 86400000; // 24小时
    private final long refreshExpiration = 604800000; // 7天
    
    /**
     * 从令牌中提取用户名（简化实现）
     */
    public String extractUsername(String token) {
        // 简化实现，实际应该解析JWT
        return "demo-user";
    }
    
    /**
     * 生成访问令牌（简化实现）
     */
    public String generateToken(UserDetails userDetails) {
        return "demo-access-token";
    }
    
    /**
     * 生成访问令牌（带额外声明）
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return "demo-access-token-with-claims";
    }
    
    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(UserDetails userDetails) {
        return "demo-refresh-token";
    }
    
    /**
     * 验证令牌是否有效
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        // 简化实现，总是返回true用于测试
        return token != null && !token.isEmpty();
    }
    
    /**
     * 检查令牌是否过期
     */
    private boolean isTokenExpired(String token) {
        return false;
    }
    
    /**
     * 提取过期时间
     */
    private Date extractExpiration(String token) {
        return new Date(System.currentTimeMillis() + jwtExpiration);
    }
    
    /**
     * 获取令牌剩余有效时间（毫秒）
     */
    public long getRemainingTime(String token) {
        return jwtExpiration;
    }
    
    /**
     * 从请求头中提取令牌
     */
    public String extractTokenFromHeader(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
    
    /**
     * 验证令牌格式
     */
    public boolean isValidTokenFormat(String token) {
        return token != null && !token.trim().isEmpty();
    }
    
    /**
     * 提取声明（简化实现）
     */
    public <T> T extractClaim(String token, Function<Object, T> claimsResolver) {
        return null;
    }
}