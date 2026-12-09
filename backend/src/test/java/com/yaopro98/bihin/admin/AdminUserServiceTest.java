package com.yaopro98.bihin.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.yaopro98.bihin.common.BusinessException;
import com.yaopro98.bihin.user.User;
import com.yaopro98.bihin.user.UserMapper;

/**
 * AdminUserService 単体テスト（ユーザーマスタ管理）
 * テスト仕様書 UT-U01〜UT-U06 に対応する。
 */
@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    private static final Long ADMIN_ID = 1L;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminUserService adminUserService;

    private static User user(Long userId) {
        User user = new User();
        user.setUserId(userId);
        user.setLoginId("u" + userId);
        user.setRole("USER");
        user.setIsActive(true);
        return user;
    }

    @Test
    @DisplayName("UT-U01 登録：ユーザーIDが重複している場合はエラー")
    void createDuplicate() {
        when(userMapper.findByLoginId("s2026001")).thenReturn(user(2L));
        UserCreateForm form = new UserCreateForm("s2026001", "山田 花子", "USER", "Password1");
        assertThatThrownBy(() -> adminUserService.create(form))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("すでに登録されています");
        verify(userMapper, never()).insert(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("UT-U02 登録：パスワードはハッシュ化して保存する")
    void createHashesPassword() {
        when(passwordEncoder.encode("Password1")).thenReturn("hashed");
        adminUserService.create(new UserCreateForm("s2026010", "高橋 三郎", "USER", "Password1"));
        verify(userMapper).insert("s2026010", "hashed", "高橋 三郎", "USER");
    }

    @Test
    @DisplayName("UT-U03 更新：自分自身のロールを一般ユーザーに変更できない")
    void cannotDemoteSelf() {
        when(userMapper.findById(ADMIN_ID)).thenReturn(user(ADMIN_ID));
        UserUpdateForm form = new UserUpdateForm("管理 太郎", "USER", true, "");
        assertThatThrownBy(() -> adminUserService.update(ADMIN_ID, ADMIN_ID, form))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("自分自身");
        verify(userMapper, never()).update(anyLong(), anyString(), anyString(), anyBoolean());
    }

    @Test
    @DisplayName("UT-U04 更新：自分自身を利用停止にできない")
    void cannotDisableSelf() {
        when(userMapper.findById(ADMIN_ID)).thenReturn(user(ADMIN_ID));
        UserUpdateForm form = new UserUpdateForm("管理 太郎", "ADMIN", false, "");
        assertThatThrownBy(() -> adminUserService.update(ADMIN_ID, ADMIN_ID, form))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("自分自身");
    }

    @Test
    @DisplayName("UT-U05 更新：パスワードが空ならパスワードは変更しない")
    void updateWithoutPassword() {
        when(userMapper.findById(2L)).thenReturn(user(2L));
        adminUserService.update(ADMIN_ID, 2L, new UserUpdateForm("山田 花子", "USER", false, ""));
        verify(userMapper).update(2L, "山田 花子", "USER", false);
        verify(userMapper, never()).updatePassword(anyLong(), any());
    }

    @Test
    @DisplayName("UT-U06 更新：パスワードを入力した場合はハッシュ化して再設定する")
    void updateWithPassword() {
        when(userMapper.findById(2L)).thenReturn(user(2L));
        when(passwordEncoder.encode("NewPass99")).thenReturn("hashed2");
        adminUserService.update(ADMIN_ID, 2L, new UserUpdateForm("山田 花子", "USER", true, "NewPass99"));
        verify(userMapper).updatePassword(2L, "hashed2");
    }

    @ParameterizedTest(name = "UT-U07 パスワード規則：「{0}」→ {1}")
    @CsvSource({
            "Password1, true",
            "abcdefg1, true",
            "abc12, false",
            "password, false",
            "12345678, false",
    })
    void passwordRule(String password, boolean valid) {
        assertThat(password.matches(AdminUserService.PASSWORD_PATTERN)).isEqualTo(valid);
    }
}
