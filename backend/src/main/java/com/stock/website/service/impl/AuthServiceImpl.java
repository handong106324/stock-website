package com.stock.website.service.impl;

import com.stock.website.dto.AuthResponse;
import com.stock.website.dto.LoginRequest;
import com.stock.website.dto.RegisterRequest;
import com.stock.website.entity.User;
import com.stock.website.exception.BadRequestException;
import com.stock.website.exception.ConflictException;
import com.stock.website.repository.UserRepository;
import com.stock.website.security.UserDetailsImpl;
import com.stock.website.service.AuthService;
import com.stock.website.service.EmailVerificationService;
import com.stock.website.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationService emailVerificationService;
    
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 验证请求
        validateRegisterRequest(request);
        
        // 创建用户
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .isAdmin(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        // 保存用户
        user = userRepository.save(user);
        
        // 生成邮箱验证令牌
        String verificationToken = emailVerificationService.createVerificationToken(user);
        
        // 发送验证邮件（在实际应用中）
        sendVerificationEmail(user.getEmail(), verificationToken);
        
        // 生成认证令牌
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        
        // 构建响应
        return buildAuthResponse(accessToken, refreshToken, user);
    }
    
    @Override
    public AuthResponse login(LoginRequest request) {
        // 认证用户
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // 获取用户信息
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userDetails.getUser();
        
        // 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        // 生成令牌
        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        
        // 构建响应
        return buildAuthResponse(accessToken, refreshToken, user);
    }
    
    @Override
    public AuthResponse refreshToken(String refreshToken) {
        // 验证刷新令牌
        if (!jwtService.isValidTokenFormat(refreshToken)) {
            throw new RuntimeException("无效的刷新令牌");
        }
        
        // 从令牌中提取用户名
        String username = jwtService.extractUsername(refreshToken);
        
        // 查找用户
        User user = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 验证用户状态
        if (!user.getIsActive()) {
            throw new RuntimeException("用户已被禁用");
        }
        
        // 创建用户详情
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        
        // 验证刷新令牌
        if (!jwtService.isTokenValid(refreshToken, userDetails)) {
            throw new RuntimeException("刷新令牌无效或已过期");
        }
        
        // 生成新的访问令牌
        String newAccessToken = jwtService.generateToken(userDetails);
        String newRefreshToken = jwtService.generateRefreshToken(userDetails);
        
        // 构建响应
        return buildAuthResponse(newAccessToken, newRefreshToken, user);
    }
    
    @Override
    public void logout(String token) {
        // 在实际应用中，这里可以将令牌加入黑名单
        // 当前实现只是简单地从SecurityContext中清除认证信息
        SecurityContextHolder.clearContext();
    }
    
    @Override
    public boolean validateToken(String token) {
        try {
            return jwtService.isValidTokenFormat(token);
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("用户未认证");
        }
        
        Object principal = authentication.getPrincipal();
        
        if (principal instanceof UserDetailsImpl) {
            return ((UserDetailsImpl) principal).getUser();
        } else if (principal instanceof String) {
            // 从用户名查找用户
            return userRepository.findByUsernameOrEmail((String) principal)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
        } else {
            throw new RuntimeException("无法获取当前用户");
        }
    }
    
    @Override
    public void changePassword(String oldPassword, String newPassword) {
        User currentUser = getCurrentUser();
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, currentUser.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }
        
        // 更新密码
        currentUser.setPassword(passwordEncoder.encode(newPassword));
        currentUser.setUpdatedAt(LocalDateTime.now());
        
        userRepository.save(currentUser);
    }
    
    @Override
    public void resetPassword(String email) {
        // 查找用户
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("邮箱不存在"));
        
        // 在实际应用中，这里应该发送重置密码邮件
        // 当前实现只是记录日志
        System.out.println("发送重置密码邮件到: " + email);
    }
    
    @Override
    public void verifyEmail(String token) {
        boolean isValid = emailVerificationService.validateVerificationToken(token);
        if (!isValid) {
            throw new RuntimeException("无效或过期的验证令牌");
        }
        System.out.println("邮箱验证成功，令牌: " + token);
    }
    
    /**
     * 验证注册请求
     */
    private void validateRegisterRequest(RegisterRequest request) {
        // 检查用户名是否存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("用户名已存在");
        }
        
        // 检查邮箱是否存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("邮箱已存在");
        }
        
        // 检查密码是否匹配
        if (!request.isPasswordMatch()) {
            throw new BadRequestException("密码不匹配");
        }
        
        // 检查密码强度
        if (request.getPassword().length() < 6) {
            throw new BadRequestException("密码长度至少6位");
        }
        
        // 检查密码复杂度
        if (!isPasswordComplex(request.getPassword())) {
            throw new BadRequestException("密码需包含字母和数字");
        }
    }
    
    /**
     * 检查密码复杂度
     */
    private boolean isPasswordComplex(String password) {
        // 至少包含一个字母和一个数字
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        return hasLetter && hasDigit;
    }
    
    /**
     * 发送验证邮件
     */
    private void sendVerificationEmail(String email, String token) {
        // 在实际应用中，这里应该调用邮件服务发送验证邮件
        // 当前实现只是记录日志
        String verificationUrl = "http://localhost:8080/api/auth/verify-email?token=" + token;
        System.out.println("发送验证邮件到: " + email);
        System.out.println("验证链接: " + verificationUrl);
        System.out.println("验证令牌: " + token);
    }
    
    /**
     * 构建认证响应
     */
    private AuthResponse buildAuthResponse(String accessToken, String refreshToken, User user) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getRemainingTime(accessToken))
                .user(AuthResponse.UserDTO.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .avatarUrl(user.getAvatarUrl())
                        .isAdmin(user.getIsAdmin())
                        .emailVerified(user.isEmailVerified())
                        .build())
                .build();
    }
}