import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import { http, HttpResponse, apiError, server } from '../../../test/server'
import { historyItem, historyPage, page } from '../../../test/fixtures'
import { renderWithProviders } from '../../../test/render'
import { ReviewHistoryPage } from './ReviewPages'

test('shows loading and then the full review-history contract', async () => {
  renderWithProviders(<ReviewHistoryPage />, ['/review/history'])
  expect(screen.getByText('正在加载历史…')).toHaveAttribute('aria-busy', 'true')
  expect(await screen.findByText('unwind')).toBeInTheDocument()
  expect(screen.getByText('WORD')).toBeInTheDocument()
  expect(screen.getByText(/GOOD · LEARNING → REVIEWING/)).toBeInTheDocument()
  expect(screen.getByText(/熟悉度：2 → 3；连续答对：1 → 2/)).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'unwind' })).toHaveAttribute('href', '/vocabulary/11')
})

test('shows a friendly empty history state', async () => {
  server.use(http.get('*/api/reviews/history', () => HttpResponse.json(page([]))))
  renderWithProviders(<ReviewHistoryPage />, ['/review/history'])
  expect(await screen.findByText('暂无复习记录。')).toBeInTheDocument()
})

test('synchronizes rating filters with URL requests and removes ALL from the query', async () => {
  const user = userEvent.setup()
  const requests: string[] = []
  server.use(http.get('*/api/reviews/history', ({ request }) => { requests.push(new URL(request.url).search); return HttpResponse.json(historyPage) }))
  renderWithProviders(<ReviewHistoryPage />, ['/review/history'])
  await screen.findByText('unwind')
  await user.selectOptions(screen.getByLabelText('评分'), 'GOOD')
  await waitFor(() => expect(requests.some(value => value.includes('rating=GOOD'))).toBe(true))
  await user.selectOptions(screen.getByLabelText('评分'), '')
  await waitFor(() => expect(requests.at(-1)).not.toContain('rating='))
})

test('uses persisted search parameters and loads the next page', async () => {
  const user = userEvent.setup()
  const requests: string[] = []
  server.use(http.get('*/api/reviews/history', ({ request }) => { const url = new URL(request.url); requests.push(url.search); return HttpResponse.json(url.searchParams.get('page') === '2' ? page([{ ...historyItem, id: 102, term: 'second page' }], { page: 2, size: 10, totalElements: 30, totalPages: 3 }) : page([historyItem], { page: Number(url.searchParams.get('page') ?? 0), size: 10, totalElements: 30, totalPages: 3 })) }))
  renderWithProviders(<ReviewHistoryPage />, ['/review/history?page=1&size=10&sort=reviewedAt,desc&rating=AGAIN'])
  expect(await screen.findByDisplayValue('AGAIN')).toBeInTheDocument()
  await waitFor(() => expect(requests[0]).toContain('page=1'))
  expect(requests[0]).toContain('size=10')
  expect(requests[0]).toContain('sort=reviewedAt%2Cdesc')
  await user.click(screen.getByRole('button', { name: '下一页' }))
  expect(await screen.findByText('second page')).toBeInTheDocument()
  expect(requests.at(-1)).toContain('page=2')
})

test('shows a requestId on a history error and retries successfully', async () => {
  const user = userEvent.setup()
  let failed = true
  server.use(http.get('*/api/reviews/history', () => failed ? (failed = false, apiError(500, 'INTERNAL_ERROR', '历史服务不可用')) : HttpResponse.json(historyPage)))
  renderWithProviders(<ReviewHistoryPage />, ['/review/history'])
  expect(await screen.findByRole('alert')).toHaveTextContent('历史服务不可用')
  expect(screen.getByRole('alert')).toHaveTextContent('test-request-id')
  await user.click(screen.getByRole('button', { name: '重试' }))
  expect(await screen.findByText('unwind')).toBeInTheDocument()
})
