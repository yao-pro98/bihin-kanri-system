import { useCallback, useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import {
  Alert,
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
import { cancelLoan, fetchMyLoans } from '../api/loans';
import { LOAN_STATUS_COLOR, LOAN_STATUS_LABEL, type Loan } from '../types/loan';
import { formatDateTime, toDateString } from '../utils/date';

/** SC04 マイ貸出履歴画面 */
export default function MyLoansPage() {
  const location = useLocation();
  const initialMessage = (location.state as { message?: string } | null)?.message ?? null;

  const [loans, setLoans] = useState<Loan[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(initialMessage);

  const load = useCallback(() => {
    setLoading(true);
    fetchMyLoans()
      .then(setLoans)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  useEffect(load, [load]);

  const handleCancel = async (loan: Loan) => {
    if (!window.confirm(`「${loan.itemName}」の申請を取り消しますか？`)) return;
    try {
      await cancelLoan(loan.loanId);
      setMessage('申請を取り消しました');
      setError(null);
      load();
    } catch (e) {
      setError(e instanceof Error ? e.message : '取消に失敗しました');
    }
  };

  const today = toDateString(new Date());

  return (
    <>
      <Typography variant="h5" component="h2" gutterBottom>
        マイ貸出履歴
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

      {!loading && loans.length === 0 && <Typography>貸出履歴はありません。</Typography>}

      {!loading && loans.length > 0 && (
        <TableContainer component={Paper}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>申請日時</TableCell>
                <TableCell>備品</TableCell>
                <TableCell>貸出予定日</TableCell>
                <TableCell>返却予定日</TableCell>
                <TableCell>利用目的</TableCell>
                <TableCell>状態</TableCell>
                <TableCell />
              </TableRow>
            </TableHead>
            <TableBody>
              {loans.map((loan) => {
                const overdue = loan.status === 'ON_LOAN' && loan.plannedReturnDate < today;
                return (
                  <TableRow key={loan.loanId}>
                    <TableCell>{formatDateTime(loan.createdAt)}</TableCell>
                    <TableCell>
                      {loan.itemCode} {loan.itemName}
                    </TableCell>
                    <TableCell>{loan.plannedStartDate}</TableCell>
                    <TableCell sx={overdue ? { color: 'error.main', fontWeight: 'bold' } : undefined}>
                      {loan.plannedReturnDate}
                      {overdue && '（延滞）'}
                    </TableCell>
                    <TableCell>
                      {loan.purpose}
                      {loan.rejectReason && (
                        <Typography variant="body2" color="error">
                          却下理由：{loan.rejectReason}
                        </Typography>
                      )}
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={LOAN_STATUS_LABEL[loan.status]}
                        color={LOAN_STATUS_COLOR[loan.status]}
                        size="small"
                      />
                    </TableCell>
                    <TableCell>
                      {loan.status === 'REQUESTED' && (
                        <Button size="small" color="error" onClick={() => handleCancel(loan)}>
                          取消
                        </Button>
                      )}
                    </TableCell>
                  </TableRow>
                );
              })}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </>
  );
}
