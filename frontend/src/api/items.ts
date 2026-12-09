import { apiFetch } from './client';
import { toQuery } from './query';
import type { Item, ItemSearchParams } from '../types/item';
import type { Page } from '../types/page';

/** 備品検索（F02） */
export function searchItems(params: ItemSearchParams): Promise<Page<Item>> {
  return apiFetch<Page<Item>>(`/api/items${toQuery({ ...params })}`);
}

/** 備品詳細を取得する */
export function fetchItem(itemId: number): Promise<Item> {
  return apiFetch<Item>(`/api/items/${itemId}`);
}
