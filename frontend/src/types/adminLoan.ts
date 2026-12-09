import type { LoanStatus } from './loan';

/** 管理者用 貸出データ（GET /api/admin/loans） */
export interface AdminLoan {
  loanId: number;
  itemId: number;
  itemCode: string;
  itemName: string;
  userId: number;
  loginId: string;
  userName: string;
  plannedStartDate: string;
  plannedReturnDate: string;
  purpose: string;
  status: LoanStatus;
  rejectReason: string | null;
  approverName: string | null;
  approvedAt: string | null;
  lentAt: string | null;
  returnedAt: string | null;
  createdAt: string;
  /** 利用日数（貸出中：貸出日〜本日、返却済：貸出日〜返却日） */
  usedDays: number | null;
  /** 延滞日数（延滞していなければ 0） */
  overdueDays: number;
}
