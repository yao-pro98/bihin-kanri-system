import { apiFetch } from './client';
import type { Loan, LoanApplyRequest } from '../types/loan';

/** 貸出申請 */
export function applyLoan(req: LoanApplyRequest): Promise<void> {
  return apiFetch<void>('/api/loans', { method: 'POST', body: JSON.stringify(req) });
}

/** 本人の貸出履歴 */
export function fetchMyLoans(): Promise<Loan[]> {
  return apiFetch<Loan[]>('/api/loans/mine');
}

/** 申請取消 */
export function cancelLoan(loanId: number): Promise<void> {
  return apiFetch<void>(`/api/loans/${loanId}/cancel`, { method: 'POST' });
}
