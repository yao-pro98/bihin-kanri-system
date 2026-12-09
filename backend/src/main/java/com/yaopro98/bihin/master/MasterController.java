package com.yaopro98.bihin.master;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * マスタ API（検索条件・登録画面のプルダウン用）
 */
@RestController
@RequestMapping("/api/masters")
public class MasterController {

    private final MasterMapper masterMapper;

    public MasterController(MasterMapper masterMapper) {
        this.masterMapper = masterMapper;
    }

    /** 分類一覧 GET /api/masters/categories */
    @GetMapping("/categories")
    public List<OptionDto> categories() {
        return masterMapper.findCategories();
    }

    /** 機能室一覧 GET /api/masters/rooms */
    @GetMapping("/rooms")
    public List<OptionDto> rooms() {
        return masterMapper.findRooms();
    }
}
