/** 貸出ステータス（テーブル定義書 loans.status） */
export type LoanStatus = 'REQUESTED' | 'APPROVED' | 'REJECTED' | 'CANCELED' | 'ON_LOAN' | 'RETURNED';

/** 貸出履歴（GET /api/loans/mine）の1件分 */
export interface Loan {
  loanId: number;
  itemId: number;
  itemCode: string;
  itemName: string;
  plannedStartDate: string;
  plannedReturnDate: string;
  purpose: string;
  status: LoanStatus;
  rejectReason: string | null;
  lentAt: string | null;
  returnedAt: string | null;
  createdAt: string;
}

/** 貸出申請（POST /api/loans）のリクエスト */
export interface LoanApplyRequest {
  itemId: number;
  plannedStartDate: string;
  plannedReturnDate: string;
  purpose: string;
}

export const LOAN_STATUS_LABEL: Record<LoanStatus, string> = {
  REQUESTED: '申請中',
  APPROVED: '承認済',
  REJECTED: '却下',
  CANCELED: '取消',
  ON_LOAN: '貸出中',
  RETURNED: '返却済',
};

export const LOAN_STATUS_COLOR: Record<LoanStatus, 'info' | 'success' | 'error' | 'default' | 'warning'> = {
  REQUESTED: 'info',
  APPROVED: 'success',
  REJECTED: 'error',
  CANCELED: 'default',
  ON_LOAN: 'warning',
  RETURNED: 'default',
};
