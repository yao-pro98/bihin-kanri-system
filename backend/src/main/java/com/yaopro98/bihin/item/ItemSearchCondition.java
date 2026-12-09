package com.yaopro98.bihin.item;

/**
 * 備品検索条件（F02）
 */
public class ItemSearchCondition {

    /** 1ページの件数（要件定義書 F02） */
    public static final int PAGE_SIZE = 20;

    /** 備品名・備品番号（部分一致） */
    private String keyword;
    private Integer categoryId;
    private Integer roomId;
    private String status;
    /** true なら利用停止も含める（管理者の備品管理用） */
    private boolean includeDisabled;
    /** 取得開始位置（null ならページングしない） */
    private Integer offset;
    private Integer limit;

    /** LIKE 検索用にエスケープしたキーワード */
    public String getKeywordForLike() {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** ページ番号（1始まり）からページング条件を設定する */
    public void setPage(int page) {
        int p = Math.max(page, 1);
        this.offset = (p - 1) * PAGE_SIZE;
        this.limit = PAGE_SIZE;
    }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public Integer getRoomId() { return roomId; }
    public void setRoomId(Integer roomId) { this.roomId = roomId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = (status == null || status.isBlank()) ? null : status; }

    public boolean isIncludeDisabled() { return includeDisabled; }
    public void setIncludeDisabled(boolean includeDisabled) { this.includeDisabled = includeDisabled; }

    public Integer getOffset() { return offset; }
    public Integer getLimit() { return limit; }
}
