package com.yaopro98.bihin.admin;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yaopro98.bihin.auth.LoginUser;
import com.yaopro98.bihin.common.CsvWriter;
import com.yaopro98.bihin.loan.LoanStatus;

import jakarta.validation.Valid;

/**
 * 管理者用 貸出 API（/api/admin/** は管理者のみ。SecurityConfig で設定）
 */
@RestController
@RequestMapping("/api/admin/loans")
public class AdminLoanController {

    private final AdminLoanService adminLoanService;

    public AdminLoanController(AdminLoanService adminLoanService) {
        this.adminLoanService = adminLoanService;
    }

    /** 貸出一覧 GET /api/admin/loans?status=REQUESTED&overdueOnly=false */
    @GetMapping
    public List<AdminLoanDto> list(@RequestParam(name = "status", required = false) String status,
                                   @RequestParam(name = "overdueOnly", defaultValue = "false") boolean overdueOnly) {
        return adminLoanService.getLoans(status, overdueOnly);
    }

    /** 貸出履歴 CSV 出力 GET /api/admin/loans/csv（F11。絞り込み条件は一覧と同じ） */
    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv(@RequestParam(name = "status", required = false) String status,
                                      @RequestParam(name = "overdueOnly", defaultValue = "false") boolean overdueOnly) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] {"貸出ID", "ユーザーID", "氏名", "備品番号", "備品名", "貸出予定日", "返却予定日",
                "利用目的", "状態", "却下理由", "承認者", "承認日時", "貸出日時", "返却日時", "申請日時", "利用日数", "延滞日数"});
        for (AdminLoanDto l : adminLoanService.getLoans(status, overdueOnly)) {
            rows.add(new String[] {
                    CsvWriter.str(l.getLoanId()), l.getLoginId(), l.getUserName(), l.getItemCode(), l.getItemName(),
                    CsvWriter.str(l.getPlannedStartDate()), CsvWriter.str(l.getPlannedReturnDate()),
                    l.getPurpose(), LoanStatus.label(l.getStatus()), l.getRejectReason(), l.getApproverName(),
                    dateTime(l.getApprovedAt()), dateTime(l.getLentAt()), dateTime(l.getReturnedAt()),
                    dateTime(l.getCreatedAt()), CsvWriter.str(l.getUsedDays()), CsvWriter.str(l.getOverdueDays())});
        }
        String fileName = "loans_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        return CsvWriter.download(fileName, rows);
    }

    /** ダッシュボード GET /api/admin/loans/dashboard（F12） */
    @GetMapping("/dashboard")
    public DashboardDto dashboard() {
        return adminLoanService.getDashboard();
    }

    /** 承認 POST /api/admin/loans/{loanId}/approve */
    @PostMapping("/{loanId}/approve")
    public void approve(@AuthenticationPrincipal LoginUser admin, @PathVariable("loanId") Long loanId) {
        adminLoanService.approve(admin.getUserId(), loanId);
    }

    /** 却下 POST /api/admin/loans/{loanId}/reject */
    @PostMapping("/{loanId}/reject")
    public void reject(@AuthenticationPrincipal LoginUser admin, @PathVariable("loanId") Long loanId,
                       @Valid @RequestBody RejectRequest req) {
        adminLoanService.reject(admin.getUserId(), loanId, req.reason());
    }

    /** 貸出登録 POST /api/admin/loans/{loanId}/lend */
    @PostMapping("/{loanId}/lend")
    public void lend(@AuthenticationPrincipal LoginUser admin, @PathVariable("loanId") Long loanId) {
        adminLoanService.lend(admin.getUserId(), loanId);
    }

    /** 返却登録 POST /api/admin/loans/{loanId}/return */
    @PostMapping("/{loanId}/return")
    public void returnItem(@AuthenticationPrincipal LoginUser admin, @PathVariable("loanId") Long loanId) {
        adminLoanService.returnItem(admin.getUserId(), loanId);
    }

    private static String dateTime(java.time.LocalDateTime value) {
        return value == null ? "" : value.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));
    }
}
