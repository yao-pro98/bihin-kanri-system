/** 備品ステータス（テーブル定義書 items.status） */
export type ItemStatus = 'AVAILABLE' | 'ON_LOAN' | 'REPAIR' | 'DISABLED';

/** 備品一覧 API（GET /api/items）のレスポンス1件分 */
export interface Item {
  itemId: number;
  itemCode: string;
  itemName: string;
  categoryName: string;
  roomName: string;
  status: ItemStatus;
}

/** ステータスの表示名 */
export const ITEM_STATUS_LABEL: Record<ItemStatus, string> = {
  AVAILABLE: '貸出可',
  ON_LOAN: '貸出中',
  REPAIR: '修理中',
  DISABLED: '利用停止',
};
