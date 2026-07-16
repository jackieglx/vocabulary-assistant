import { defineConfig } from '@playwright/test'
export default defineConfig({ testDir: './e2e', timeout: 45_000, use: { baseURL: process.env.E2E_BASE_URL ?? 'http://127.0.0.1:5173', trace: 'retain-on-failure', screenshot: 'only-on-failure' }, reporter: [['html', { open: 'never' }], ['list']] })
