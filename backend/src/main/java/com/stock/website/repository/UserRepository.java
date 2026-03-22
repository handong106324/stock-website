package com.stock.website.repository;

import com.stock.website.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 根据用户名或邮箱查找用户
     */
    @Query("SELECT u FROM User u WHERE u.username = :identifier OR u.email = :identifier")
    Optional<User> findByUsernameOrEmail(@Param("identifier") String identifier);
    
    /**
     * 根据激活状态查找用户
     */
    @Query("SELECT u FROM User u WHERE u.isActive = :isActive")
    Iterable<User> findByActiveStatus(@Param("isActive") Boolean isActive);
    
    /**
     * 统计用户数量
     */
    @Query("SELECT COUNT(u) FROM User u")
    long countAllUsers();
    
    /**
     * 统计活跃用户数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true")
    long countActiveUsers();
    
    /**
     * 根据创建时间范围查找用户
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    Iterable<User> findByCreatedAtBetween(@Param("startDate") java.time.LocalDateTime startDate,
                                          @Param("endDate") java.time.LocalDateTime endDate);
    
    /**
     * 根据最后登录时间查找用户
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt IS NOT NULL ORDER BY u.lastLoginAt DESC")
    Iterable<User> findRecentlyLoggedInUsers();
    
    /**
     * 查找管理员用户
     */
    @Query("SELECT u FROM User u WHERE u.isAdmin = true")
    Iterable<User> findAdminUsers();
    
    /**
     * 根据用户名模糊搜索
     */
    @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword%")
    Iterable<User> searchByUsername(@Param("keyword") String keyword);
    
    /**
     * 根据邮箱模糊搜索
     */
    @Query("SELECT u FROM User u WHERE u.email LIKE %:keyword%")
    Iterable<User> searchByEmail(@Param("keyword") String keyword);
    
    /**
     * 根据姓名模糊搜索
     */
    @Query("SELECT u FROM User u WHERE u.fullName LIKE %:keyword%")
    Iterable<User> searchByFullName(@Param("keyword") String keyword);
    
    /**
     * 更新用户最后登录时间
     */
    @Query("UPDATE User u SET u.lastLoginAt = :lastLoginAt WHERE u.id = :userId")
    void updateLastLoginTime(@Param("userId") Long userId, 
                            @Param("lastLoginAt") java.time.LocalDateTime lastLoginAt);
    
    /**
     * 更新用户激活状态
     */
    @Query("UPDATE User u SET u.isActive = :isActive WHERE u.id = :userId")
    void updateActiveStatus(@Param("userId") Long userId, @Param("isActive") Boolean isActive);
    
    /**
     * 更新用户密码
     */
    @Query("UPDATE User u SET u.password = :password WHERE u.id = :userId")
    void updatePassword(@Param("userId") Long userId, @Param("password") String password);
    
    /**
     * 更新用户信息
     */
    @Query("UPDATE User u SET u.fullName = :fullName, u.phoneNumber = :phoneNumber, " +
           "u.avatarUrl = :avatarUrl WHERE u.id = :userId")
    void updateProfile(@Param("userId") Long userId,
                      @Param("fullName") String fullName,
                      @Param("phoneNumber") String phoneNumber,
                      @Param("avatarUrl") String avatarUrl);
}