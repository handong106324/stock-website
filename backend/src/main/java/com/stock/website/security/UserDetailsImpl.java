package com.stock.website.security;

import com.stock.website.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * 用户详情实现
 */
@Getter
public class UserDetailsImpl implements UserDetails {
    
    private final User user;
    
    public UserDetailsImpl(User user) {
        this.user = user;
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = user.getIsAdmin() ? "ROLE_ADMIN" : "ROLE_USER";
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }
    
    @Override
    public String getPassword() {
        return user.getPassword();
    }
    
    @Override
    public String getUsername() {
        return user.getUsername();
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return user.getIsActive();
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return user.getIsActive();
    }
    
    /**
     * 获取用户ID
     */
    public Long getId() {
        return user.getId();
    }
    
    /**
     * 获取用户邮箱
     */
    public String getEmail() {
        return user.getEmail();
    }
    
    /**
     * 获取用户全名
     */
    public String getFullName() {
        return user.getFullName();
    }
    
    /**
     * 获取用户头像URL
     */
    public String getAvatarUrl() {
        return user.getAvatarUrl();
    }
    
    /**
     * 是否为管理员
     */
    public boolean isAdmin() {
        return user.getIsAdmin();
    }
    
    /**
     * 获取最后登录时间
     */
    public java.time.LocalDateTime getLastLoginAt() {
        return user.getLastLoginAt();
    }
    
    /**
     * 获取创建时间
     */
    public java.time.LocalDateTime getCreatedAt() {
        return user.getCreatedAt();
    }
}