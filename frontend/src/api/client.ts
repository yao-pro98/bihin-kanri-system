/** API 呼び出し時のエラー（HTTP ステータスを保持する） */
export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
  ) {
    super(message);
  }
}

/** JSON API を呼び出す共通関数（セッション Cookie は同一オリジンのため自動送信される） */
export async function apiFetch<T>(url: string, options: RequestInit = {}): Promise<T> {
  const res = await fetch(url, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...options.headers },
  });
  if (!res.ok) {
    let message = `通信エラーが発生しました（${res.status}）`;
    try {
      const body = await res.json();
      if (body?.message) message = body.message;
    } catch {
      // レスポンスが JSON でない場合はデフォルトのメッセージを使う
    }
    throw new ApiError(res.status, message);
  }
  const text = await res.text();
  return (text ? JSON.parse(text) : undefined) as T;
}
