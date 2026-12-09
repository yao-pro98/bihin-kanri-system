package com.yaopro98.bihin.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import com.yaopro98.bihin.common.ErrorResponse;

/**
 * 認証 API（F01 ログイン・ログアウト）
 * ログアウト（POST /api/auth/logout）は SecurityConfig で設定している。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    /** 要件定義書 F01：どちらが誤りかは表示しない */
    private static final String LOGIN_FAILED_MESSAGE = "ユーザーIDまたはパスワードが正しくありません";

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    /** ログイン POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(req.loginId(), req.password()));

            // セッション固定攻撃対策：ログイン時にセッションIDを変更する
            if (request.getSession(false) != null) {
                request.changeSessionId();
            }

            // 認証情報をセッションに保存する
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            LoginUser user = (LoginUser) auth.getPrincipal();
            log.info("ログイン成功 loginId={}", user.getUsername());
            return ResponseEntity.ok(UserResponse.from(user));
        } catch (AuthenticationException e) {
            log.info("ログイン失敗 loginId={}", req.loginId());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(LOGIN_FAILED_MESSAGE));
        }
    }

    /** ログイン中ユーザーの取得 GET /api/auth/me（未ログインなら 401） */
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal LoginUser user) {
        return UserResponse.from(user);
    }
}
