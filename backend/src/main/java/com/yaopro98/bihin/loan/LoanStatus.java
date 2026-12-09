package com.yaopro98.bihin.loan;

/**
 * 貸出ステータス（テーブル定義書 loans.status）
 */
public final class LoanStatus {

    public static final String REQUESTED = "REQUESTED";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public static final String CANCELED = "CANCELED";
    public static final String ON_LOAN = "ON_LOAN";
    public static final String RETURNED = "RETURNED";

    /** 表示名（CSV 出力用） */
    public static String label(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case REQUESTED -> "申請中";
            case APPROVED -> "承認済";
            case REJECTED -> "却下";
            case CANCELED -> "取消";
            case ON_LOAN -> "貸出中";
            case RETURNED -> "返却済";
            default -> status;
        };
    }

    private LoanStatus() {
    }
}
