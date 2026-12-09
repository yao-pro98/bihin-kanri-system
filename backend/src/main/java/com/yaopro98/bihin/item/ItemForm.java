package com.yaopro98.bihin.item;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 備品の登録・更新リクエスト（F08）
 */
public record ItemForm(
        @NotBlank @Size(max = 20) @Pattern(regexp = "[A-Za-z0-9-]+") String itemCode,
        @NotBlank @Size(max = 100) String itemName,
        @NotNull Integer categoryId,
        @NotNull Integer roomId,
        @NotBlank String status,
        @Size(max = 500) String note) {
}
