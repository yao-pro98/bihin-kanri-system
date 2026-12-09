import { apiFetch } from './client';
import type { Option } from '../types/master';

export function fetchCategories(): Promise<Option[]> {
  return apiFetch<Option[]>('/api/masters/categories');
}

export function fetchRooms(): Promise<Option[]> {
  return apiFetch<Option[]>('/api/masters/rooms');
}
