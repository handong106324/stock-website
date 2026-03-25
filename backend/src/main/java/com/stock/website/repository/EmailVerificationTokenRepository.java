package com.stock.website.repository;

import com.stock.website.entity.EmailVerificationToken;
import com.stock.website.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 邮箱验证令牌仓库
 */
@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    
    /**
     * 根据令牌查找
     */
    Optional<EmailVerificationToken> findByToken(String token);
    
    /**
     * 根据用户查找
     */
    Optional<EmailVerificationToken> findByUser(User user);
    
    /**
     * 删除用户的令牌
     */
    @Modifying
    @Query("DELETE FROM EmailVerificationToken t WHERE t.user = :user")
    void deleteByUser(@Param("user") User user);
    
    /**
     * 删除过期的令牌
     */
    @Modifying
    @Query("DELETE FROM EmailVerificationToken t WHERE t.expiryDate < :now")
    void deleteAllByExpiryDateBefore(@Param("now") LocalDateTime now);
    
    /**
     * 检查令牌是否存在
     */
    boolean existsByToken(String token);
}