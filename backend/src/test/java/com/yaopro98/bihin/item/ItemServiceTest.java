package com.yaopro98.bihin.item;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.common.NotFoundException;

/**
 * ItemService 単体テスト（備品詳細・備品マスタ管理）
 * テスト仕様書 UT-I01〜UT-I06 に対応する。
 */
@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemService itemService;

    private static ItemDto item(Long itemId, String status) {
        ItemDto item = new ItemDto();
        item.setItemId(itemId);
        item.setStatus(status);
        return item;
    }

    private static ItemForm form(String status) {
        return new ItemForm("PJ-009", "プロジェクター", 1, 1, status, null);
    }

    @Test
    @DisplayName("UT-I01 詳細：利用停止の備品は一般画面から参照できない")
    void disabledItemNotFound() {
        when(itemMapper.findById(1L)).thenReturn(item(1L, "DISABLED"));
        assertThatThrownBy(() -> itemService.getItem(1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("UT-I02 登録：貸出可で登録できる")
    void createSuccess() {
        itemService.create(form("AVAILABLE"));
        verify(itemMapper).insert(any());
    }

    @Test
    @DisplayName("UT-I03 登録：利用停止・貸出中のステータスでは登録できない")
    void createInvalidStatus() {
        assertThatThrownBy(() -> itemService.create(form("DISABLED"))).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> itemService.create(form("ON_LOAN"))).isInstanceOf(BusinessException.class);
        verify(itemMapper, never()).insert(any());
    }

    @Test
    @DisplayName("UT-I04 登録：備品番号が重複している場合はエラー")
    void createDuplicateCode() {
        when(itemMapper.countByItemCode("PJ-009", null)).thenReturn(1);
        assertThatThrownBy(() -> itemService.create(form("AVAILABLE")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("すでに登録されています");
    }

    @Test
    @DisplayName("UT-I05 更新：貸出中の備品のステータスは変更できない")
    void cannotChangeOnLoanStatus() {
        when(itemMapper.findById(1L)).thenReturn(item(1L, "ON_LOAN"));
        assertThatThrownBy(() -> itemService.update(1L, form("AVAILABLE")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("貸出中の備品");
        verify(itemMapper, never()).update(any(), any());
    }

    @Test
    @DisplayName("UT-I06 更新：貸出中の備品でもステータス以外（名称など）は変更できる")
    void canEditOnLoanItemName() {
        when(itemMapper.findById(1L)).thenReturn(item(1L, "ON_LOAN"));
        assertThatCode(() -> itemService.update(1L, form("ON_LOAN"))).doesNotThrowAnyException();
        verify(itemMapper).update(any(), any());
    }
}
