package com.yaopro98.bihin.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * ログインリクエスト
 */
public record LoginRequest(
        @NotBlank String loginId,
        @NotBlank String password) {
}
