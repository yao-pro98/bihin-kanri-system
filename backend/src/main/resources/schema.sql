-- =====================================================
-- 学内備品貸出管理システム DDL
-- DBMS: MySQL 8.4 / DB: bihin_kanri
-- 詳細は docs/03_テーブル定義書.md を参照
-- =====================================================

SET NAMES utf8mb4;

DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- ユーザー
CREATE TABLE users (
    user_id       BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'ユーザーID',
    login_id      VARCHAR(20)  NOT NULL                COMMENT 'ログインID（学籍番号/職員番号）',
    password_hash VARCHAR(100) NOT NULL                COMMENT 'パスワード（BCrypt）',
    user_name     VARCHAR(50)  NOT NULL                COMMENT '氏名',
    role          VARCHAR(10)  NOT NULL DEFAULT 'USER' COMMENT 'ロール USER/ADMIN',
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE   COMMENT '有効フラグ',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_users_login_id (login_id)
) COMMENT 'ユーザー';

-- 分類
CREATE TABLE categories (
    category_id   INT          NOT NULL AUTO_INCREMENT COMMENT '分類ID',
    category_name VARCHAR(50)  NOT NULL                COMMENT '分類名',
    display_order INT          NOT NULL DEFAULT 0      COMMENT '表示順',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (category_id),
    UNIQUE KEY uk_categories_name (category_name)
) COMMENT '分類';

-- 機能室
CREATE TABLE rooms (
    room_id    INT          NOT NULL AUTO_INCREMENT COMMENT '機能室ID',
    room_name  VARCHAR(50)  NOT NULL                COMMENT '機能室名',
    location   VARCHAR(100)                         COMMENT '所在地',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (room_id),
    UNIQUE KEY uk_rooms_name (room_name)
) COMMENT '機能室';

-- 備品
CREATE TABLE items (
    item_id     BIGINT       NOT NULL AUTO_INCREMENT     COMMENT '備品ID',
    item_code   VARCHAR(20)  NOT NULL                    COMMENT '備品番号',
    item_name   VARCHAR(100) NOT NULL                    COMMENT '備品名',
    category_id INT          NOT NULL                    COMMENT '分類ID',
    room_id     INT          NOT NULL                    COMMENT '機能室ID',
    status      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE' COMMENT 'ステータス AVAILABLE/ON_LOAN/REPAIR/DISABLED',
    note        VARCHAR(500)                             COMMENT '備考',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (item_id),
    UNIQUE KEY uk_items_code (item_code),
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories (category_id),
    CONSTRAINT fk_items_room     FOREIGN KEY (room_id)     REFERENCES rooms (room_id)
) COMMENT '備品';

-- 貸出
CREATE TABLE loans (
    loan_id             BIGINT       NOT NULL AUTO_INCREMENT     COMMENT '貸出ID',
    item_id             BIGINT       NOT NULL                    COMMENT '備品ID',
    user_id             BIGINT       NOT NULL                    COMMENT '申請者ID',
    planned_start_date  DATE         NOT NULL                    COMMENT '貸出予定日',
    planned_return_date DATE         NOT NULL                    COMMENT '返却予定日',
    purpose             VARCHAR(200) NOT NULL                    COMMENT '利用目的',
    status              VARCHAR(20)  NOT NULL DEFAULT 'REQUESTED' COMMENT 'ステータス REQUESTED/APPROVED/REJECTED/CANCELED/ON_LOAN/RETURNED',
    reject_reason       VARCHAR(200)                             COMMENT '却下理由',
    approved_by         BIGINT                                   COMMENT '承認者ID',
    approved_at         DATETIME                                 COMMENT '承認日時',
    lent_at             DATETIME                                 COMMENT '貸出日時',
    returned_at         DATETIME                                 COMMENT '返却日時',
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作成日時（申請日時）',
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日時',
    PRIMARY KEY (loan_id),
    KEY idx_loans_item_status (item_id, status),
    KEY idx_loans_user_status (user_id, status),
    CONSTRAINT fk_loans_item     FOREIGN KEY (item_id)     REFERENCES items (item_id),
    CONSTRAINT fk_loans_user     FOREIGN KEY (user_id)     REFERENCES users (user_id),
    CONSTRAINT fk_loans_approver FOREIGN KEY (approved_by) REFERENCES users (user_id),
    CONSTRAINT ck_loans_period   CHECK (planned_return_date >= planned_start_date)
) COMMENT '貸出';
