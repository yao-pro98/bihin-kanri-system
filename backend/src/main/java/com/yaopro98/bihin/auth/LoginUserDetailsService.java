package com.yaopro98.bihin.auth;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.yaopro98.bihin.user.User;
import com.yaopro98.bihin.user.UserMapper;

/**
 * ログインIDからユーザーを読み込む
 */
@Service
public class LoginUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    public LoginUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        User user = userMapper.findByLoginId(loginId);
        if (user == null) {
            throw new UsernameNotFoundException("user not found");
        }
        return new LoginUser(user);
    }
}
