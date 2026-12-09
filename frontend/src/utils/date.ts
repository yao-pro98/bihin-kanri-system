/** Date を YYYY-MM-DD 形式（ローカル日付）にする */
export function toDateString(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

/** 本日から days 日後の YYYY-MM-DD */
export function daysFromToday(days: number): string {
  const d = new Date();
  d.setDate(d.getDate() + days);
  return toDateString(d);
}

/** "2026-12-04T10:00:00" → "2026-12-04 10:00" */
export function formatDateTime(value: string | null): string {
  return value ? value.replace('T', ' ').slice(0, 16) : '';
}
