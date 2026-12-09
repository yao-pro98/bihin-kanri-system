import { apiFetch } from './client';
import type { AdminUser, UserForm } from '../types/adminUser';

export function fetchAdminUsers(): Promise<AdminUser[]> {
  return apiFetch<AdminUser[]>('/api/admin/users');
}

export function fetchAdminUser(userId: number): Promise<AdminUser> {
  return apiFetch<AdminUser>(`/api/admin/users/${userId}`);
}

export function createUser(form: UserForm): Promise<void> {
  const { loginId, userName, role, password } = form;
  return apiFetch<void>('/api/admin/users', {
    method: 'POST',
    body: JSON.stringify({ loginId, userName, role, password }),
  });
}

export function updateUser(userId: number, form: UserForm): Promise<void> {
  const { userName, role, isActive, password } = form;
  return apiFetch<void>(`/api/admin/users/${userId}`, {
    method: 'PUT',
    body: JSON.stringify({ userName, role, isActive, password }),
  });
}
