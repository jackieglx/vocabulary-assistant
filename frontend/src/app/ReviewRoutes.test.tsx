import { render, screen } from '@testing-library/react'
import { afterEach, expect, test } from 'vitest'
import { App } from './App'
import { AppProviders } from './providers'

function renderRoute(path: string) {
  window.history.pushState({}, '', path)
  return render(<AppProviders><App /></AppProviders>)
}

afterEach(() => window.history.pushState({}, '', '/'))

test('/review renders', async () => {
  renderRoute('/review')
  expect(await screen.findByRole('heading', { name: /unwind/ })).toBeInTheDocument()
})

test('/review/result renders the session fallback', () => {
  renderRoute('/review/result')
  expect(screen.getByRole('heading', { name: '本次复习记录已不可恢复' })).toBeInTheDocument()
})

test('/review/history renders', async () => {
  renderRoute('/review/history')
  expect(await screen.findByRole('heading', { name: '复习历史' })).toBeInTheDocument()
})

test('the original 404 route remains available', () => {
  renderRoute('/not-a-route')
  expect(screen.getByRole('heading', { name: '页面不存在' })).toBeInTheDocument()
})
