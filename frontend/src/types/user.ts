/** ロール（テーブル定義書 users.role） */
export type Role = 'USER' | 'ADMIN';

/** ログイン中ユーザー（GET /api/auth/me のレスポンス） */
export interface LoginUser {
  userId: number;
  loginId: string;
  userName: string;
  role: Role;
}

export const ROLE_LABEL: Record<Role, string> = {
  USER: '一般ユーザー',
  ADMIN: '管理者',
};
