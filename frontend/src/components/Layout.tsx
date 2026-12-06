import { Outlet, useNavigate } from 'react-router-dom';
import { AppBar, Box, Button, Chip, Container, Toolbar, Typography } from '@mui/material';
import { useAuth } from '../auth/AuthContext';
import { ROLE_LABEL } from '../types/user';

/** ログイン後の共通レイアウト（ヘッダー + 各画面） */
export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <>
      <AppBar position="static">
        <Toolbar>
          <Typography variant="h6" component="h1" sx={{ flexGrow: 1 }}>
            学内備品貸出管理システム
          </Typography>
          {user && (
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
              <Chip label={ROLE_LABEL[user.role]} size="small" color="default" sx={{ bgcolor: 'white' }} />
              <Typography variant="body2">{user.userName} さん</Typography>
              <Button color="inherit" variant="outlined" size="small" onClick={handleLogout}>
                ログアウト
              </Button>
            </Box>
          )}
        </Toolbar>
      </AppBar>
      <Container sx={{ mt: 4 }}>
        <Outlet />
      </Container>
    </>
  );
}
