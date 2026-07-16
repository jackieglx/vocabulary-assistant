import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import { http, HttpResponse, apiError, server } from '../../../test/server'
import { reviewStats, vocabularyPage } from '../../../test/fixtures'
import { renderWithProviders } from '../../../test/render'
import { DashboardPage } from './VocabularyPages'

test('shows all review stats and the UTC boundary notice', async () => {
  renderWithProviders(<DashboardPage />)
  for (const value of ['4', '3', '2', '5', '6', '1']) expect((await screen.findAllByText(value)).length).toBeGreaterThan(0)
  expect(screen.getByText('今日统计按 UTC 计算')).toBeInTheDocument()
})

test('provides accessible review and history navigation cards', async () => {
  renderWithProviders(<DashboardPage />)
  expect(await screen.findByRole('link', { name: /4今日待复习/ })).toHaveAttribute('href', '/review')
  expect(screen.getByRole('link', { name: /6今日已复习/ })).toHaveAttribute('href', '/review/history')
})

test('keeps the dashboard visible while review stats load independently', async () => {
  server.use(http.get('*/api/reviews/stats', () => new Promise(() => {})))
  renderWithProviders(<DashboardPage />)
  expect(await screen.findByRole('heading', { name: '词汇学习面板' })).toBeInTheDocument()
  expect(screen.getByText('正在加载复习统计…')).toHaveAttribute('aria-busy', 'true')
})

test('isolates stats errors and retries only the review overview', async () => {
  const user = userEvent.setup()
  let failed = true
  server.use(
    http.get('*/api/vocabulary-items', () => HttpResponse.json(vocabularyPage)),
    http.get('*/api/reviews/stats', () => {
      if (failed) { failed = false; return apiError(503, 'REVIEW_STATS_UNAVAILABLE', '统计服务不可用') }
      return HttpResponse.json(reviewStats)
    }),
  )
  renderWithProviders(<DashboardPage />)
  expect(await screen.findByRole('heading', { name: '词汇学习面板' })).toBeInTheDocument()
  expect(await screen.findByRole('alert')).toHaveTextContent('统计服务不可用')
  expect(screen.getByRole('alert')).toHaveTextContent('test-request-id')
  await user.click(screen.getByRole('button', { name: '重试' }))
  expect(await screen.findByRole('link', { name: /4今日待复习/ })).toBeInTheDocument()
})
