package com.yaopro98.bihin.master;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

/**
 * 分類・機能室マスタのデータアクセス
 */
@Mapper
public interface MasterMapper {

    /** 分類一覧（表示順） */
    List<OptionDto> findCategories();

    /** 機能室一覧（ID順） */
    List<OptionDto> findRooms();
}
