import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { AppBar, Box, Button, Chip, Container, Toolbar, Typography } from '@mui/material';
import { useAuth } from '../auth/AuthContext';
import { ROLE_LABEL, type Role } from '../types/user';

/** ヘッダーのメニュー（ロールごとに表示する項目を切り替える） */
const MENUS: { label: string; to: string; roles: Role[] }[] = [
  { label: 'ダッシュボード', to: '/admin', roles: ['ADMIN'] },
  { label: '備品一覧', to: '/', roles: ['USER'] },
  { label: 'マイ貸出履歴', to: '/my-loans', roles: ['USER'] },
  { label: '申請承認', to: '/admin/approvals', roles: ['ADMIN'] },
  { label: '貸出・返却管理', to: '/admin/loans', roles: ['ADMIN'] },
  { label: '備品管理', to: '/admin/items', roles: ['ADMIN'] },
  { label: 'ユーザー管理', to: '/admin/users', roles: ['ADMIN'] },
];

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
          <Typography variant="h6" component="h1" sx={{ mr: 4 }}>
            学内備品貸出管理システム
          </Typography>
          <Box component="nav" sx={{ flexGrow: 1, display: 'flex', gap: 1 }}>
            {user &&
              MENUS.filter((m) => m.roles.includes(user.role)).map((m) => (
                <Button
                  key={m.to}
                  component={NavLink}
                  to={m.to}
                  end
                  color="inherit"
                  sx={{ '&.active': { bgcolor: 'rgba(255,255,255,0.2)' } }}
                >
                  {m.label}
                </Button>
              ))}
          </Box>
          {user && (
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
              <Chip label={ROLE_LABEL[user.role]} size="small" sx={{ bgcolor: 'white' }} />
              <Typography variant="body2">{user.userName} さん</Typography>
              <Button color="inherit" variant="outlined" size="small" onClick={handleLogout}>
                ログアウト
              </Button>
            </Box>
          )}
        </Toolbar>
      </AppBar>
      <Container sx={{ mt: 4, mb: 4 }}>
        <Outlet />
      </Container>
    </>
  );
}
