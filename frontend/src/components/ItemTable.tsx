import type { ReactNode } from 'react';
import {
  Box,
  Chip,
  Pagination,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material';
import { ITEM_STATUS_COLOR, ITEM_STATUS_LABEL, type Item } from '../types/item';
import type { Page } from '../types/page';

interface Props {
  page: Page<Item>;
  onPageChange: (page: number) => void;
  onRowClick?: (item: Item) => void;
  /** 行末に表示する操作（管理者の編集ボタンなど） */
  renderAction?: (item: Item) => ReactNode;
}

/** 備品の一覧表（件数表示・ページング付き） */
export default function ItemTable({ page, onPageChange, onRowClick, renderAction }: Props) {
  const pageCount = Math.max(1, Math.ceil(page.total / page.size));
  const from = page.total === 0 ? 0 : (page.page - 1) * page.size + 1;
  const to = Math.min(page.page * page.size, page.total);

  return (
    <>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
        全 {page.total} 件中 {from}〜{to} 件を表示
      </Typography>
      <TableContainer component={Paper}>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>備品番号</TableCell>
              <TableCell>備品名</TableCell>
              <TableCell>分類</TableCell>
              <TableCell>機能室</TableCell>
              <TableCell>状態</TableCell>
              {renderAction && <TableCell align="right">操作</TableCell>}
            </TableRow>
          </TableHead>
          <TableBody>
            {page.content.length === 0 && (
              <TableRow>
                <TableCell colSpan={renderAction ? 6 : 5} align="center">
                  条件に一致する備品はありません
                </TableCell>
              </TableRow>
            )}
            {page.content.map((item) => (
              <TableRow
                key={item.itemId}
                hover
                sx={onRowClick ? { cursor: 'pointer' } : undefined}
                onClick={onRowClick ? () => onRowClick(item) : undefined}
              >
                <TableCell>{item.itemCode}</TableCell>
                <TableCell>{item.itemName}</TableCell>
                <TableCell>{item.categoryName}</TableCell>
                <TableCell>{item.roomName}</TableCell>
                <TableCell>
                  <Chip label={ITEM_STATUS_LABEL[item.status]} color={ITEM_STATUS_COLOR[item.status]} size="small" />
                </TableCell>
                {renderAction && <TableCell align="right">{renderAction(item)}</TableCell>}
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
      {pageCount > 1 && (
        <Box sx={{ display: 'flex', justifyContent: 'center', mt: 2 }}>
          <Pagination count={pageCount} page={page.page} onChange={(_, p) => onPageChange(p)} color="primary" />
        </Box>
      )}
    </>
  );
}
