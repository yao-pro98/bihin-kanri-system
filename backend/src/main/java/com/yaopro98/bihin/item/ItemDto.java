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
    /** 分類名 */
    private String categoryName;
    /** 機能室名 */
    private String roomName;
    /** ステータス */
    private String status;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
