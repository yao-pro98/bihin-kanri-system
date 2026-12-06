package com.yaopro98.bihin.item;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 備品 API
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /** 備品一覧取得 GET /api/items */
    @GetMapping
    public List<ItemDto> list() {
        return itemService.getItems();
    }
}
