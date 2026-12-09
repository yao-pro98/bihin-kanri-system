package com.yaopro98.bihin.admin;

/**
 * ダッシュボードの件数（F12）
 */
public class DashboardDto {

    /** 承認待ち */
    private int requestedCount;
    /** 受取待ち（承認済） */
    private int approvedCount;
    /** 貸出中 */
    private int onLoanCount;
    /** 延滞 */
    private int overdueCount;
    /** 貸出可の備品数 */
    private int availableItemCount;
    /** 備品総数（利用停止を除く） */
    private int totalItemCount;

    public int getRequestedCount() { return requestedCount; }
    public void setRequestedCount(int requestedCount) { this.requestedCount = requestedCount; }

    public int getApprovedCount() { return approvedCount; }
    public void setApprovedCount(int approvedCount) { this.approvedCount = approvedCount; }

    public int getOnLoanCount() { return onLoanCount; }
    public void setOnLoanCount(int onLoanCount) { this.onLoanCount = onLoanCount; }

    public int getOverdueCount() { return overdueCount; }
    public void setOverdueCount(int overdueCount) { this.overdueCount = overdueCount; }

    public int getAvailableItemCount() { return availableItemCount; }
    public void setAvailableItemCount(int availableItemCount) { this.availableItemCount = availableItemCount; }

    public int getTotalItemCount() { return totalItemCount; }
    public void setTotalItemCount(int totalItemCount) { this.totalItemCount = totalItemCount; }
}
