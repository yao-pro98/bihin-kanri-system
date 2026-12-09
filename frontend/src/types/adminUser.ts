import type { Role } from './user';

/** ユーザー（GET /api/admin/users） */
export interface AdminUser {
  userId: number;
  loginId: string;
  userName: string;
  role: Role;
  isActive: boolean;
}

/** ユーザー登録・更新フォーム（F09） */
export interface UserForm {
  loginId: string;
  userName: string;
  role: Role;
  isActive: boolean;
  /** 登録時は必須、更新時は空なら変更しない */
  password: string;
}
