package com.yaopro98.bihin.loan;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.item.ItemDto;
import com.yaopro98.bihin.item.ItemService;

/**
 * 貸出に関する業務処理（一般ユーザー側：F04 貸出申請、F05 貸出履歴）
 * 業務ルール R01〜R06 は要件定義書 3.3 を参照。
 */
@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    /** R01 貸出期間の上限（日） */
    static final int MAX_LOAN_DAYS = 14;
    /** R02 貸出予定日を指定できる範囲（本日から何日後まで） */
    static final int MAX_DAYS_AHEAD = 30;
    /** R03 同時に申請中・承認済・貸出中にできる件数 */
    static final int MAX_ACTIVE_LOANS = 3;

    private final LoanMapper loanMapper;
    private final ItemService itemService;

    public LoanService(LoanMapper loanMapper, ItemService itemService) {
        this.loanMapper = loanMapper;
        this.itemService = itemService;
    }

    /** 貸出申請（F04） */
    @Transactional
    public void apply(Long userId, LoanApplyRequest req) {
        apply(userId, req, LocalDate.now());
    }

    /** 貸出申請（本日の日付を指定できる版。テスト用） */
    @Transactional
    public void apply(Long userId, LoanApplyRequest req, LocalDate today) {
        // R06 貸出可の備品のみ申請できる
        ItemDto item = itemService.getItem(req.itemId());
        if (!"AVAILABLE".equals(item.getStatus())) {
            throw new BusinessException("この備品は現在貸出できません");
        }

        // R02 貸出予定日は本日〜30日後
        if (req.plannedStartDate().isBefore(today)
                || req.plannedStartDate().isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            throw new BusinessException("貸出予定日は本日から" + MAX_DAYS_AHEAD + "日後までの日付を指定してください");
        }

        // R01 返却予定日は貸出予定日以降、かつ最大14日
        if (req.plannedReturnDate().isBefore(req.plannedStartDate())) {
            throw new BusinessException("返却予定日は貸出予定日以降の日付を指定してください");
        }
        if (req.plannedReturnDate().isAfter(req.plannedStartDate().plusDays(MAX_LOAN_DAYS))) {
            throw new BusinessException("貸出期間は最大" + MAX_LOAN_DAYS + "日間です");
        }

        // R04 延滞中の貸出がある場合は申請できない
        if (loanMapper.countOverdueByUserId(userId, today) > 0) {
            throw new BusinessException("延滞中の備品があるため申請できません。先に返却してください");
        }

        // R03 同時に申請中・承認済・貸出中にできるのは3件まで
        if (loanMapper.countActiveByUserId(userId) >= MAX_ACTIVE_LOANS) {
            throw new BusinessException("同時に申請・貸出できるのは" + MAX_ACTIVE_LOANS + "件までです");
        }

        // R05 期間が重なる承認済・貸出中がある場合は申請できない
        if (loanMapper.countOverlapping(req.itemId(), req.plannedStartDate(), req.plannedReturnDate()) > 0) {
            throw new BusinessException("指定した期間はすでに予約されています");
        }

        loanMapper.insert(req.itemId(), userId, req.plannedStartDate(), req.plannedReturnDate(), req.purpose());
        log.info("貸出申請 userId={} itemId={}", userId, req.itemId());
    }

    /** 本人の貸出履歴（F05） */
    public List<LoanDto> getMyLoans(Long userId) {
        return loanMapper.findByUserId(userId);
    }

    /** 申請の取消（F05）：本人の「申請中」のみ取り消せる */
    @Transactional
    public void cancel(Long userId, Long loanId) {
        if (loanMapper.cancel(loanId, userId) == 0) {
            throw new BusinessException("この申請は取り消せません");
        }
        log.info("申請取消 userId={} loanId={}", userId, loanId);
    }
}
