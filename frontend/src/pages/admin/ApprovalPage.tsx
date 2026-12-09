import { useCallback, useEffect, useState } from 'react';
import {
  Alert,
  Button,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material';
import { approveLoan, fetchAdminLoans, rejectLoan } from '../../api/adminLoans';
import type { AdminLoan } from '../../types/adminLoan';
import { formatDateTime } from '../../utils/date';

/** SC06 申請承認一覧画面（F06） */
export default function ApprovalPage() {
  const [loans, setLoans] = useState<AdminLoan[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  // 却下ダイアログ
  const [rejectTarget, setRejectTarget] = useState<AdminLoan | null>(null);
  const [reason, setReason] = useState('');

  const load = useCallback(() => {
    setLoading(true);
    fetchAdminLoans({ status: 'REQUESTED' })
      .then(setLoans)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  useEffect(load, [load]);

  const run = async (action: () => Promise<void>, successMessage: string) => {
    try {
      await action();
      setMessage(successMessage);
      setError(null);
    } catch (e) {
      setError(e instanceof Error ? e.message : '処理に失敗しました');
      setMessage(null);
    }
    load();
  };

  const handleApprove = (loan: AdminLoan) => {
    if (!window.confirm(`${loan.userName} さんの「${loan.itemName}」の申請を承認しますか？`)) return;
    run(() => approveLoan(loan.loanId), '承認しました。備品を渡すときは「貸出・返却管理」の「受取待ち」から貸出登録してください。');
  };

  const handleReject = async () => {
    if (!rejectTarget || !reason.trim()) return;
    const target = rejectTarget;
    setRejectTarget(null);
    await run(() => rejectLoan(target.loanId, reason), '却下しました');
    setReason('');
  };

  return (
    <>
      <Typography variant="h5" component="h2" gutterBottom>
        申請承認
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
        承認待ちの申請を、申請の古い順に表示しています。
      </Typography>

      {message && (
        <Alert severity="success" sx={{ mb: 2 }} onClose={() => setMessage(null)}>
          {message}
        </Alert>
      )}
      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}
      {loading && <CircularProgress />}
      {!loading && loans.length === 0 && <Typography>承認待ちの申請はありません。</Typography>}

      {!loading && loans.length > 0 && (
        <TableContainer component={Paper}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>申請日時</TableCell>
                <TableCell>申請者</TableCell>
                <TableCell>備品</TableCell>
                <TableCell>貸出予定期間</TableCell>
                <TableCell>利用目的</TableCell>
                <TableCell align="right">操作</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {loans.map((loan) => (
                <TableRow key={loan.loanId}>
                  <TableCell>{formatDateTime(loan.createdAt)}</TableCell>
                  <TableCell>
                    {loan.userName}
                    <Typography variant="caption" display="block" color="text.secondary">
                      {loan.loginId}
                    </Typography>
                  </TableCell>
                  <TableCell>
                    {loan.itemCode} {loan.itemName}
                  </TableCell>
                  <TableCell>
                    {loan.plannedStartDate} 〜 {loan.plannedReturnDate}
                  </TableCell>
                  <TableCell>{loan.purpose}</TableCell>
                  <TableCell align="right">
                    <Stack direction="row" spacing={1} justifyContent="flex-end">
                      <Button size="small" variant="contained" onClick={() => handleApprove(loan)}>
                        承認
                      </Button>
                      <Button size="small" variant="outlined" color="error" onClick={() => setRejectTarget(loan)}>
                        却下
                      </Button>
                    </Stack>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      <Dialog open={rejectTarget !== null} onClose={() => setRejectTarget(null)} fullWidth maxWidth="sm">
        <DialogTitle>申請の却下</DialogTitle>
        <DialogContent>
          <Typography variant="body2" sx={{ mb: 2 }}>
            {rejectTarget?.userName} さんの「{rejectTarget?.itemName}」の申請を却下します。
          </Typography>
          <TextField
            label="却下理由（必須）"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            fullWidth
            multiline
            rows={3}
            autoFocus
            slotProps={{ htmlInput: { maxLength: 200 } }}
            helperText={`${reason.length} / 200`}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setRejectTarget(null)}>キャンセル</Button>
          <Button color="error" variant="contained" onClick={handleReject} disabled={!reason.trim()}>
            却下する
          </Button>
        </DialogActions>
      </Dialog>
    </>
  );
}
