import { useEffect, useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material';
import { fetchAdminUsers } from '../../api/adminUsers';
import type { AdminUser } from '../../types/adminUser';
import { ROLE_LABEL } from '../../types/user';

/** SC10 ユーザー管理一覧画面（F09） */
export default function UserManagePage() {
  const [users, setUsers] = useState<AdminUser[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchAdminUsers()
      .then(setUsers)
      .catch((e: Error) => setError(e.message));
  }, []);

  return (
    <>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
        <Typography variant="h5" component="h2" sx={{ flexGrow: 1 }}>
          ユーザー管理
        </Typography>
        <Button variant="contained" component={RouterLink} to="/admin/users/new">
          新規登録
        </Button>
      </Box>

      {error && <Alert severity="error">{error}</Alert>}
      {!users && !error && <CircularProgress />}
      {users && (
        <TableContainer component={Paper}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>ユーザーID</TableCell>
                <TableCell>氏名</TableCell>
                <TableCell>ロール</TableCell>
                <TableCell>状態</TableCell>
                <TableCell align="right">操作</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {users.map((u) => (
                <TableRow key={u.userId} sx={u.isActive ? undefined : { opacity: 0.5 }}>
                  <TableCell>{u.loginId}</TableCell>
                  <TableCell>{u.userName}</TableCell>
                  <TableCell>
                    <Chip
                      label={ROLE_LABEL[u.role]}
                      size="small"
                      color={u.role === 'ADMIN' ? 'primary' : 'default'}
                    />
                  </TableCell>
                  <TableCell>{u.isActive ? '有効' : '利用停止'}</TableCell>
                  <TableCell align="right">
                    <Button size="small" component={RouterLink} to={`/admin/users/${u.userId}/edit`}>
                      編集
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </>
  );
}
