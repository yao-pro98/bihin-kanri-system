import { useEffect, useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { Alert, Box, Button, CircularProgress, Typography } from '@mui/material';
import { adminItemsCsvUrl, searchAdminItems } from '../../api/adminItems';
import ItemSearchForm from '../../components/ItemSearchForm';
import ItemTable from '../../components/ItemTable';
import type { Item, ItemSearchParams } from '../../types/item';
import type { Page } from '../../types/page';

/** SC08 備品管理一覧画面（F08 備品マスタ管理、F11 CSV出力） */
export default function ItemManagePage() {
  const [params, setParams] = useState<ItemSearchParams>({ page: 1 });
  const [result, setResult] = useState<Page<Item> | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    searchAdminItems(params)
      .then((r) => {
        setResult(r);
        setError(null);
      })
      .catch((e: Error) => setError(e.message));
  }, [params]);

  return (
    <>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
        <Typography variant="h5" component="h2" sx={{ flexGrow: 1 }}>
          備品管理
        </Typography>
        <Box sx={{ display: 'flex', gap: 1 }}>
          <Button variant="outlined" href={adminItemsCsvUrl(params)}>
            CSV出力
          </Button>
          <Button variant="contained" component={RouterLink} to="/admin/items/new">
            新規登録
          </Button>
        </Box>
      </Box>

      <ItemSearchForm
        initial={params}
        statuses={['AVAILABLE', 'ON_LOAN', 'REPAIR', 'DISABLED']}
        onSearch={setParams}
      />

      {error && <Alert severity="error">{error}</Alert>}
      {!result && !error && <CircularProgress />}
      {result && (
        <ItemTable
          page={result}
          onPageChange={(page) => setParams({ ...params, page })}
          renderAction={(item) => (
            <Button size="small" component={RouterLink} to={`/admin/items/${item.itemId}/edit`}>
              編集
            </Button>
          )}
        />
      )}
    </>
  );
}
