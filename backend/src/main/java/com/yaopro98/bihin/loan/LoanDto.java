package com.yaopro98.bihin.loan;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 貸出履歴の1行分のデータ
 */
public class LoanDto {

    private Long loanId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private LocalDate plannedStartDate;
    private LocalDate plannedReturnDate;
    private String purpose;
    private String status;
    private String rejectReason;
    private LocalDateTime lentAt;
    private LocalDateTime returnedAt;
    /** 申請日時 */
    private LocalDateTime createdAt;

    public Long getLoanId() { return loanId; }
    public void setLoanId(Long loanId) { this.loanId = loanId; }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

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

    public LocalDateTime getLentAt() { return lentAt; }
    public void setLentAt(LocalDateTime lentAt) { this.lentAt = lentAt; }

    public LocalDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
