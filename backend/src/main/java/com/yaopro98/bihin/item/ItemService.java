package com.yaopro98.bihin.item;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.common.NotFoundException;
import com.yaopro98.bihin.common.PageResponse;

/**
 * 備品に関する業務処理（F02 一覧・検索、F03 詳細、F08 備品マスタ管理）
 */
@Service
public class ItemService {

    private static final Logger log = LoggerFactory.getLogger(ItemService.class);

    /** 管理者が画面から設定できるステータス（貸出中は貸出・返却登録でのみ変わる） */
    private static final Set<String> EDITABLE_STATUSES = Set.of("AVAILABLE", "REPAIR", "DISABLED");

    private final ItemMapper itemMapper;

    public ItemService(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    /** 備品検索（ページング） */
    public PageResponse<ItemDto> search(ItemSearchCondition cond, int page) {
        cond.setPage(page);
        long total = itemMapper.count(cond);
        List<ItemDto> content = itemMapper.search(cond);
        return new PageResponse<>(content, total, Math.max(page, 1), ItemSearchCondition.PAGE_SIZE);
    }

    /** 備品検索（全件。CSV 出力用） */
    public List<ItemDto> searchAll(ItemSearchCondition cond) {
        return itemMapper.search(cond);
    }

    /** 備品詳細（一般画面用：存在しない・利用停止の場合は 404） */
    public ItemDto getItem(Long itemId) {
        ItemDto item = itemMapper.findById(itemId);
        if (item == null || "DISABLED".equals(item.getStatus())) {
            throw new NotFoundException("備品が見つかりません");
        }
        return item;
    }

    /** 備品詳細（管理者用：利用停止も取得できる） */
    public ItemDto getItemForAdmin(Long itemId) {
        ItemDto item = itemMapper.findById(itemId);
        if (item == null) {
            throw new NotFoundException("備品が見つかりません");
        }
        return item;
    }

    /** 備品登録（F08） */
    @Transactional
    public void create(ItemForm form) {
        if (!"AVAILABLE".equals(form.status()) && !"REPAIR".equals(form.status())) {
            throw new BusinessException("登録時のステータスは「貸出可」または「修理中」を指定してください");
        }
        checkDuplicateCode(form.itemCode(), null);
        itemMapper.insert(form);
        log.info("備品登録 itemCode={}", form.itemCode());
    }

    /** 備品更新（F08）：貸出中の備品はステータスを変更できない */
    @Transactional
    public void update(Long itemId, ItemForm form) {
        ItemDto current = getItemForAdmin(itemId);
        if ("ON_LOAN".equals(current.getStatus())) {
            if (!"ON_LOAN".equals(form.status())) {
                throw new BusinessException("貸出中の備品はステータスを変更できません。返却登録後に変更してください");
            }
        } else if (!EDITABLE_STATUSES.contains(form.status())) {
            throw new BusinessException("ステータスの指定が正しくありません");
        }
        checkDuplicateCode(form.itemCode(), itemId);
        itemMapper.update(itemId, form);
        log.info("備品更新 itemId={}", itemId);
    }

    private void checkDuplicateCode(String itemCode, Long excludeItemId) {
        if (itemMapper.countByItemCode(itemCode, excludeItemId) > 0) {
            throw new BusinessException("備品番号「" + itemCode + "」はすでに登録されています");
        }
    }
}
