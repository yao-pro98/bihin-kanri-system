package com.yaopro98.bihin.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * ユーザー更新リクエスト（F09）。password が空ならパスワードは変更しない。
 */
public record UserUpdateForm(
        @NotBlank @Size(max = 50) String userName,
        @NotBlank @Pattern(regexp = "USER|ADMIN") String role,
        @NotNull Boolean isActive,
        @Pattern(regexp = "^$|" + AdminUserService.PASSWORD_PATTERN) String password) {
}
