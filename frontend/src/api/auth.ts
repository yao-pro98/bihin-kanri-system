import { apiFetch } from './client';
import type { LoginUser } from '../types/user';

/** ログイン */
export function login(loginId: string, password: string): Promise<LoginUser> {
  return apiFetch<LoginUser>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ loginId, password }),
  });
}

/** ログアウト */
export function logout(): Promise<void> {
  return apiFetch<void>('/api/auth/logout', { method: 'POST' });
}

/** ログイン中ユーザーの取得（未ログインなら ApiError 401） */
export function fetchMe(): Promise<LoginUser> {
  return apiFetch<LoginUser>('/api/auth/me');
}
