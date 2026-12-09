package com.yaopro98.bihin.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 申請却下リクエスト（F06：却下理由は必須、200文字以内）
 */
public record RejectRequest(@NotBlank @Size(max = 200) String reason) {
}
