import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import * as authApi from '../api/auth';
import type { LoginUser } from '../types/user';

interface AuthContextValue {
  /** ログイン中ユーザー（未ログインなら null） */
  user: LoginUser | null;
  /** 起動時のログイン状態確認中かどうか */
  loading: boolean;
  /** ログインし、ログインしたユーザーを返す */
  login: (loginId: string, password: string) => Promise<LoginUser>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

/** ログイン状態をアプリ全体で共有する */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<LoginUser | null>(null);
  const [loading, setLoading] = useState(true);

  // 画面を開いた時点でセッションが有効か確認する
  useEffect(() => {
    authApi
      .fetchMe()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, []);

  const login = async (loginId: string, password: string) => {
    const loggedIn = await authApi.login(loginId, password);
    setUser(loggedIn);
    return loggedIn;
  };

  const logout = async () => {
    await authApi.logout();
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>{children}</AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth は AuthProvider の中で使用してください');
  return ctx;
}
