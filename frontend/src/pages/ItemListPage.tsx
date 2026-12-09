import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Alert, CircularProgress, Typography } from '@mui/material';
import { searchItems } from '../api/items';
import ItemSearchForm from '../components/ItemSearchForm';
import ItemTable from '../components/ItemTable';
import type { Item, ItemSearchParams } from '../types/item';
import type { Page } from '../types/page';

/** SC02 備品一覧画面（F02 備品一覧・検索） */
export default function ItemListPage() {
  const navigate = useNavigate();
  const [params, setParams] = useState<ItemSearchParams>({ page: 1 });
  const [result, setResult] = useState<Page<Item> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setLoading(true);
    searchItems(params)
      .then((r) => {
        setResult(r);
        setError(null);
      })
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false));
  }, [params]);

  return (
    <>
      <Typography variant="h5" component="h2" gutterBottom>
        備品一覧
      </Typography>

      <ItemSearchForm initial={params} statuses={['AVAILABLE', 'ON_LOAN', 'REPAIR']} onSearch={setParams} />

      {error && <Alert severity="error">{error}</Alert>}
      {loading && !result && <CircularProgress />}
      {result && (
        <ItemTable
          page={result}
          onPageChange={(page) => setParams({ ...params, page })}
          onRowClick={(item) => navigate(`/items/${item.itemId}`)}
        />
      )}
    </>
  );
}
