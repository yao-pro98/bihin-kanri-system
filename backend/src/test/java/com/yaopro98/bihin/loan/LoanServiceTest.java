package com.yaopro98.bihin.loan;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.item.ItemDto;
import com.yaopro98.bihin.item.ItemService;

/**
 * LoanService 単体テスト（貸出申請の業務ルール R01〜R06）
 * テスト仕様書 UT-L01〜UT-L13 に対応する。
 */
@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);
    private static final Long USER_ID = 2L;
    private static final Long ITEM_ID = 1L;

    @Mock
    private LoanMapper loanMapper;

    @Mock
    private ItemService itemService;

    @InjectMocks
    private LoanService loanService;

    private static ItemDto item(String status) {
        ItemDto item = new ItemDto();
        item.setItemId(ITEM_ID);
        item.setStatus(status);
        return item;
    }

    private static LoanApplyRequest request(LocalDate start, LocalDate end) {
        return new LoanApplyRequest(ITEM_ID, start, end, "ゼミ発表で使用");
    }

    private void available() {
        when(itemService.getItem(ITEM_ID)).thenReturn(item("AVAILABLE"));
    }

    @Test
    @DisplayName("UT-L01 正常：条件を満たす申請は登録される")
    void applySuccess() {
        available();
        loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(3)), TODAY);
        verify(loanMapper).insert(ITEM_ID, USER_ID, TODAY, TODAY.plusDays(3), "ゼミ発表で使用");
    }

    @Test
    @DisplayName("UT-L02 R06：貸出可以外の備品は申請できない")
    void itemNotAvailable() {
        when(itemService.getItem(ITEM_ID)).thenReturn(item("REPAIR"));
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(3)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("現在貸出できません");
        verify(loanMapper, never()).insert(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("UT-L03 R02：貸出予定日が過去日の場合はエラー")
    void startDateInPast() {
        available();
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY.minusDays(1), TODAY.plusDays(3)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("30日後までの日付");
    }

    @Test
    @DisplayName("UT-L04 R02：貸出予定日が31日後の場合はエラー（30日後は可）")
    void startDateTooFar() {
        available();
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY.plusDays(31), TODAY.plusDays(32)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("30日後までの日付");
        assertThatCode(() -> loanService.apply(USER_ID, request(TODAY.plusDays(30), TODAY.plusDays(31)), TODAY))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("UT-L05 R01：返却予定日が貸出予定日より前の場合はエラー")
    void returnBeforeStart() {
        available();
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY.plusDays(3), TODAY.plusDays(2)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("貸出予定日以降");
    }

    @Test
    @DisplayName("UT-L06 R01：貸出期間が14日を超える場合はエラー（ちょうど14日は可）")
    void periodTooLong() {
        available();
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(15)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("最大14日間");
        assertThatCode(() -> loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(14)), TODAY))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("UT-L07 R01：貸出予定日と返却予定日が同じ日（当日返却）は可")
    void sameDayReturn() {
        available();
        assertThatCode(() -> loanService.apply(USER_ID, request(TODAY, TODAY), TODAY))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("UT-L08 R04：延滞中の貸出がある場合はエラー")
    void hasOverdue() {
        available();
        when(loanMapper.countOverdueByUserId(USER_ID, TODAY)).thenReturn(1);
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(3)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("延滞中");
    }

    @Test
    @DisplayName("UT-L09 R03：申請中・承認済・貸出中が3件ある場合はエラー")
    void tooManyActive() {
        available();
        when(loanMapper.countActiveByUserId(USER_ID)).thenReturn(3);
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(3)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("3件まで");
    }

    @Test
    @DisplayName("UT-L10 R03：申請中・承認済・貸出中が2件なら申請できる")
    void twoActiveIsOk() {
        available();
        when(loanMapper.countActiveByUserId(USER_ID)).thenReturn(2);
        assertThatCode(() -> loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(3)), TODAY))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("UT-L11 R05：期間が重なる承認済・貸出中がある場合はエラー")
    void overlapping() {
        available();
        when(loanMapper.countOverlapping(ITEM_ID, TODAY, TODAY.plusDays(3))).thenReturn(1);
        assertThatThrownBy(() -> loanService.apply(USER_ID, request(TODAY, TODAY.plusDays(3)), TODAY))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("すでに予約されています");
    }

    @Test
    @DisplayName("UT-L12 取消：本人の申請中の申請は取り消せる")
    void cancelSuccess() {
        when(loanMapper.cancel(10L, USER_ID)).thenReturn(1);
        assertThatCode(() -> loanService.cancel(USER_ID, 10L)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("UT-L13 取消：申請中以外・他人の申請は取り消せない")
    void cancelFailed() {
        when(loanMapper.cancel(10L, USER_ID)).thenReturn(0);
        assertThatThrownBy(() -> loanService.cancel(USER_ID, 10L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("取り消せません");
    }
}
