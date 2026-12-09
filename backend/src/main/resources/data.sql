-- =====================================================
-- 学内備品貸出管理システム 初期データ（テスト用ダミーデータ）
-- 全ユーザーの初期パスワード: Password1
-- =====================================================

SET NAMES utf8mb4;

INSERT INTO users (login_id, password_hash, user_name, role) VALUES
('admin01',  '$2a$10$yqy260YG7PUF0JWzMZuGC.5XJl.ihEST8djbBRXT8cUuyu9KcfWtW', '管理 太郎', 'ADMIN'),
('s2026001', '$2a$10$yqy260YG7PUF0JWzMZuGC.5XJl.ihEST8djbBRXT8cUuyu9KcfWtW', '山田 花子', 'USER'),
('s2026002', '$2a$10$yqy260YG7PUF0JWzMZuGC.5XJl.ihEST8djbBRXT8cUuyu9KcfWtW', '佐藤 一郎', 'USER'),
('s2026003', '$2a$10$yqy260YG7PUF0JWzMZuGC.5XJl.ihEST8djbBRXT8cUuyu9KcfWtW', '鈴木 次郎', 'USER');

INSERT INTO categories (category_name, display_order) VALUES
('映像機器', 1),
('PC・周辺機器', 2),
('カメラ', 3),
('工具', 4),
('その他', 99);

INSERT INTO rooms (room_name, location) VALUES
('第1実験室', 'A棟2階'),
('第2実験室', 'A棟3階'),
('多目的室', 'B棟1階'),
('活動室', 'C棟1階');

INSERT INTO items (item_code, item_name, category_id, room_id, status, note) VALUES
('PJ-001', 'プロジェクター EPSON', 1, 3, 'AVAILABLE', NULL),
('PJ-002', 'プロジェクター EPSON', 1, 3, 'ON_LOAN',   NULL),
('SC-001', 'ポータブルスクリーン', 1, 3, 'AVAILABLE', NULL),
('PC-001', 'ノートPC 14インチ', 2, 1, 'AVAILABLE', '充電器付属'),
('PC-002', 'ノートPC 14インチ', 2, 1, 'REPAIR',    'キーボード故障のため修理中'),
('PC-003', 'タブレット 10インチ', 2, 2, 'AVAILABLE', NULL),
('CM-001', 'デジタル一眼カメラ', 3, 4, 'ON_LOAN',   'SDカード 32GB 付属'),
('CM-002', 'ビデオカメラ', 3, 4, 'AVAILABLE', '三脚は別途貸出'),
('TL-001', '電動ドライバー', 4, 2, 'AVAILABLE', NULL),
('TL-002', 'はんだごてセット', 4, 2, 'AVAILABLE', NULL),
('OT-001', '延長コード 5m', 5, 3, 'AVAILABLE', NULL),
('OT-002', 'ワイヤレスマイク', 5, 3, 'DISABLED',  '紛失のため利用停止');

-- ページング確認用の追加データ（1ページ20件のため、合計21件以上にする）
INSERT INTO items (item_code, item_name, category_id, room_id, status, note) VALUES
('PJ-003', 'プロジェクター 小型', 1, 1, 'AVAILABLE', NULL),
('SC-002', '大型スクリーン 100インチ', 1, 3, 'AVAILABLE', '設置に2名必要'),
('PC-004', 'ノートPC 14インチ', 2, 1, 'AVAILABLE', '充電器付属'),
('PC-005', 'ノートPC 14インチ', 2, 1, 'AVAILABLE', '充電器付属'),
('PC-006', 'ワイヤレスマウス', 2, 1, 'AVAILABLE', NULL),
('PC-007', 'モバイルWi-Fiルーター', 2, 2, 'AVAILABLE', NULL),
('CM-003', '三脚', 3, 4, 'AVAILABLE', NULL),
('CM-004', 'ウェブカメラ', 3, 2, 'AVAILABLE', NULL),
('TL-003', 'デジタルマルチメーター', 4, 2, 'AVAILABLE', NULL),
('TL-004', '工具セット', 4, 2, 'REPAIR', 'ドライバーが一部欠品'),
('OT-003', 'ホワイトボード（移動式）', 5, 3, 'AVAILABLE', NULL),
('OT-004', 'ポータブルスピーカー', 5, 4, 'AVAILABLE', NULL);

-- 貸出（各ステータスのサンプル）
INSERT INTO loans (item_id, user_id, planned_start_date, planned_return_date, purpose, status, reject_reason, approved_by, approved_at, lent_at, returned_at) VALUES
-- 申請中
(1, 2, '2026-12-10', '2026-12-12', 'ゼミ発表で使用', 'REQUESTED', NULL, NULL, NULL, NULL, NULL),
-- 承認済（受取待ち）
(4, 3, '2026-12-08', '2026-12-15', 'プログラミング演習', 'APPROVED', NULL, 1, '2026-12-04 10:00:00', NULL, NULL),
-- 貸出中
(2, 2, '2026-12-01', '2026-12-07', 'サークル説明会', 'ON_LOAN', NULL, 1, '2026-11-30 15:00:00', '2026-12-01 09:30:00', NULL),
-- 貸出中（延滞）
(7, 4, '2026-11-20', '2026-11-27', '学園祭の記録撮影', 'ON_LOAN', NULL, 1, '2026-11-19 11:00:00', '2026-11-20 10:00:00', NULL),
-- 返却済
(8, 3, '2026-11-10', '2026-11-12', '授業課題の撮影', 'RETURNED', NULL, 1, '2026-11-09 13:00:00', '2026-11-10 09:00:00', '2026-11-12 17:00:00'),
-- 却下
(9, 4, '2026-12-03', '2026-12-31', '個人の引っ越し作業', 'REJECTED', '学業・課外活動以外の目的のため', 1, '2026-12-02 16:00:00', NULL, NULL);
