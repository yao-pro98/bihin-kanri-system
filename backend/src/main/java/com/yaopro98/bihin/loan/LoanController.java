package com.yaopro98.bihin.loan;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yaopro98.bihin.auth.LoginUser;

import jakarta.validation.Valid;

/**
 * 貸出 API（一般ユーザー用）
 * /api/loans/** は一般ユーザー（USER）のみ利用できる（SecurityConfig で設定）。
 */
@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    /** 貸出申請 POST /api/loans */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void apply(@AuthenticationPrincipal LoginUser user, @Valid @RequestBody LoanApplyRequest req) {
        loanService.apply(user.getUserId(), req);
    }

    /** 本人の貸出履歴 GET /api/loans/mine */
    @GetMapping("/mine")
    public List<LoanDto> mine(@AuthenticationPrincipal LoginUser user) {
        return loanService.getMyLoans(user.getUserId());
    }

    /** 申請取消 POST /api/loans/{loanId}/cancel */
    @PostMapping("/{loanId}/cancel")
    public void cancel(@AuthenticationPrincipal LoginUser user, @PathVariable("loanId") Long loanId) {
        loanService.cancel(user.getUserId(), loanId);
    }
}
