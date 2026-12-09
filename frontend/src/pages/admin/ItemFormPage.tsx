import { useEffect, useState, type FormEvent } from 'react';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import { Alert, Box, Button, CircularProgress, MenuItem, Paper, Stack, TextField, Typography } from '@mui/material';
import { createItem, fetchAdminItem, updateItem } from '../../api/adminItems';
import { fetchCategories, fetchRooms } from '../../api/masters';
import type { Option } from '../../types/master';
import { ITEM_STATUS_LABEL, type ItemForm, type ItemStatus } from '../../types/item';

const EMPTY: ItemForm = { itemCode: '', itemName: '', categoryId: '', roomId: '', status: 'AVAILABLE', note: '' };

/** SC09 備品登録・編集画面（F08） */
export default function ItemFormPage() {
  const { itemId } = useParams();
  const isEdit = itemId !== undefined;
  const navigate = useNavigate();

  const [form, setForm] = useState<ItemForm>(EMPTY);
  const [originalStatus, setOriginalStatus] = useState<ItemStatus | null>(null);
  const [categories, setCategories] = useState<Option[]>([]);
  const [rooms, setRooms] = useState<Option[]>([]);
  const [loading, setLoading] = useState(isEdit);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    fetchCategories().then(setCategories).catch(() => setCategories([]));
    fetchRooms().then(setRooms).catch(() => setRooms([]));
    if (isEdit) {
      fetchAdminItem(Number(itemId))
        .then((item) => {
          setForm({
            itemCode: item.itemCode,
            itemName: item.itemName,
            categoryId: item.categoryId,
            roomId: item.roomId,
            status: item.status,
            note: item.note ?? '',
          });
          setOriginalStatus(item.status);
        })
        .catch((e: Error) => setError(e.message))
        .finally(() => setLoading(false));
    }
  }, [isEdit, itemId]);

  // 選べるステータス：新規は貸出可・修理中、貸出中の備品は変更不可
  const statusOptions: ItemStatus[] = !isEdit
    ? ['AVAILABLE', 'REPAIR']
    : originalStatus === 'ON_LOAN'
      ? ['ON_LOAN']
      : ['AVAILABLE', 'REPAIR', 'DISABLED'];

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!form.itemCode.trim() || !form.itemName.trim() || form.categoryId === '' || form.roomId === '') {
      setError('必須項目を入力してください');
      return;
    }
    if (!/^[A-Za-z0-9-]+$/.test(form.itemCode)) {
      setError('備品番号は半角英数字とハイフンで入力してください');
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      if (isEdit) {
        await updateItem(Number(itemId), form);
      } else {
        await createItem(form);
      }
      navigate('/admin/items');
    } catch (err) {
      setError(err instanceof Error ? err.message : '保存に失敗しました');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <CircularProgress />;

  return (
    <>
      <Button component={RouterLink} to="/admin/items" sx={{ mb: 2 }}>
        ← 備品管理へ戻る
      </Button>
      <Paper sx={{ p: 3, maxWidth: 640 }}>
        <Typography variant="h5" component="h2" gutterBottom>
          {isEdit ? '備品編集' : '備品登録'}
        </Typography>
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}
        <Box component="form" onSubmit={handleSubmit} noValidate>
          <Stack spacing={2}>
            <TextField
              label="備品番号"
              required
              value={form.itemCode}
              onChange={(e) => setForm({ ...form, itemCode: e.target.value })}
              helperText="半角英数字とハイフン（例：PJ-003）"
              slotProps={{ htmlInput: { maxLength: 20 } }}
            />
            <TextField
              label="備品名"
              required
              value={form.itemName}
              onChange={(e) => setForm({ ...form, itemName: e.target.value })}
              slotProps={{ htmlInput: { maxLength: 100 } }}
            />
            <TextField
              select
              label="分類"
              required
              value={form.categoryId}
              onChange={(e) => setForm({ ...form, categoryId: Number(e.target.value) })}
            >
              {categories.map((c) => (
                <MenuItem key={c.id} value={c.id}>
                  {c.name}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              select
              label="機能室"
              required
              value={form.roomId}
              onChange={(e) => setForm({ ...form, roomId: Number(e.target.value) })}
            >
              {rooms.map((r) => (
                <MenuItem key={r.id} value={r.id}>
                  {r.name}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              select
              label="状態"
              required
              value={form.status}
              onChange={(e) => setForm({ ...form, status: e.target.value as ItemStatus })}
              disabled={originalStatus === 'ON_LOAN'}
              helperText={originalStatus === 'ON_LOAN' ? '貸出中の備品は、返却登録後に状態を変更できます' : undefined}
            >
              {statusOptions.map((s) => (
                <MenuItem key={s} value={s}>
                  {ITEM_STATUS_LABEL[s]}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              label="備考"
              value={form.note}
              onChange={(e) => setForm({ ...form, note: e.target.value })}
              multiline
              rows={3}
              slotProps={{ htmlInput: { maxLength: 500 } }}
            />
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
