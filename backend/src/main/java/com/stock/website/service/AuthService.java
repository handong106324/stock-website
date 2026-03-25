package com.stock.website.service;

import com.stock.website.dto.LoginRequest;
import com.stock.website.dto.RegisterRequest;
import com.stock.website.dto.AuthResponse;
import com.stock.website.entity.User;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户注册
     */
    AuthResponse register(RegisterRequest request);
    
    /**
     * 用户登录
     */
    AuthResponse login(LoginRequest request);
    
    /**
     * 刷新Token
     */
    AuthResponse refreshToken(String refreshToken);
    
    /**
     * 用户登出
     */
    void logout(String token);
    
    /**
     * 验证Token
     */
    boolean validateToken(String token);
    
    /**
     * 获取当前用户
     */
    User getCurrentUser();
    
    /**
     * 修改密码
     */
    void changePassword(String oldPassword, String newPassword);
    
    /**
     * 重置密码
     */
    void resetPassword(String email);
    
    /**
     * 验证邮箱
     */
    void verifyEmail(String token);
}