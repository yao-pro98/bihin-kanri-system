package com.yaopro98.bihin.admin;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.common.NotFoundException;
import com.yaopro98.bihin.item.ItemMapper;
import com.yaopro98.bihin.loan.LoanMapper;
import com.yaopro98.bihin.loan.LoanStatus;

/**
 * 管理者の貸出業務（F06 申請承認、F07 貸出・返却登録、F10 延滞一覧）
 */
@Service
public class AdminLoanService {

    private static final Logger log = LoggerFactory.getLogger(AdminLoanService.class);

    /** 更新対象のステータスが変わっていた場合のメッセージ（他の管理者が先に操作した等） */
    private static final String STATUS_CHANGED = "状態が変更されています。画面を再表示してください";

    private final AdminLoanMapper adminLoanMapper;
    private final LoanMapper loanMapper;
    private final ItemMapper itemMapper;

    public AdminLoanService(AdminLoanMapper adminLoanMapper, LoanMapper loanMapper, ItemMapper itemMapper) {
        this.adminLoanMapper = adminLoanMapper;
        this.loanMapper = loanMapper;
        this.itemMapper = itemMapper;
    }

    /** 貸出一覧（ステータス・延滞で絞り込み） */
    public List<AdminLoanDto> getLoans(String status, boolean overdueOnly) {
        LocalDate today = LocalDate.now();
        List<AdminLoanDto> loans = adminLoanMapper.findAll(status, overdueOnly, today);
        loans.forEach(loan -> fillDays(loan, today));
        return loans;
    }

    /** ダッシュボードの件数（F12） */
    public DashboardDto getDashboard() {
        return adminLoanMapper.countDashboard(LocalDate.now());
    }

    /** 承認（F06）：R05 期間が重なる承認済・貸出中がある場合は承認できない */
    @Transactional
    public void approve(Long adminId, Long loanId) {
        AdminLoanDto loan = getLoan(loanId);
        if (loanMapper.countOverlapping(loan.getItemId(), loan.getPlannedStartDate(), loan.getPlannedReturnDate()) > 0) {
            throw new BusinessException("同じ備品で期間が重なる貸出があるため承認できません");
        }
        if (adminLoanMapper.approve(loanId, adminId) == 0) {
            throw new BusinessException(STATUS_CHANGED);
        }
        log.info("申請承認 adminId={} loanId={}", adminId, loanId);
    }

    /** 却下（F06） */
    @Transactional
    public void reject(Long adminId, Long loanId, String reason) {
        getLoan(loanId);
        if (adminLoanMapper.reject(loanId, adminId, reason) == 0) {
            throw new BusinessException(STATUS_CHANGED);
        }
        log.info("申請却下 adminId={} loanId={}", adminId, loanId);
    }

    /** 貸出登録（F07）：貸出を「貸出中」にし、備品を「貸出中」にする */
    @Transactional
    public void lend(Long adminId, Long loanId) {
        AdminLoanDto loan = getLoan(loanId);
        if (adminLoanMapper.lend(loanId) == 0) {
            throw new BusinessException(STATUS_CHANGED);
        }
        if (itemMapper.updateStatus(loan.getItemId(), "AVAILABLE", "ON_LOAN") == 0) {
            // 備品が貸出可でない（修理中など）→ 貸出の更新もロールバックされる
            throw new BusinessException("この備品は現在貸出できない状態です");
        }
        log.info("貸出登録 adminId={} loanId={}", adminId, loanId);
    }

    /** 返却登録（F07）：貸出を「返却済」にし、備品を「貸出可」に戻す */
    @Transactional
    public void returnItem(Long adminId, Long loanId) {
        AdminLoanDto loan = getLoan(loanId);
        if (adminLoanMapper.returnItem(loanId) == 0) {
            throw new BusinessException(STATUS_CHANGED);
        }
        itemMapper.updateStatus(loan.getItemId(), "ON_LOAN", "AVAILABLE");
        log.info("返却登録 adminId={} loanId={}", adminId, loanId);
    }

    private AdminLoanDto getLoan(Long loanId) {
        AdminLoanDto loan = adminLoanMapper.findById(loanId);
        if (loan == null) {
            throw new NotFoundException("貸出データが見つかりません");
        }
        return loan;
    }

    /** 利用日数・延滞日数を計算する */
    static void fillDays(AdminLoanDto loan, LocalDate today) {
        if (loan.getLentAt() != null) {
            LocalDate end = loan.getReturnedAt() != null ? loan.getReturnedAt().toLocalDate() : today;
            loan.setUsedDays((int) ChronoUnit.DAYS.between(loan.getLentAt().toLocalDate(), end) + 1);
        }
        if (LoanStatus.ON_LOAN.equals(loan.getStatus()) && loan.getPlannedReturnDate().isBefore(today)) {
            loan.setOverdueDays((int) ChronoUnit.DAYS.between(loan.getPlannedReturnDate(), today));
        }
    }
}
