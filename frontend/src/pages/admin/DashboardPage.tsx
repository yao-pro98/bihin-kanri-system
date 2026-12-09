import { useEffect, useState } from 'react';
import { Link as RouterLink } from 'react-router-dom';
import { Alert, Box, Card, CardActionArea, CardContent, CircularProgress, Typography } from '@mui/material';
import { fetchDashboard } from '../../api/adminLoans';
import type { Dashboard } from '../../types/dashboard';

interface Tile {
  label: string;
  value: (d: Dashboard) => string;
  to: string;
  /** 0 件でなければ強調する */
  alert?: (d: Dashboard) => boolean;
}

const TILES: Tile[] = [
  { label: '承認待ち', value: (d) => `${d.requestedCount} 件`, to: '/admin/approvals', alert: (d) => d.requestedCount > 0 },
  { label: '受取待ち', value: (d) => `${d.approvedCount} 件`, to: '/admin/loans' },
  { label: '貸出中', value: (d) => `${d.onLoanCount} 件`, to: '/admin/loans' },
  { label: '延滞', value: (d) => `${d.overdueCount} 件`, to: '/admin/loans', alert: (d) => d.overdueCount > 0 },
  { label: '貸出可の備品', value: (d) => `${d.availableItemCount} / ${d.totalItemCount} 点`, to: '/admin/items' },
];

/** SC05 ダッシュボード（F12） */
export default function DashboardPage() {
  const [data, setData] = useState<Dashboard | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchDashboard()
      .then(setData)
      .catch((e: Error) => setError(e.message));
  }, []);

  return (
    <>
      <Typography variant="h5" component="h2" gutterBottom>
        ダッシュボード
      </Typography>
      {error && <Alert severity="error">{error}</Alert>}
      {!data && !error && <CircularProgress />}
      {data && (
        <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: 2 }}>
          {TILES.map((t) => {
            const highlight = t.alert?.(data) ?? false;
            return (
              <Card key={t.label} variant="outlined" sx={highlight ? { borderColor: 'error.main', borderWidth: 2 } : undefined}>
                <CardActionArea component={RouterLink} to={t.to}>
                  <CardContent>
                    <Typography color="text.secondary" gutterBottom>
                      {t.label}
                    </Typography>
                    <Typography variant="h4" component="p" color={highlight ? 'error' : 'text.primary'}>
                      {t.value(data)}
                    </Typography>
                  </CardContent>
                </CardActionArea>
              </Card>
            );
          })}
        </Box>
      )}
    </>
  );
}
