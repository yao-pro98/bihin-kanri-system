/** 備品ステータス（テーブル定義書 items.status） */
export type ItemStatus = 'AVAILABLE' | 'ON_LOAN' | 'REPAIR' | 'DISABLED';

/** 備品 API のレスポンス1件分 */
export interface Item {
  itemId: number;
  itemCode: string;
  itemName: string;
  categoryId: number;
  roomId: number;
  categoryName: string;
  roomName: string;
  status: ItemStatus;
  note: string | null;
}

/** 備品検索条件（F02） */
export interface ItemSearchParams {
  keyword?: string;
  categoryId?: number | '';
  roomId?: number | '';
  status?: ItemStatus | '';
  page?: number;
}

/** 備品の登録・更新（F08） */
export interface ItemForm {
  itemCode: string;
  itemName: string;
  categoryId: number | '';
  roomId: number | '';
  status: ItemStatus;
  note: string;
}

/** ステータスの表示名 */
export const ITEM_STATUS_LABEL: Record<ItemStatus, string> = {
  AVAILABLE: '貸出可',
  ON_LOAN: '貸出中',
  REPAIR: '修理中',
  DISABLED: '利用停止',
};

/** ステータスのチップの色 */
export const ITEM_STATUS_COLOR: Record<ItemStatus, 'success' | 'warning' | 'error' | 'default'> = {
  AVAILABLE: 'success',
  ON_LOAN: 'warning',
  REPAIR: 'error',
  DISABLED: 'default',
};
