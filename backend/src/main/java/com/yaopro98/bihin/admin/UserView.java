package com.yaopro98.bihin.admin;

import com.yaopro98.bihin.user.User;

/**
 * ユーザー一覧・詳細のレスポンス（パスワードは含めない）
 */
public record UserView(Long userId, String loginId, String userName, String role, boolean isActive) {

    public static UserView from(User u) {
        return new UserView(u.getUserId(), u.getLoginId(), u.getUserName(), u.getRole(),
                Boolean.TRUE.equals(u.getIsActive()));
    }
}
