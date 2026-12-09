package com.yaopro98.bihin.loan;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 貸出申請リクエスト（F04）
 */
public record LoanApplyRequest(
        @NotNull Long itemId,
        @NotNull LocalDate plannedStartDate,
        @NotNull LocalDate plannedReturnDate,
        @NotBlank @Size(max = 200) String purpose) {
}
