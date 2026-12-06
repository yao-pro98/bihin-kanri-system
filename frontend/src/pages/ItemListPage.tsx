import { useEffect, useState } from 'react';
import {
  Alert,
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
import { fetchItems } from '../api/items';
import { ITEM_STATUS_LABEL, type Item, type ItemStatus } from '../types/item';

/** ステータスごとのチップの色 */
const STATUS_COLOR: Record<ItemStatus, 'success' | 'warning' | 'error' | 'default'> = {
  AVAILABLE: 'success',
  ON_LOAN: 'warning',
  REPAIR: 'error',
  DISABLED: 'default',
};

/** SC02 備品一覧画面 */
export default function ItemListPage() {
  const [items, setItems] = useState<Item[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchItems()
      .then(setItems)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <>
      <Typography variant="h5" component="h2" gutterBottom>
        備品一覧
      </Typography>

      {loading && <CircularProgress />}
      {error && <Alert severity="error">{error}</Alert>}

      {!loading && !error && (
        <TableContainer component={Paper}>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>備品番号</TableCell>
                <TableCell>備品名</TableCell>
                <TableCell>分類</TableCell>
                <TableCell>機能室</TableCell>
                <TableCell>状態</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {items.map((item) => (
                <TableRow key={item.itemId} hover>
                  <TableCell>{item.itemCode}</TableCell>
                  <TableCell>{item.itemName}</TableCell>
                  <TableCell>{item.categoryName}</TableCell>
                  <TableCell>{item.roomName}</TableCell>
                  <TableCell>
                    <Chip
                      label={ITEM_STATUS_LABEL[item.status]}
                      color={STATUS_COLOR[item.status]}
                      size="small"
                    />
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
