# 学内備品貸出管理システム

学内の機能室（実験室・活動室など）にある備品の貸出を、紙の台帳から Web で管理できるようにするアプリケーションです。
学生がオンラインで貸出を申請し、管理者（教員・TA）が承認・貸出・返却までを管理します。

日本の開発現場で一般的なウォーターフォール型の工程（**企画 → 要件定義 → 基本設計 → 製造 → テスト**）に沿って、設計書・テスト仕様書を作成しながら 1名で開発しました。

![ダッシュボード](docs/images/sc05_dashboard.png)

## 主な機能

| 一般ユーザー（学生） | 管理者（教員・TA） |
| --- | --- |
| 備品の検索（名称・分類・機能室・状態、ページング） | ダッシュボード（承認待ち・貸出中・延滞の件数） |
| 備品詳細の確認・貸出申請 | 申請の承認・却下（却下理由の入力） |
| 自分の貸出履歴の確認・申請の取消 | 貸出登録・返却登録、延滞一覧（利用日数・延滞日数） |
| | 備品・ユーザーの登録・編集・利用停止 |
| | 備品一覧・貸出履歴の CSV 出力 |

### 業務の流れ

```mermaid
stateDiagram-v2
    [*] --> 申請中: 学生が申請
    申請中 --> 承認済: 管理者が承認
    申請中 --> 却下: 管理者が却下
    申請中 --> 取消: 学生が取消
    承認済 --> 貸出中: 受け取り時に貸出登録
    貸出中 --> 返却済: 返却時に返却登録
```

貸出申請時には、要件定義で定めた業務ルール（最大14日間、同時に3件まで、延滞中は申請不可、期間の重複不可など）をサーバー側でチェックします。

## 画面

| 備品一覧（検索・ページング） | 貸出申請 |
| --- | --- |
| ![備品一覧](docs/images/sc02_items.png) | ![貸出申請](docs/images/sc03_item_detail.png) |

| 申請承認 | 貸出・返却管理 |
| --- | --- |
| ![申請承認](docs/images/sc06_approvals.png) | ![貸出・返却管理](docs/images/sc07_loans.png) |

全画面の仕様は [画面設計書](docs/06_画面設計書.md) を参照してください。

## 技術構成

| 層 | 技術 |
| --- | --- |
| フロントエンド | React 18 / TypeScript / Vite / MUI / React Router |
| バックエンド | Java 17 / Spring Boot 3.5 / Spring Security / MyBatis |
| データベース | MySQL 8.4 |
| テスト | JUnit 5 / Mockito / AssertJ |
| ツール | Git / GitHub / IntelliJ IDEA |

```mermaid
flowchart LR
    B[ブラウザ<br/>React] -- "REST API（JSON）<br/>セッション Cookie" --> C[Controller]
    subgraph Spring Boot
        C --> S[Service<br/>業務ルール]
        S --> M[Mapper<br/>MyBatis]
    end
    M -- SQL --> D[(MySQL)]
```

### 設計で工夫した点

- **権限チェックはサーバー側で行う**：画面のメニュー・ボタンをロールで出し分けるだけでなく、API ごとに Spring Security でアクセスを制御しています（権限マトリクスは要件定義書 3.2）。
- **セキュリティ**：パスワードは BCrypt でハッシュ化、ログイン失敗時は ID とパスワードのどちらが誤りか表示しない、ログイン時にセッションIDを変更（セッション固定攻撃対策）、30分でセッション切れ。
- **状態の不整合を防ぐ**：承認・貸出・返却の更新は「更新前の状態」を条件にした UPDATE で行い、他の管理者が先に操作した場合はエラーにしています。貸出・返却と備品の状態更新は 1トランザクションで処理します。
- **データは物理削除しない**：貸出履歴を残すため、備品・ユーザーは「利用停止」で無効化します。

## ドキュメント

| 工程 | 成果物 |
| --- | --- |
| 企画 | [企画書](docs/01_企画書.md) |
| 要件定義 | [要件定義書](docs/02_要件定義書.md)（機能一覧・権限マトリクス・業務ルール・非機能要件） |
| 基本設計 | [テーブル定義書・ER図](docs/03_テーブル定義書.md) / [API一覧](docs/04_API一覧.md) / [画面設計書](docs/06_画面設計書.md) |
| テスト | [テスト仕様書兼結果報告書](docs/05_テスト仕様書兼結果報告書.md)（単体 38件・結合 32件・総合 4件、障害管理表） |

## ローカルでの起動方法

### 必要なもの

- JDK 17 以上
- Node.js（LTS 版）
- MySQL 8.x

### 1. データベースの作成

MySQL に接続し、以下を実行します。

```sql
CREATE DATABASE bihin_kanri CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
USE bihin_kanri;
SOURCE backend/src/main/resources/schema.sql;
SOURCE backend/src/main/resources/data.sql;
```

> Windows の MySQL コマンドラインクライアントを使う場合は、先に `charset utf8mb4` を実行してください。

### 2. バックエンドの起動

`backend/src/main/resources/application-local.yml.example` をコピーして `application-local.yml` を作成し、MySQL のパスワードを設定します（このファイルは Git 管理対象外です）。

```bash
cd backend
mvn spring-boot:run   # Maven が必要。または IntelliJ IDEA で BihinApplication を実行
```

`http://localhost:8080` で起動します。

### 3. フロントエンドの起動

```bash
cd frontend
npm install
npm run dev
```

ブラウザで `http://localhost:5173/` を開きます。

### テストアカウント

パスワードはすべて `Password1` です（テスト用のダミーデータです）。

| ユーザーID | ロール |
| --- | --- |
| admin01 | 管理者 |
| s2026001 〜 s2026003 | 一般ユーザー |

### 単体テストの実行

IntelliJ IDEA で `backend/src/test/java` を右クリックし、「すべてのテストを実行」を選択します。

## ディレクトリ構成

```
.
├── docs/                      設計書・テスト仕様書
│   └── images/                画面キャプチャ
├── backend/                   Spring Boot
│   └── src/
│       ├── main/java/.../
│       │   ├── auth/          ログイン・認証
│       │   ├── item/          備品
│       │   ├── loan/          貸出（一般ユーザー）
│       │   ├── admin/         管理者機能
│       │   ├── master/        分類・機能室マスタ
│       │   ├── config/        Spring Security 設定
│       │   └── common/        共通（例外処理・CSV・ページング）
│       ├── main/resources/    application.yml・SQL・MyBatis Mapper
│       └── test/java/         単体テスト
└── frontend/                  React
    └── src/
        ├── pages/             画面（admin/ は管理者画面）
        ├── components/        共通部品
        ├── api/               API 呼び出し
        ├── auth/              ログイン状態の管理
        └── types/             型定義
```
