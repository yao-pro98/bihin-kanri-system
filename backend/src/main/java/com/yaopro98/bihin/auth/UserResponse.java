package com.yaopro98.bihin.auth;

/**
 * ログインユーザー情報のレスポンス（パスワードは含めない）
 */
public record UserResponse(Long userId, String loginId, String userName, String role) {

    public static UserResponse from(LoginUser user) {
        return new UserResponse(user.getUserId(), user.getUsername(), user.getUserName(), user.getRole());
    }
}
