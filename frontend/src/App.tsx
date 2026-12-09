import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext';
import RequireAuth from './auth/RequireAuth';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import ItemListPage from './pages/ItemListPage';
import ItemDetailPage from './pages/ItemDetailPage';
import MyLoansPage from './pages/MyLoansPage';
import ApprovalPage from './pages/admin/ApprovalPage';
import LoanManagePage from './pages/admin/LoanManagePage';
import DashboardPage from './pages/admin/DashboardPage';
import ItemManagePage from './pages/admin/ItemManagePage';
import ItemFormPage from './pages/admin/ItemFormPage';
import UserManagePage from './pages/admin/UserManagePage';
import UserFormPage from './pages/admin/UserFormPage';
import type { ReactNode } from 'react';

/** 管理者専用の画面 */
const admin = (page: ReactNode) => <RequireAuth role="ADMIN">{page}</RequireAuth>;

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* SC01 ログイン */}
          <Route path="/login" element={<LoginPage />} />

          {/* ログイン後の画面 */}
          <Route
            element={
              <RequireAuth>
                <Layout />
              </RequireAuth>
            }
          >
            {/* SC02 備品一覧 */}
            <Route path="/" element={<ItemListPage />} />
            {/* SC03 備品詳細・貸出申請 */}
            <Route path="/items/:itemId" element={<ItemDetailPage />} />
            {/* SC04 マイ貸出履歴（一般ユーザーのみ） */}
            <Route
              path="/my-loans"
              element={
                <RequireAuth role="USER">
                  <MyLoansPage />
                </RequireAuth>
              }
            />
            {/* SC05 ダッシュボード（管理者のみ） */}
            <Route path="/admin" element={admin(<DashboardPage />)} />
            {/* SC08・SC09 備品管理（管理者のみ） */}
            <Route path="/admin/items" element={admin(<ItemManagePage />)} />
            <Route path="/admin/items/new" element={admin(<ItemFormPage />)} />
            <Route path="/admin/items/:itemId/edit" element={admin(<ItemFormPage />)} />
            {/* SC10・SC11 ユーザー管理（管理者のみ） */}
            <Route path="/admin/users" element={admin(<UserManagePage />)} />
            <Route path="/admin/users/new" element={admin(<UserFormPage />)} />
            <Route path="/admin/users/:userId/edit" element={admin(<UserFormPage />)} />
            {/* SC06 申請承認（管理者のみ） */}
            <Route
              path="/admin/approvals"
              element={
                <RequireAuth role="ADMIN">
                  <ApprovalPage />
                </RequireAuth>
              }
            />
            {/* SC07 貸出・返却管理（管理者のみ） */}
            <Route
              path="/admin/loans"
              element={
                <RequireAuth role="ADMIN">
                  <LoanManagePage />
                </RequireAuth>
              }
            />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
