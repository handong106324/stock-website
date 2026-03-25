package com.stock.website.service;

import com.stock.website.entity.User;
import com.stock.website.repository.UserRepository;
import com.stock.website.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 用户详情服务
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 尝试通过用户名或邮箱查找用户
        User user = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
        
        // 检查用户是否激活
        if (!user.getIsActive()) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }
        
        return new UserDetailsImpl(user);
    }
    
    /**
     * 通过用户ID加载用户
     */
    public UserDetails loadUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在，ID: " + userId));
        
        if (!user.getIsActive()) {
            throw new UsernameNotFoundException("用户已被禁用，ID: " + userId);
        }
        
        return new UserDetailsImpl(user);
    }
    
    /**
     * 通过邮箱加载用户
     */
    public UserDetails loadUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("邮箱不存在: " + email));
        
        if (!user.getIsActive()) {
            throw new UsernameNotFoundException("用户已被禁用，邮箱: " + email);
        }
        
        return new UserDetailsImpl(user);
    }
}