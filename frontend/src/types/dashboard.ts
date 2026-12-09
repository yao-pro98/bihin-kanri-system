/** ダッシュボードの件数（F12） */
export interface Dashboard {
  requestedCount: number;
  approvedCount: number;
  onLoanCount: number;
  overdueCount: number;
  availableItemCount: number;
  totalItemCount: number;
}
