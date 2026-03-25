package com.stock.website.service;

import com.stock.website.entity.User;
import com.stock.website.entity.EmailVerificationToken;
import com.stock.website.repository.EmailVerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 邮箱验证服务
 */
@Service
@RequiredArgsConstructor
public class EmailVerificationService {
    
    private final EmailVerificationTokenRepository tokenRepository;
    
    @Value("${app.email-verification.expiration-hours:24}")
    private int expirationHours;
    
    /**
     * 创建邮箱验证令牌
     */
    public String createVerificationToken(User user) {
        // 删除用户已有的验证令牌
        tokenRepository.deleteByUser(user);
        
        // 生成新的令牌
        String token = UUID.randomUUID().toString();
        
        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(expirationHours))
                .build();
        
        tokenRepository.save(verificationToken);
        
        return token;
    }
    
    /**
     * 验证邮箱令牌
     */
    public boolean validateVerificationToken(String token) {
        EmailVerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElse(null);
        
        if (verificationToken == null) {
            return false;
        }
        
        // 检查令牌是否过期
        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(verificationToken);
            return false;
        }
        
        // 激活用户
        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        user.setUpdatedAt(LocalDateTime.now());
        
        // 删除已使用的令牌
        tokenRepository.delete(verificationToken);
        
        return true;
    }
    
    /**
     * 获取令牌对应的用户
     */
    public User getUserByToken(String token) {
        EmailVerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("无效的验证令牌"));
        
        return verificationToken.getUser();
    }
    
    /**
     * 检查用户是否已验证邮箱
     */
    public boolean isUserVerified(User user) {
        return user.isEmailVerified();
    }
    
    /**
     * 重新发送验证邮件
     */
    public String resendVerificationToken(User user) {
        return createVerificationToken(user);
    }
    
    /**
     * 清理过期的令牌
     */
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        tokenRepository.deleteAllByExpiryDateBefore(now);
    }
}