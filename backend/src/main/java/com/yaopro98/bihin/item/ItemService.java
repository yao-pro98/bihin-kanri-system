package com.yaopro98.bihin.item;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * 備品に関する業務処理
 */
@Service
public class ItemService {

    private final ItemMapper itemMapper;

    public ItemService(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    /** 備品一覧を取得する */
    public List<ItemDto> getItems() {
        return itemMapper.findAll();
    }
}
