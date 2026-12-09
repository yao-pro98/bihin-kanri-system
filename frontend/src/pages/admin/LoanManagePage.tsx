import { useCallback, useEffect, useState } from 'react';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Paper,
  Tab,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Tabs,
  Typography,
} from '@mui/material';
import { adminLoansCsvUrl, fetchAdminLoans, lendLoan, returnLoan } from '../../api/adminLoans';
import type { AdminLoan } from '../../types/adminLoan';
import { LOAN_STATUS_COLOR, LOAN_STATUS_LABEL, type LoanStatus } from '../../types/loan';
import { formatDateTime } from '../../utils/date';

type TabKey = 'APPROVED' | 'ON_LOAN' | 'OVERDUE' | 'ALL';

const TABS: { key: TabKey; label: string }[] = [
  { key: 'APPROVED', label: '受取待ち' },
  { key: 'ON_LOAN', label: '貸出中' },
  { key: 'OVERDUE', label: '延滞' },
  { key: 'ALL', label: 'すべての履歴' },
];

function toParams(tab: TabKey): { status?: LoanStatus; overdueOnly?: boolean } {
  if (tab === 'OVERDUE') return { overdueOnly: true };
  if (tab === 'ALL') return {};
  return { status: tab };
}

/** SC07 貸出・返却管理画面（F07 貸出・返却登録、F10 延滞一覧） */
export default function LoanManagePage() {
  const [tab, setTab] = useState<TabKey>('APPROVED');
  const [loans, setLoans] = useState<AdminLoan[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    fetchAdminLoans(toParams(tab))
      .then(setLoans)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, [tab]);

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

  const handleLend = (loan: AdminLoan) => {
    if (!window.confirm(`「${loan.itemName}」を ${loan.userName} さんに貸し出しますか？`)) return;
    run(() => lendLoan(loan.loanId), '貸出を登録しました');
  };

  const handleReturn = (loan: AdminLoan) => {
    if (!window.confirm(`${loan.userName} さんの「${loan.itemName}」の返却を登録しますか？`)) return;
    run(() => returnLoan(loan.loanId), '返却を登録しました');
  };

  return (
    <>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
        <Typography variant="h5" component="h2" sx={{ flexGrow: 1 }}>
          貸出・返却管理
        </Typography>
        <Button variant="outlined" href={adminLoansCsvUrl(toParams(tab))}>
          CSV出力
        </Button>
      </Box>

      <Box sx={{ borderBottom: 1, borderColor: 'divider', mb: 2 }}>
        <Tabs value={tab} onChange={(_, v: TabKey) => setTab(v)}>
          {TABS.map((t) => (
            <Tab key={t.key} value={t.key} label={t.label} />
          ))}
        </Tabs>
      </Box>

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
      {!loading && loans.length === 0 && <Typography>該当するデータはありません。</Typography>}

      {!loading && loans.length > 0 && (
        <TableContainer component={Paper}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>借りた人</TableCell>
                <TableCell>備品</TableCell>
                <TableCell>貸出予定期間</TableCell>
                <TableCell>貸出日時</TableCell>
                <TableCell>返却日時</TableCell>
                <TableCell align="right">利用日数</TableCell>
                <TableCell>状態</TableCell>
                <TableCell align="right">操作</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {loans.map((loan) => (
                <TableRow key={loan.loanId} sx={loan.overdueDays > 0 ? { bgcolor: '#fdecea' } : undefined}>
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
                  <TableCell>{formatDateTime(loan.lentAt) || '－'}</TableCell>
                  <TableCell>{formatDateTime(loan.returnedAt) || '－'}</TableCell>
                  <TableCell align="right">{loan.usedDays != null ? `${loan.usedDays}日` : '－'}</TableCell>
                  <TableCell>
                    <StatusChips loan={loan} />
                  </TableCell>
                  <TableCell align="right">
                    {loan.status === 'APPROVED' && (
                      <Button size="small" variant="contained" onClick={() => handleLend(loan)}>
                        貸出登録
                      </Button>
                    )}
                    {loan.status === 'ON_LOAN' && (
                      <Button size="small" variant="contained" color="secondary" onClick={() => handleReturn(loan)}>
                        返却登録
                      </Button>
                    )}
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

/** 状態のチップ（延滞中は延滞日数も表示する） */
function StatusChips({ loan }: { loan: AdminLoan }) {
  return (
    <Box sx={{ display: 'flex', gap: 0.5, flexWrap: 'wrap' }}>
      <Chip label={LOAN_STATUS_LABEL[loan.status]} color={LOAN_STATUS_COLOR[loan.status]} size="small" />
      {loan.overdueDays > 0 && <Chip label={`延滞 ${loan.overdueDays}日`} color="error" size="small" />}
    </Box>
  );
}
