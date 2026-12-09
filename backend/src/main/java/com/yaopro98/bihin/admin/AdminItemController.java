package com.yaopro98.bihin.admin;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yaopro98.bihin.common.CsvWriter;
import com.yaopro98.bihin.common.PageResponse;
import com.yaopro98.bihin.item.ItemDto;
import com.yaopro98.bihin.item.ItemForm;
import com.yaopro98.bihin.item.ItemSearchCondition;
import com.yaopro98.bihin.item.ItemService;

import jakarta.validation.Valid;

/**
 * 管理者用 備品 API（F08 備品マスタ管理、F11 CSV出力）
 */
@RestController
@RequestMapping("/api/admin/items")
public class AdminItemController {

    private static final Map<String, String> STATUS_LABEL = Map.of(
            "AVAILABLE", "貸出可", "ON_LOAN", "貸出中", "REPAIR", "修理中", "DISABLED", "利用停止");

    private final ItemService itemService;

    public AdminItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /** 備品検索（利用停止を含む） GET /api/admin/items */
    @GetMapping
    public PageResponse<ItemDto> list(@RequestParam(name = "keyword", required = false) String keyword,
                                      @RequestParam(name = "categoryId", required = false) Integer categoryId,
                                      @RequestParam(name = "roomId", required = false) Integer roomId,
                                      @RequestParam(name = "status", required = false) String status,
                                      @RequestParam(name = "page", defaultValue = "1") int page) {
        return itemService.search(condition(keyword, categoryId, roomId, status), page);
    }

    /** 備品一覧 CSV 出力 GET /api/admin/items/csv（検索条件は一覧と同じ） */
    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv(@RequestParam(name = "keyword", required = false) String keyword,
                                      @RequestParam(name = "categoryId", required = false) Integer categoryId,
                                      @RequestParam(name = "roomId", required = false) Integer roomId,
                                      @RequestParam(name = "status", required = false) String status) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] {"備品番号", "備品名", "分類", "機能室", "状態", "備考"});
        for (ItemDto i : itemService.searchAll(condition(keyword, categoryId, roomId, status))) {
            rows.add(new String[] {i.getItemCode(), i.getItemName(), i.getCategoryName(), i.getRoomName(),
                    STATUS_LABEL.getOrDefault(i.getStatus(), i.getStatus()), i.getNote()});
        }
        String fileName = "items_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        return CsvWriter.download(fileName, rows);
    }

    /** 備品詳細 GET /api/admin/items/{itemId} */
    @GetMapping("/{itemId}")
    public ItemDto detail(@PathVariable("itemId") Long itemId) {
        return itemService.getItemForAdmin(itemId);
    }

    /** 備品登録 POST /api/admin/items */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@Valid @RequestBody ItemForm form) {
        itemService.create(form);
    }

    /** 備品更新 PUT /api/admin/items/{itemId} */
    @PutMapping("/{itemId}")
    public void update(@PathVariable("itemId") Long itemId, @Valid @RequestBody ItemForm form) {
        itemService.update(itemId, form);
    }

    private static ItemSearchCondition condition(String keyword, Integer categoryId, Integer roomId, String status) {
        ItemSearchCondition cond = new ItemSearchCondition();
        cond.setKeyword(keyword);
        cond.setCategoryId(categoryId);
        cond.setRoomId(roomId);
        cond.setStatus(status);
        cond.setIncludeDisabled(true);
        return cond;
    }
}
