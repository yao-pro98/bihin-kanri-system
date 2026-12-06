import { apiFetch } from './client';
import type { Item } from '../types/item';

/** 備品一覧を取得する */
export function fetchItems(): Promise<Item[]> {
  return apiFetch<Item[]>('/api/items');
}
