package com.yaopro98.bihin.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * ユーザー登録リクエスト（F09）
 */
public record UserCreateForm(
        @NotBlank @Size(max = 20) @Pattern(regexp = "[A-Za-z0-9]+") String loginId,
        @NotBlank @Size(max = 50) String userName,
        @NotBlank @Pattern(regexp = "USER|ADMIN") String role,
        /** 要件定義書 非機能要件：8文字以上、英字と数字を含む */
        @NotBlank @Pattern(regexp = AdminUserService.PASSWORD_PATTERN) String password) {
}
