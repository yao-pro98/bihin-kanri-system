import { apiFetch } from './client';
import { toQuery } from './query';
import type { Item, ItemForm, ItemSearchParams } from '../types/item';
import type { Page } from '../types/page';

/** 備品検索（利用停止を含む） */
export function searchAdminItems(params: ItemSearchParams): Promise<Page<Item>> {
  return apiFetch<Page<Item>>(`/api/admin/items${toQuery({ ...params })}`);
}

/** CSV ダウンロード URL（検索条件は一覧と同じ） */
export function adminItemsCsvUrl(params: ItemSearchParams): string {
  return `/api/admin/items/csv${toQuery({ ...params, page: undefined })}`;
}

export function fetchAdminItem(itemId: number): Promise<Item> {
  return apiFetch<Item>(`/api/admin/items/${itemId}`);
}

export function createItem(form: ItemForm): Promise<void> {
  return apiFetch<void>('/api/admin/items', { method: 'POST', body: JSON.stringify(form) });
}

export function updateItem(itemId: number, form: ItemForm): Promise<void> {
  return apiFetch<void>(`/api/admin/items/${itemId}`, { method: 'PUT', body: JSON.stringify(form) });
}
