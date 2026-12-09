package com.yaopro98.bihin.item;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yaopro98.bihin.common.PageResponse;

/**
 * 備品 API（F02 備品一覧・検索、F03 備品詳細）
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /** 備品検索 GET /api/items?keyword=&categoryId=&roomId=&status=&page=1 */
    @GetMapping
    public PageResponse<ItemDto> list(@RequestParam(name = "keyword", required = false) String keyword,
                                      @RequestParam(name = "categoryId", required = false) Integer categoryId,
                                      @RequestParam(name = "roomId", required = false) Integer roomId,
                                      @RequestParam(name = "status", required = false) String status,
                                      @RequestParam(name = "page", defaultValue = "1") int page) {
        ItemSearchCondition cond = new ItemSearchCondition();
        cond.setKeyword(keyword);
        cond.setCategoryId(categoryId);
        cond.setRoomId(roomId);
        cond.setStatus(status);
        cond.setIncludeDisabled(false);
        return itemService.search(cond, page);
    }

    /** 備品詳細取得 GET /api/items/{itemId} */
    @GetMapping("/{itemId}")
    public ItemDto detail(@PathVariable("itemId") Long itemId) {
        return itemService.getItem(itemId);
    }
}
