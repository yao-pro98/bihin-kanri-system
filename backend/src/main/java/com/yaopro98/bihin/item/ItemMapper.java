package com.yaopro98.bihin.item;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 備品テーブルのデータアクセス（SQL は resources/mapper/ItemMapper.xml）
 */
@Mapper
public interface ItemMapper {

    /** 条件に合う備品を備品番号順に取得する（ページング条件があれば該当ページのみ） */
    List<ItemDto> search(ItemSearchCondition cond);

    /** 条件に合う備品の件数 */
    long count(ItemSearchCondition cond);

    /** 備品IDで1件取得する（存在しない場合は null） */
    ItemDto findById(@Param("itemId") Long itemId);

    /** 備品番号の重複件数（excludeItemId の備品は除く。新規登録時は null） */
    int countByItemCode(@Param("itemCode") String itemCode, @Param("excludeItemId") Long excludeItemId);

    /** 備品を登録する */
    int insert(@Param("form") ItemForm form);

    /** 備品を更新する */
    int update(@Param("itemId") Long itemId, @Param("form") ItemForm form);

    /** 備品ステータスを更新する（現在のステータスが fromStatus の場合のみ。更新件数を返す） */
    int updateStatus(@Param("itemId") Long itemId,
                     @Param("fromStatus") String fromStatus,
                     @Param("toStatus") String toStatus);
}
