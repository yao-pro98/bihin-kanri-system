package com.yaopro98.bihin.item;

/**
 * 備品一覧の1行分のデータ
 */
public class ItemDto {

    /** 備品ID */
    private Long itemId;
    /** 備品番号 */
    private String itemCode;
    /** 備品名 */
    private String itemName;
    /** 分類ID */
    private Integer categoryId;
    /** 機能室ID */
    private Integer roomId;
    /** 分類名 */
    private String categoryName;
    /** 機能室名 */
    private String roomName;
    /** ステータス */
    private String status;
    /** 備考 */
    private String note;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public Integer getRoomId() { return roomId; }
    public void setRoomId(Integer roomId) { this.roomId = roomId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
