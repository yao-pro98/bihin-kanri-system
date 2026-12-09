import { useEffect, useState, type FormEvent } from 'react';
import { Box, Button, MenuItem, Paper, Stack, TextField } from '@mui/material';
import { fetchCategories, fetchRooms } from '../api/masters';
import type { Option } from '../types/master';
import { ITEM_STATUS_LABEL, type ItemSearchParams, type ItemStatus } from '../types/item';

interface Props {
  initial: ItemSearchParams;
  /** 選択できるステータス（管理者は利用停止も選べる） */
  statuses: ItemStatus[];
  onSearch: (params: ItemSearchParams) => void;
}

const EMPTY: ItemSearchParams = { keyword: '', categoryId: '', roomId: '', status: '' };

/** 備品の検索条件フォーム（F02。備品一覧・備品管理で共通） */
export default function ItemSearchForm({ initial, statuses, onSearch }: Props) {
  const [form, setForm] = useState<ItemSearchParams>({ ...EMPTY, ...initial });
  const [categories, setCategories] = useState<Option[]>([]);
  const [rooms, setRooms] = useState<Option[]>([]);

  useEffect(() => {
    fetchCategories().then(setCategories).catch(() => setCategories([]));
    fetchRooms().then(setRooms).catch(() => setRooms([]));
  }, []);

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    onSearch({ ...form, page: 1 });
  };

  const handleClear = () => {
    setForm(EMPTY);
    onSearch({ ...EMPTY, page: 1 });
  };

  return (
    <Paper component="form" onSubmit={handleSubmit} sx={{ p: 2, mb: 2 }}>
      <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} alignItems={{ md: 'center' }}>
        <TextField
          label="備品名・備品番号"
          size="small"
          value={form.keyword ?? ''}
          onChange={(e) => setForm({ ...form, keyword: e.target.value })}
          sx={{ minWidth: 200 }}
        />
        <TextField
          select
          label="分類"
          size="small"
          value={form.categoryId ?? ''}
          onChange={(e) => setForm({ ...form, categoryId: e.target.value === '' ? '' : Number(e.target.value) })}
          sx={{ minWidth: 150 }}
        >
          <MenuItem value="">すべて</MenuItem>
          {categories.map((c) => (
            <MenuItem key={c.id} value={c.id}>
              {c.name}
            </MenuItem>
          ))}
        </TextField>
        <TextField
          select
          label="機能室"
          size="small"
          value={form.roomId ?? ''}
          onChange={(e) => setForm({ ...form, roomId: e.target.value === '' ? '' : Number(e.target.value) })}
          sx={{ minWidth: 150 }}
        >
          <MenuItem value="">すべて</MenuItem>
          {rooms.map((r) => (
            <MenuItem key={r.id} value={r.id}>
              {r.name}
            </MenuItem>
          ))}
        </TextField>
        <TextField
          select
          label="状態"
          size="small"
          value={form.status ?? ''}
          onChange={(e) => setForm({ ...form, status: e.target.value as ItemStatus | '' })}
          sx={{ minWidth: 130 }}
        >
          <MenuItem value="">すべて</MenuItem>
          {statuses.map((s) => (
            <MenuItem key={s} value={s}>
              {ITEM_STATUS_LABEL[s]}
            </MenuItem>
          ))}
        </TextField>
        <Box sx={{ display: 'flex', gap: 1 }}>
          <Button type="submit" variant="contained">
            検索
          </Button>
          <Button onClick={handleClear}>クリア</Button>
        </Box>
      </Stack>
    </Paper>
  );
}
