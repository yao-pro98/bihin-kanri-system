package com.yaopro98.bihin.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.common.NotFoundException;
import com.yaopro98.bihin.item.ItemMapper;
import com.yaopro98.bihin.loan.LoanMapper;

/**
 * AdminLoanService 単体テスト（承認・貸出・返却、日数計算）
 * テスト仕様書 UT-A01〜UT-A09 に対応する。
 */
@ExtendWith(MockitoExtension.class)
class AdminLoanServiceTest {

    private static final Long ADMIN_ID = 1L;
    private static final Long LOAN_ID = 10L;
    private static final Long ITEM_ID = 5L;
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    @Mock
    private AdminLoanMapper adminLoanMapper;

    @Mock
    private LoanMapper loanMapper;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private AdminLoanService adminLoanService;

    private static AdminLoanDto loan(String status) {
        AdminLoanDto loan = new AdminLoanDto();
        loan.setLoanId(LOAN_ID);
        loan.setItemId(ITEM_ID);
        loan.setStatus(status);
        loan.setPlannedStartDate(TODAY);
        loan.setPlannedReturnDate(TODAY.plusDays(3));
        return loan;
    }

    @Test
    @DisplayName("UT-A01 承認：重なる貸出がなければ承認できる")
    void approveSuccess() {
        when(adminLoanMapper.findById(LOAN_ID)).thenReturn(loan("REQUESTED"));
        when(adminLoanMapper.approve(LOAN_ID, ADMIN_ID)).thenReturn(1);
        assertThatCode(() -> adminLoanService.approve(ADMIN_ID, LOAN_ID)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("UT-A02 承認：同じ備品で期間が重なる承認済・貸出中がある場合はエラー（R05）")
    void approveOverlapping() {
        when(adminLoanMapper.findById(LOAN_ID)).thenReturn(loan("REQUESTED"));
        when(loanMapper.countOverlapping(ITEM_ID, TODAY, TODAY.plusDays(3))).thenReturn(1);
        assertThatThrownBy(() -> adminLoanService.approve(ADMIN_ID, LOAN_ID))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("期間が重なる");
        verify(adminLoanMapper, never()).approve(anyLong(), anyLong());
    }

    @Test
    @DisplayName("UT-A03 承認：申請中でない（他の管理者が先に処理した）場合はエラー")
    void approveStatusChanged() {
        when(adminLoanMapper.findById(LOAN_ID)).thenReturn(loan("APPROVED"));
        when(adminLoanMapper.approve(LOAN_ID, ADMIN_ID)).thenReturn(0);
        assertThatThrownBy(() -> adminLoanService.approve(ADMIN_ID, LOAN_ID))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("状態が変更されています");
    }

    @Test
    @DisplayName("UT-A04 存在しない貸出IDの場合は NotFound")
    void notFound() {
        when(adminLoanMapper.findById(LOAN_ID)).thenReturn(null);
        assertThatThrownBy(() -> adminLoanService.approve(ADMIN_ID, LOAN_ID))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("UT-A05 貸出登録：備品を貸出可 → 貸出中に更新する")
    void lendSuccess() {
        when(adminLoanMapper.findById(LOAN_ID)).thenReturn(loan("APPROVED"));
        when(adminLoanMapper.lend(LOAN_ID)).thenReturn(1);
        when(itemMapper.updateStatus(ITEM_ID, "AVAILABLE", "ON_LOAN")).thenReturn(1);
        assertThatCode(() -> adminLoanService.lend(ADMIN_ID, LOAN_ID)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("UT-A06 貸出登録：備品が貸出可でない（修理中など）場合はエラー")
    void lendItemNotAvailable() {
        when(adminLoanMapper.findById(LOAN_ID)).thenReturn(loan("APPROVED"));
        when(adminLoanMapper.lend(LOAN_ID)).thenReturn(1);
        when(itemMapper.updateStatus(ITEM_ID, "AVAILABLE", "ON_LOAN")).thenReturn(0);
        assertThatThrownBy(() -> adminLoanService.lend(ADMIN_ID, LOAN_ID))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("貸出できない状態");
    }

    @Test
    @DisplayName("UT-A07 返却登録：備品を貸出中 → 貸出可に戻す")
    void returnSuccess() {
        when(adminLoanMapper.findById(LOAN_ID)).thenReturn(loan("ON_LOAN"));
        when(adminLoanMapper.returnItem(LOAN_ID)).thenReturn(1);
        adminLoanService.returnItem(ADMIN_ID, LOAN_ID);
        verify(itemMapper).updateStatus(ITEM_ID, "ON_LOAN", "AVAILABLE");
    }

    @Test
    @DisplayName("UT-A08 日数計算：貸出中・延滞中は利用日数と延滞日数を計算する")
    void fillDaysOverdue() {
        AdminLoanDto loan = loan("ON_LOAN");
        loan.setPlannedReturnDate(TODAY.minusDays(3));
        loan.setLentAt(LocalDateTime.of(2026, 12, 1, 10, 0));
        AdminLoanService.fillDays(loan, TODAY);
        assertThat(loan.getUsedDays()).isEqualTo(10); // 12/1〜12/10
        assertThat(loan.getOverdueDays()).isEqualTo(3);
    }

    @Test
    @DisplayName("UT-A09 日数計算：返却済は貸出日〜返却日、延滞日数は 0。未貸出は利用日数なし")
    void fillDaysReturnedAndNotLent() {
        AdminLoanDto returned = loan("RETURNED");
        returned.setPlannedReturnDate(TODAY.minusDays(10));
        returned.setLentAt(LocalDateTime.of(2026, 11, 10, 9, 0));
        returned.setReturnedAt(LocalDateTime.of(2026, 11, 12, 17, 0));
        AdminLoanService.fillDays(returned, TODAY);
        assertThat(returned.getUsedDays()).isEqualTo(3); // 11/10〜11/12
        assertThat(returned.getOverdueDays()).isZero();

        AdminLoanDto approved = loan("APPROVED");
        AdminLoanService.fillDays(approved, TODAY);
        assertThat(approved.getUsedDays()).isNull();
        assertThat(approved.getOverdueDays()).isZero();
    }
}
