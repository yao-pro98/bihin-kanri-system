import { apiFetch } from './client';
import { toQuery } from './query';
import type { AdminLoan } from '../types/adminLoan';
import type { Dashboard } from '../types/dashboard';
import type { LoanStatus } from '../types/loan';

/** 貸出一覧（status 未指定なら全件） */
export function fetchAdminLoans(params: { status?: LoanStatus; overdueOnly?: boolean } = {}): Promise<AdminLoan[]> {
  return apiFetch<AdminLoan[]>(`/api/admin/loans${toQuery({ ...params })}`);
}

/** 貸出履歴 CSV ダウンロード URL（F11） */
export function adminLoansCsvUrl(params: { status?: LoanStatus; overdueOnly?: boolean } = {}): string {
  return `/api/admin/loans/csv${toQuery({ ...params })}`;
}

/** ダッシュボード（F12） */
export function fetchDashboard(): Promise<Dashboard> {
  return apiFetch<Dashboard>('/api/admin/loans/dashboard');
}

export function approveLoan(loanId: number): Promise<void> {
  return apiFetch<void>(`/api/admin/loans/${loanId}/approve`, { method: 'POST' });
}

export function rejectLoan(loanId: number, reason: string): Promise<void> {
  return apiFetch<void>(`/api/admin/loans/${loanId}/reject`, { method: 'POST', body: JSON.stringify({ reason }) });
}

export function lendLoan(loanId: number): Promise<void> {
  return apiFetch<void>(`/api/admin/loans/${loanId}/lend`, { method: 'POST' });
}

export function returnLoan(loanId: number): Promise<void> {
  return apiFetch<void>(`/api/admin/loans/${loanId}/return`, { method: 'POST' });
}
