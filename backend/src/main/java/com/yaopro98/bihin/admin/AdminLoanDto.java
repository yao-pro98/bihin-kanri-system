package com.yaopro98.bihin.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 管理者用の貸出データ（申請者・日数情報を含む）
 */
public class AdminLoanDto {

    private Long loanId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    /** 申請者 */
    private Long userId;
    private String loginId;
    private String userName;
    private LocalDate plannedStartDate;
    private LocalDate plannedReturnDate;
    private String purpose;
    private String status;
    private String rejectReason;
    /** 承認・却下した管理者名 */
    private String approverName;
    private LocalDateTime approvedAt;
    private LocalDateTime lentAt;
    private LocalDateTime returnedAt;
    /** 申請日時 */
    private LocalDateTime createdAt;

    // ---- 以下は Service で計算する項目 ----
    /** 利用日数（貸出中：貸出日〜本日、返却済：貸出日〜返却日） */
    private Integer usedDays;
    /** 延滞日数（貸出中かつ返却予定日を過ぎている場合のみ。それ以外は 0） */
    private int overdueDays;

    public Long getLoanId() { return loanId; }
    public void setLoanId(Long loanId) { this.loanId = loanId; }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public LocalDate getPlannedStartDate() { return plannedStartDate; }
    public void setPlannedStartDate(LocalDate plannedStartDate) { this.plannedStartDate = plannedStartDate; }

    public LocalDate getPlannedReturnDate() { return plannedReturnDate; }
    public void setPlannedReturnDate(LocalDate plannedReturnDate) { this.plannedReturnDate = plannedReturnDate; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    public String getApproverName() { return approverName; }
    public void setApproverName(String approverName) { this.approverName = approverName; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getLentAt() { return lentAt; }
    public void setLentAt(LocalDateTime lentAt) { this.lentAt = lentAt; }

    public LocalDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getUsedDays() { return usedDays; }
    public void setUsedDays(Integer usedDays) { this.usedDays = usedDays; }

    public int getOverdueDays() { return overdueDays; }
    public void setOverdueDays(int overdueDays) { this.overdueDays = overdueDays; }
}
