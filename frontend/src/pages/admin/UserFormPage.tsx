import { useEffect, useState, type FormEvent } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  CircularProgress,
  FormControlLabel,
  MenuItem,
  Paper,
  Stack,
  Switch,
  TextField,
  Typography,
} from '@mui/material';
import { createUser, fetchAdminUser, updateUser } from '../../api/adminUsers';
import { useAuth } from '../../auth/AuthContext';
import type { UserForm } from '../../types/adminUser';
import { ROLE_LABEL, type Role } from '../../types/user';

const EMPTY: UserForm = { loginId: '', userName: '', role: 'USER', isActive: true, password: '' };

/** パスワード規則：8文字以上、英字と数字を含む（要件定義書 非機能要件） */
const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*[0-9]).{8,100}$/;

/** SC11 ユーザー登録・編集画面（F09） */
export default function UserFormPage() {
  const { userId } = useParams();
  const isEdit = userId !== undefined;
  const { user: me } = useAuth();
  const isSelf = isEdit && me?.userId === Number(userId);
  const navigate = useNavigate();

  const [form, setForm] = useState<UserForm>(EMPTY);
  const [loading, setLoading] = useState(isEdit);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!isEdit) return;
    fetchAdminUser(Number(userId))
      .then((u) => setForm({ loginId: u.loginId, userName: u.userName, role: u.role, isActive: u.isActive, password: '' }))
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, [isEdit, userId]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!form.loginId.trim() || !form.userName.trim() || (!isEdit && !form.password)) {
      setError('必須項目を入力してください');
      return;
    }
    if (!isEdit && !/^[A-Za-z0-9]+$/.test(form.loginId)) {
      setError('ユーザーIDは半角英数字で入力してください');
      return;
    }
    if (form.password && !PASSWORD_RULE.test(form.password)) {
      setError('パスワードは8文字以上で、英字と数字を両方含めてください');
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      if (isEdit) {
        await updateUser(Number(userId), form);
      } else {
        await createUser(form);
      }
      navigate('/admin/users');
    } catch (err) {
      setError(err instanceof Error ? err.message : '保存に失敗しました');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <CircularProgress />;

  return (
    <>
      <Button component={RouterLink} to="/admin/users" sx={{ mb: 2 }}>
        ← ユーザー管理へ戻る
      </Button>
      <Paper sx={{ p: 3, maxWidth: 640 }}>
        <Typography variant="h5" component="h2" gutterBottom>
          {isEdit ? 'ユーザー編集' : 'ユーザー登録'}
        </Typography>
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}
        {isSelf && (
          <Alert severity="info" sx={{ mb: 2 }}>
            自分自身のロール変更・利用停止はできません。
          </Alert>
        )}
        <Box component="form" onSubmit={handleSubmit} noValidate>
          <Stack spacing={2}>
            <TextField
              label="ユーザーID（学籍番号 / 職員番号）"
              required
              value={form.loginId}
              onChange={(e) => setForm({ ...form, loginId: e.target.value })}
              disabled={isEdit}
              helperText={isEdit ? 'ユーザーIDは変更できません' : '半角英数字'}
              slotProps={{ htmlInput: { maxLength: 20 } }}
            />
            <TextField
              label="氏名"
              required
              value={form.userName}
              onChange={(e) => setForm({ ...form, userName: e.target.value })}
              slotProps={{ htmlInput: { maxLength: 50 } }}
            />
            <TextField
              select
              label="ロール"
              required
              value={form.role}
              onChange={(e) => setForm({ ...form, role: e.target.value as Role })}
              disabled={isSelf}
            >
              {(Object.keys(ROLE_LABEL) as Role[]).map((r) => (
                <MenuItem key={r} value={r}>
                  {ROLE_LABEL[r]}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              label={isEdit ? 'パスワード再設定（変更する場合のみ）' : 'パスワード'}
              type="password"
              required={!isEdit}
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
              helperText="8文字以上、英字と数字を含む"
              autoComplete="new-password"
            />
            {isEdit && (
              <FormControlLabel
                control={
                  <Switch
                    checked={form.isActive}
                    onChange={(e) => setForm({ ...form, isActive: e.target.checked })}
                    disabled={isSelf}
                  />
                }
                label={form.isActive ? '有効' : '利用停止'}
              />
            )}
            <Box>
              <Button type="submit" variant="contained" disabled={submitting}>
                {submitting ? '保存中…' : isEdit ? '更新する' : '登録する'}
              </Button>
            </Box>
          </Stack>
        </Box>
      </Paper>
    </>
  );
}
