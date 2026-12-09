package com.yaopro98.bihin.admin;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.common.NotFoundException;
import com.yaopro98.bihin.user.User;
import com.yaopro98.bihin.user.UserMapper;

/**
 * ユーザーマスタ管理（F09）
 */
@Service
public class AdminUserService {

    /** パスワード規則：8文字以上、英字と数字を含む */
    public static final String PASSWORD_PATTERN = "(?=.*[A-Za-z])(?=.*[0-9]).{8,100}";

    private static final Logger log = LoggerFactory.getLogger(AdminUserService.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserView> getUsers() {
        return userMapper.findAll().stream().map(UserView::from).toList();
    }

    public UserView getUser(Long userId) {
        return UserView.from(findUser(userId));
    }

    @Transactional
    public void create(UserCreateForm form) {
        if (userMapper.findByLoginId(form.loginId()) != null) {
            throw new BusinessException("ユーザーID「" + form.loginId() + "」はすでに登録されています");
        }
        userMapper.insert(form.loginId(), passwordEncoder.encode(form.password()), form.userName(), form.role());
        log.info("ユーザー登録 loginId={}", form.loginId());
    }

    /** 更新：自分自身のロール変更・利用停止はできない（管理者がいなくなるのを防ぐ） */
    @Transactional
    public void update(Long adminId, Long userId, UserUpdateForm form) {
        findUser(userId);
        if (adminId.equals(userId) && (!"ADMIN".equals(form.role()) || !form.isActive())) {
            throw new BusinessException("自分自身のロール変更・利用停止はできません");
        }
        userMapper.update(userId, form.userName(), form.role(), form.isActive());
        if (form.password() != null && !form.password().isEmpty()) {
            userMapper.updatePassword(userId, passwordEncoder.encode(form.password()));
            log.info("パスワード再設定 userId={}", userId);
        }
        log.info("ユーザー更新 userId={}", userId);
    }

    private User findUser(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new NotFoundException("ユーザーが見つかりません");
        }
        return user;
    }
}
