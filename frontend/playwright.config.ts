import { defineConfig } from '@playwright/test'

/** Kiểm tra giao diện với API giả, không cần backend. Ảnh chụp nằm trong test-results/anh. */
export default defineConfig({
  testDir: './e2e',
  outputDir: './test-results/chi-tiet',
  fullyParallel: true,
  workers: 4,
  reporter: 'list',
  // Dùng Edge có sẵn trên Windows để không phải tải thêm trình duyệt
  use: { baseURL: 'http://localhost:5173', channel: 'msedge', locale: 'vi-VN' },
  webServer: { command: 'npm run dev', url: 'http://localhost:5173', reuseExistingServer: true },
})
