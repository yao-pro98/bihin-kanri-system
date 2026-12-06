package com.yaopro98.bihin.auth;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.yaopro98.bihin.user.User;

/**
 * ログイン中のユーザー情報（Spring Security 用）
 */
public class LoginUser implements UserDetails {

    private final Long userId;
    private final String loginId;
    private final String passwordHash;
    private final String userName;
    private final String role;
    private final boolean active;

    public LoginUser(User user) {
        this.userId = user.getUserId();
        this.loginId = user.getLoginId();
        this.passwordHash = user.getPasswordHash();
        this.userName = user.getUserName();
        this.role = user.getRole();
        this.active = Boolean.TRUE.equals(user.getIsActive());
    }

    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getRole() { return role; }

    /** ロールを Spring Security の権限（ROLE_USER / ROLE_ADMIN）に変換する */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return loginId; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    /** 利用停止中のユーザーはログインできない */
    @Override
    public boolean isEnabled() { return active; }
}
