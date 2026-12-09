import { useState, type FormEvent } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { Alert, Box, Button, Paper, TextField, Typography } from '@mui/material';
import { useAuth } from '../auth/AuthContext';

/** SC01 ログイン画面 */
export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: string } | null)?.from;

  /** ログイン後の移動先：元の画面があればそこへ、なければ管理者はダッシュボード、一般ユーザーは備品一覧 */
  const destination = (role: string) => from ?? (role === 'ADMIN' ? '/admin' : '/');

  const [loginId, setLoginId] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  // ログイン済みならトップへ
  if (user) {
    return <Navigate to={destination(user.role)} replace />;
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!loginId || !password) {
      setError('ユーザーIDとパスワードを入力してください');
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      const loggedIn = await login(loginId, password);
      navigate(destination(loggedIn.role), { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'ログインに失敗しました');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Box sx={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', bgcolor: 'grey.100' }}>
      <Paper sx={{ p: 4, width: 400 }} elevation={3}>
        <Typography variant="h5" component="h1" align="center" gutterBottom>
          学内備品貸出管理システム
        </Typography>
        <Typography variant="body2" align="center" color="text.secondary" sx={{ mb: 3 }}>
          ログイン
        </Typography>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        <Box component="form" onSubmit={handleSubmit} noValidate>
          <TextField
            label="ユーザーID（学籍番号 / 職員番号）"
            value={loginId}
            onChange={(e) => setLoginId(e.target.value)}
            fullWidth
            margin="normal"
            autoFocus
            autoComplete="username"
          />
          <TextField
            label="パスワード"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            fullWidth
            margin="normal"
            autoComplete="current-password"
          />
          <Button type="submit" variant="contained" fullWidth size="large" sx={{ mt: 3 }} disabled={submitting}>
            {submitting ? 'ログイン中…' : 'ログイン'}
          </Button>
        </Box>
      </Paper>
    </Box>
  );
}
