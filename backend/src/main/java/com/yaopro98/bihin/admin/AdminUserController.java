package com.yaopro98.bihin.admin;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yaopro98.bihin.auth.LoginUser;

import jakarta.validation.Valid;

/**
 * 管理者用 ユーザー API（F09 ユーザーマスタ管理）
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /** ユーザー一覧 GET /api/admin/users */
    @GetMapping
    public List<UserView> list() {
        return adminUserService.getUsers();
    }

    /** ユーザー詳細 GET /api/admin/users/{userId} */
    @GetMapping("/{userId}")
    public UserView detail(@PathVariable("userId") Long userId) {
        return adminUserService.getUser(userId);
    }

    /** ユーザー登録 POST /api/admin/users */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@Valid @RequestBody UserCreateForm form) {
        adminUserService.create(form);
    }

    /** ユーザー更新 PUT /api/admin/users/{userId} */
    @PutMapping("/{userId}")
    public void update(@AuthenticationPrincipal LoginUser admin, @PathVariable("userId") Long userId,
                       @Valid @RequestBody UserUpdateForm form) {
        adminUserService.update(admin.getUserId(), userId, form);
    }
}
