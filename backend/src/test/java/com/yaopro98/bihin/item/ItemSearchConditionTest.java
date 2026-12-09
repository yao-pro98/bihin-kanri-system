package com.yaopro98.bihin.item;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ItemSearchCondition 単体テスト（ページング・LIKE 検索のエスケープ）
 * テスト仕様書 UT-S01〜UT-S03 に対応する。
 */
class ItemSearchConditionTest {

    @Test
    @DisplayName("UT-S01 ページング：2ページ目は 21件目（offset 20）から 20件")
    void paging() {
        ItemSearchCondition cond = new ItemSearchCondition();
        cond.setPage(2);
        assertThat(cond.getOffset()).isEqualTo(20);
        assertThat(cond.getLimit()).isEqualTo(20);
    }

    @Test
    @DisplayName("UT-S02 ページング：0 以下のページ番号は 1ページ目として扱う")
    void invalidPage() {
        ItemSearchCondition cond = new ItemSearchCondition();
        cond.setPage(0);
        assertThat(cond.getOffset()).isZero();
    }

    @Test
    @DisplayName("UT-S03 キーワード：% と _ はエスケープし、空白のみは条件なしとする")
    void keywordEscape() {
        ItemSearchCondition cond = new ItemSearchCondition();
        cond.setKeyword(" 50%_off ");
        assertThat(cond.getKeywordForLike()).isEqualTo("50\\%\\_off");
        cond.setKeyword("   ");
        assertThat(cond.getKeywordForLike()).isNull();
    }
}
