package com.yaopro98.bihin.item;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

/**
 * 備品テーブルのデータアクセス（SQL は resources/mapper/ItemMapper.xml）
 */
@Mapper
public interface ItemMapper {

    /** 利用停止以外の備品を備品番号順に取得する */
    List<ItemDto> findAll();
}
