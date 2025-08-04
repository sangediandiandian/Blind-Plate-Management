package com.blindplate.mobile.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 自定义用户详情服务 - 移动端
 * TODO: 后续需要从数据库加载用户信息
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // TODO: 从数据库查询用户信息
        // 这里先使用硬编码的用户信息作为示例
        if ("admin".equals(username)) {
            List<SimpleGrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("ROLE_ADMIN"),
                new SimpleGrantedAuthority("ROLE_USER")
            );
            
            return new User(username, "$2a$10$DowJonesIndex", authorities);
        }
        
        throw new UsernameNotFoundException("用户不存在: " + username);
    }
}