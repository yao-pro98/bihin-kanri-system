# 学内備品貸出管理システム API一覧

| 項目 | 内容 |
| --- | --- |
| 版 | 1.2 |
| 作成日 | 2026-12-06 |
| 作成者 | YAO |
| 関連文書 | [02_要件定義書](./02_要件定義書.md)、[03_テーブル定義書](./03_テーブル定義書.md) |

## 1. 共通仕様

| 項目 | 内容 |
| --- | --- |
| ベースURL | `http://localhost:8080`（開発時はフロントエンドから `/api` をプロキシ） |
| データ形式 | JSON（UTF-8）。日付は `YYYY-MM-DD`、日時は `YYYY-MM-DDThh:mm:ss` |
| 認証方式 | セッション Cookie（ログイン API 成功時に発行） |
| 未ログイン | 401 Unauthorized |
| 権限不足 | 403 Forbidden |

### エラーレスポンス

```json
{ "message": "画面に表示するエラーメッセージ" }
```

| ステータス | 意味 |
| --- | --- |
| 400 | 入力エラー・業務ルール違反 |
| 401 | 未ログイン、ログイン失敗 |
| 403 | 権限なし |
| 404 | 対象データなし |

## 2. API一覧

権限：全 = ログインユーザー全員、U = 一般ユーザーのみ、A = 管理者のみ、－ = ログイン不要

| No. | API | メソッド | URL | 権限 | 機能 | 状態 |
| --- | --- | --- | --- | --- | --- | --- |
| A01 | ログイン | POST | `/api/auth/login` | － | F01 | 実装済 |
| A02 | ログアウト | POST | `/api/auth/logout` | 全 | F01 | 実装済 |
| A03 | ログインユーザー取得 | GET | `/api/auth/me` | 全 | F01 | 実装済 |
| A04 | 備品検索 | GET | `/api/items?keyword=&categoryId=&roomId=&status=&page=` | 全 | F02 | 実装済 |
| A05 | 備品詳細取得 | GET | `/api/items/{itemId}` | 全 | F03 | 実装済 |
| A06 | 貸出申請 | POST | `/api/loans` | U | F04 | 実装済 |
| A07 | 本人の貸出履歴取得 | GET | `/api/loans/mine` | U | F05 | 実装済 |
| A08 | 申請取消 | POST | `/api/loans/{loanId}/cancel` | U | F05 | 実装済 |
| A09 | 貸出一覧取得（管理者） | GET | `/api/admin/loans?status=&overdueOnly=` | A | F06, F07, F10 | 実装済 |
| A10 | 申請承認 | POST | `/api/admin/loans/{loanId}/approve` | A | F06 | 実装済 |
| A11 | 申請却下 | POST | `/api/admin/loans/{loanId}/reject` | A | F06 | 実装済 |
| A12 | 貸出登録 | POST | `/api/admin/loans/{loanId}/lend` | A | F07 | 実装済 |
| A13 | 返却登録 | POST | `/api/admin/loans/{loanId}/return` | A | F07 | 実装済 |
| A14 | 分類一覧取得 | GET | `/api/masters/categories` | 全 | F02, F08 | 実装済 |
| A15 | 機能室一覧取得 | GET | `/api/masters/rooms` | 全 | F02, F08 | 実装済 |
| A16 | 備品検索（管理者・利用停止含む） | GET | `/api/admin/items?（A04と同じ）` | A | F08 | 実装済 |
| A17 | 備品詳細取得（管理者） | GET | `/api/admin/items/{itemId}` | A | F08 | 実装済 |
| A18 | 備品登録 | POST | `/api/admin/items` | A | F08 | 実装済 |
| A19 | 備品更新 | PUT | `/api/admin/items/{itemId}` | A | F08 | 実装済 |
| A20 | ユーザー一覧取得 | GET | `/api/admin/users` | A | F09 | 実装済 |
| A21 | ユーザー詳細取得 | GET | `/api/admin/users/{userId}` | A | F09 | 実装済 |
| A22 | ユーザー登録 | POST | `/api/admin/users` | A | F09 | 実装済 |
| A23 | ユーザー更新 | PUT | `/api/admin/users/{userId}` | A | F09 | 実装済 |
| A24 | 備品一覧 CSV 出力 | GET | `/api/admin/items/csv?（A04と同じ）` | A | F11 | 実装済 |
| A25 | 貸出履歴 CSV 出力 | GET | `/api/admin/loans/csv?（A09と同じ）` | A | F11 | 実装済 |
| A26 | ダッシュボード | GET | `/api/admin/loans/dashboard` | A | F12 | 実装済 |

## 3. API詳細

### A01 ログイン

リクエスト

```json
{ "loginId": "s2026001", "password": "Password1" }
```

レスポンス（200）

```json
{ "userId": 2, "loginId": "s2026001", "userName": "山田 花子", "role": "USER" }
```

失敗時（401）：`{ "message": "ユーザーIDまたはパスワードが正しくありません" }`

### A04 備品一覧取得 / A05 備品詳細取得

レスポンス（200、A04 は配列）

```json
{
  "itemId": 1,
  "itemCode": "PJ-001",
  "itemName": "プロジェクター EPSON",
  "categoryName": "映像機器",
  "roomName": "多目的室",
  "status": "AVAILABLE",
  "note": null
}
```

