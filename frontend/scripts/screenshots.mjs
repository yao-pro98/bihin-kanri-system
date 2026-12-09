/**
 * 画面キャプチャを自動で撮影して docs/images/ に保存するスクリプト
 *
 * 使い方（バックエンド・フロントエンドを起動した状態で）:
 *   npm run screenshots
 *
 * Windows に標準で入っている Microsoft Edge を使って撮影する（Edge がなければ Chrome）。
 */
import { chromium } from 'playwright-core';
import { mkdir } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const BASE = 'http://localhost:5173';
const PASSWORD = 'Password1';
const OUT_DIR = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../../docs/images');

async function launch() {
  for (const channel of ['msedge', 'chrome']) {
    try {
      return await chromium.launch({ channel });
    } catch {
      // 次のブラウザを試す
    }
  }
  throw new Error('Microsoft Edge または Google Chrome が見つかりませんでした');
}

/** ページの読み込みとデータ取得が終わるまで待つ */
async function settle(page) {
  await page.waitForLoadState('networkidle');
  await page.waitForTimeout(500);
}

async function shot(page, name) {
  await settle(page);
  const file = path.join(OUT_DIR, `${name}.png`);
  await page.screenshot({ path: file, fullPage: true });
  console.log(`保存しました: docs/images/${name}.png`);
}

async function login(context, loginId) {
  const page = await context.newPage();
  await page.goto(`${BASE}/login`);
  await page.getByLabel('ユーザーID', { exact: false }).fill(loginId);
  await page.getByLabel('パスワード', { exact: true }).fill(PASSWORD);
  await page.getByRole('button', { name: 'ログイン' }).click();
  await page.waitForURL((url) => !url.pathname.startsWith('/login'));
  return page;
}

async function main() {
  await mkdir(OUT_DIR, { recursive: true });
  const browser = await launch();
  const newContext = () => browser.newContext({ viewport: { width: 1280, height: 800 }, locale: 'ja-JP' });

  try {
    // ---- ログイン前 ----
    {
      const context = await newContext();
      const page = await context.newPage();
      await page.goto(`${BASE}/login`);
      await shot(page, 'sc01_login');
      await context.close();
    }

    // ---- 一般ユーザー（佐藤 一郎） ----
    {
      const context = await newContext();
      const page = await login(context, 's2026002');
      await page.goto(`${BASE}/`);
      await shot(page, 'sc02_items');

      await page.goto(`${BASE}/items/1`);
      await page.getByLabel('利用目的').fill('ゼミ発表で使用');
      await shot(page, 'sc03_item_detail');

      await page.goto(`${BASE}/my-loans`);
      await shot(page, 'sc04_my_loans');
      await context.close();
    }

    // ---- 管理者 ----
    {
      const context = await newContext();
      const page = await login(context, 'admin01');
      await page.goto(`${BASE}/admin`);
      await shot(page, 'sc05_dashboard');

      await page.goto(`${BASE}/admin/approvals`);
      await shot(page, 'sc06_approvals');

      await page.goto(`${BASE}/admin/loans`);
      await settle(page);
      await page.getByRole('tab', { name: '延滞' }).click();
      await shot(page, 'sc07_loans');

      await page.goto(`${BASE}/admin/items`);
      await shot(page, 'sc08_item_manage');

      await page.goto(`${BASE}/admin/items/1/edit`);
      await shot(page, 'sc09_item_form');

      await page.goto(`${BASE}/admin/users`);
      await shot(page, 'sc10_user_manage');

      await page.goto(`${BASE}/admin/users/2/edit`);
      await shot(page, 'sc11_user_form');
      await context.close();
    }

    console.log('\nすべての画面キャプチャを保存しました。');
  } finally {
    await browser.close();
  }
}

main().catch((e) => {
  console.error('\n撮影に失敗しました:', e.message);
  console.error('バックエンド（8080）とフロントエンド（5173）が起動しているか確認してください。');
  process.exit(1);
});
