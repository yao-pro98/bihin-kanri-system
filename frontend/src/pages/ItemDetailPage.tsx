import { useEffect, useState, type FormEvent } from 'react';
import { useNavigate, useParams, Link as RouterLink } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Divider,
  Paper,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { fetchItem } from '../api/items';
import { applyLoan } from '../api/loans';
import { useAuth } from '../auth/AuthContext';
import { ITEM_STATUS_COLOR, ITEM_STATUS_LABEL, type Item } from '../types/item';
import { daysFromToday } from '../utils/date';

/** SC03 備品詳細・貸出申請画面 */
export default function ItemDetailPage() {
  const { itemId } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [item, setItem] = useState<Item | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // 申請フォーム
  const [startDate, setStartDate] = useState(daysFromToday(0));
  const [returnDate, setReturnDate] = useState(daysFromToday(7));
  const [purpose, setPurpose] = useState('');
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    fetchItem(Number(itemId))
      .then(setItem)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, [itemId]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!item) return;
    if (!startDate || !returnDate || !purpose.trim()) {
      setFormError('すべての項目を入力してください');
      return;
    }
    setSubmitting(true);
    setFormError(null);
    try {
      await applyLoan({ itemId: item.itemId, plannedStartDate: startDate, plannedReturnDate: returnDate, purpose });
      navigate('/my-loans', { state: { message: '貸出申請を受け付けました。管理者の承認をお待ちください。' } });
    } catch (err) {
      setFormError(err instanceof Error ? err.message : '申請に失敗しました');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <CircularProgress />;
  if (error || !item) return <Alert severity="error">{error ?? '備品が見つかりません'}</Alert>;

  // 申請フォームは「一般ユーザー」かつ「貸出可」の場合のみ表示する
  const canApply = user?.role === 'USER' && item.status === 'AVAILABLE';

  return (
    <>
      <Button component={RouterLink} to="/" sx={{ mb: 2 }}>
        ← 備品一覧へ戻る
      </Button>

      <Paper sx={{ p: 3, mb: 3 }}>
        <Stack direction="row" spacing={2} alignItems="center" sx={{ mb: 2 }}>
          <Typography variant="h5" component="h2">
            {item.itemName}
          </Typography>
          <Chip label={ITEM_STATUS_LABEL[item.status]} color={ITEM_STATUS_COLOR[item.status]} size="small" />
        </Stack>
        <Divider sx={{ mb: 2 }} />
        <Box component="dl" sx={{ display: 'grid', gridTemplateColumns: '120px 1fr', rowGap: 1, m: 0 }}>
          <Typography component="dt" color="text.secondary">備品番号</Typography>
          <Typography component="dd" sx={{ m: 0 }}>{item.itemCode}</Typography>
          <Typography component="dt" color="text.secondary">分類</Typography>
          <Typography component="dd" sx={{ m: 0 }}>{item.categoryName}</Typography>
          <Typography component="dt" color="text.secondary">機能室</Typography>
          <Typography component="dd" sx={{ m: 0 }}>{item.roomName}</Typography>
          <Typography component="dt" color="text.secondary">備考</Typography>
          <Typography component="dd" sx={{ m: 0 }}>{item.note || '－'}</Typography>
        </Box>
      </Paper>

      {canApply && (
        <Paper sx={{ p: 3 }}>
          <Typography variant="h6" component="h3" gutterBottom>
            貸出申請
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            貸出期間は最大14日間です。貸出予定日は本日から30日後まで指定できます。
          </Typography>
          {formError && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {formError}
            </Alert>
          )}
          <Box component="form" onSubmit={handleSubmit} noValidate>
            <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ mb: 2 }}>
              <TextField
                label="貸出予定日"
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                slotProps={{ inputLabel: { shrink: true }, htmlInput: { min: daysFromToday(0), max: daysFromToday(30) } }}
              />
              <TextField
                label="返却予定日"
                type="date"
                value={returnDate}
                onChange={(e) => setReturnDate(e.target.value)}
                slotProps={{ inputLabel: { shrink: true }, htmlInput: { min: startDate } }}
              />
            </Stack>
            <TextField
              label="利用目的"
              value={purpose}
              onChange={(e) => setPurpose(e.target.value)}
              fullWidth
              multiline
              rows={2}
              slotProps={{ htmlInput: { maxLength: 200 } }}
              helperText={`${purpose.length} / 200`}
            />
            <Button type="submit" variant="contained" sx={{ mt: 2 }} disabled={submitting}>
              {submitting ? '申請中…' : '申請する'}
            </Button>
          </Box>
        </Paper>
      )}
    </>
  );
}