- A04 は利用停止（DISABLED）の備品を含まない
- A05 は存在しない・利用停止の場合 404

### A06 貸出申請

リクエスト

```json
{
  "itemId": 1,
  "plannedStartDate": "2026-12-10",
  "plannedReturnDate": "2026-12-12",
  "purpose": "ゼミ発表で使用"
}
```

レスポンス：201（本文なし）。業務ルール（要件定義書 3.4 R01〜R06）に違反する場合は 400 とメッセージを返す。

### A07 本人の貸出履歴取得

レスポンス（200、申請日時の降順）

```json
[
  {
    "loanId": 1,
    "itemId": 1,
    "itemCode": "PJ-001",
    "itemName": "プロジェクター EPSON",
    "plannedStartDate": "2026-12-10",
    "plannedReturnDate": "2026-12-12",
    "purpose": "ゼミ発表で使用",
    "status": "REQUESTED",
    "rejectReason": null,
    "lentAt": null,
    "returnedAt": null,
    "createdAt": "2026-12-06T10:00:00"
  }
]
```

### A08 申請取消

レスポンス：200（本文なし）。本人の「申請中」以外は 400。

### A09 貸出一覧取得（管理者）

クエリパラメータ

| パラメータ | 必須 | 説明 |
| --- | --- | --- |
| status | × | REQUESTED / APPROVED / ON_LOAN など。未指定なら全件 |
| overdueOnly | × | true なら延滞中（貸出中かつ返却予定日 < 本日）のみ |

レスポンス（200）：A07 の項目に加えて以下を返す

| 項目 | 説明 |
| --- | --- |
| userId / loginId / userName | 申請者（借りた人） |
| approverName / approvedAt | 承認・却下した管理者と日時 |
| usedDays | 利用日数（貸出中：貸出日〜本日、返却済：貸出日〜返却日。未貸出は null） |
| overdueDays | 延滞日数（延滞していなければ 0） |

### A10〜A13 承認・却下・貸出登録・返却登録

| API | 更新前の状態 | 更新後の状態 | 備品の状態 |
| --- | --- | --- | --- |
| A10 承認 | 申請中 | 承認済 | 変更なし |
| A11 却下 | 申請中 | 却下 | 変更なし |
| A12 貸出登録 | 承認済 | 貸出中 | 貸出可 → 貸出中 |
| A13 返却登録 | 貸出中 | 返却済 | 貸出中 → 貸出可 |

- A11 のリクエスト：`{ "reason": "却下理由（必須、200文字以内）" }`
- 更新前の状態が異なる場合（他の管理者が先に操作した等）は 400
- A10 は同じ備品で期間が重なる承認済・貸出中がある場合 400（R05）

### A04 備品検索 / A16 備品検索（管理者）

クエリパラメータ（すべて任意）

| パラメータ | 説明 |
| --- | --- |
| keyword | 備品名・備品番号の部分一致 |
| categoryId / roomId | 分類・機能室 |
| status | AVAILABLE / ON_LOAN / REPAIR（A16 は DISABLED も可） |
| page | ページ番号（1始まり、既定値 1）。1ページ 20件 |

レスポンス（200）

```json
{ "content": [ { "itemId": 1, "itemCode": "PJ-001", "...": "..." } ], "total": 24, "page": 1, "size": 20 }
```

### A18 / A19 備品登録・更新

```json
{ "itemCode": "PJ-003", "itemName": "プロジェクター 小型", "categoryId": 1, "roomId": 1, "status": "AVAILABLE", "note": "" }
```

- 備品番号は半角英数字とハイフン、重複不可
- 登録時の status は AVAILABLE / REPAIR のみ。更新時は AVAILABLE / REPAIR / DISABLED
- 貸出中の備品は status を変更できない（返却登録で自動的に戻る）

### A22 / A23 ユーザー登録・更新

```json
{ "loginId": "s2026010", "userName": "高橋 三郎", "role": "USER", "password": "Password1" }
```

```json
{ "userName": "高橋 三郎", "role": "USER", "isActive": true, "password": "" }
```

- パスワードは 8文字以上、英字と数字を含む（BCrypt でハッシュ化して保存）
- 更新時の password が空ならパスワードは変更しない
- 自分自身のロール変更・利用停止はできない

### A24 / A25 CSV 出力

UTF-8（BOM付き）、CRLF 改行。ファイル名は `items_YYYYMMDD.csv` / `loans_YYYYMMDD.csv`。

### A26 ダッシュボード

```json
{ "requestedCount": 1, "approvedCount": 2, "onLoanCount": 2, "overdueCount": 1, "availableItemCount": 18, "totalItemCount": 23 }
```

## 改訂履歴

| 版 | 日付 | 内容 | 作成者 |
| --- | --- | --- | --- |
| 1.0 | 2026-12-06 | 初版作成（A01〜A08 実装済） | YAO |
| 1.1 | 2026-12-06 | A09〜A13（管理者 API）を実装 | YAO |
| 1.2 | 2026-12-09 | A04 を検索・ページング対応に変更、A14〜A26 を追加 | YAO |
