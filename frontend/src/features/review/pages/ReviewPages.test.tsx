import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import { http, HttpResponse, apiError, server } from '../../../test/server'
import { againSubmission, duePage, duePhrase, emptyDuePage, goodSubmission, page } from '../../../test/fixtures'
import { renderWithProviders } from '../../../test/render'
import { ReviewPage } from './ReviewPages'

const dueEndpoint = '*/api/reviews/due'

test('shows an accessible loading state while due reviews are pending', () => {
  server.use(http.get(dueEndpoint, () => new Promise(() => {})))
  renderWithProviders(<ReviewPage />, ['/review'])
  expect(screen.getByText('正在加载今日复习…')).toHaveAttribute('aria-busy', 'true')
})

test('shows the completion state for an empty due page without a fake result', async () => {
  server.use(http.get(dueEndpoint, () => HttpResponse.json(emptyDuePage)))
  renderWithProviders(<ReviewPage />, ['/review'])
  expect(await screen.findByRole('heading', { name: '今天的复习已经完成' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: '返回仪表盘' })).toHaveAttribute('href', '/')
  expect(screen.getByRole('link', { name: '查看词汇库' })).toHaveAttribute('href', '/vocabulary')
  expect(screen.getByRole('link', { name: '查看复习历史' })).toHaveAttribute('href', '/review/history')
  expect(screen.queryByRole('button', { name: '查看本次结果' })).not.toBeInTheDocument()
})

test('keeps answers and ratings hidden until the user reveals a due item', async () => {
  const user = userEvent.setup()
  renderWithProviders(<ReviewPage />, ['/review'])
  expect(await screen.findByRole('heading', { name: /unwind/ })).toBeInTheDocument()
  expect(screen.getByText(/ʌnˈwaɪnd/)).toBeInTheDocument()
  expect(screen.queryByText('放松')).not.toBeInTheDocument()
  expect(screen.queryByRole('button', { name: '记得' })).not.toBeInTheDocument()

  await user.click(screen.getByRole('button', { name: '查看答案' }))
  expect(screen.getByText('放松')).toBeInTheDocument()
  expect(screen.getByText('我需要时间放松。')).toBeInTheDocument()
  expect(screen.getByText('连续答对次数')).toBeInTheDocument()
  for (const name of ['不会', '困难', '记得', '很简单']) expect(screen.getByRole('button', { name })).toBeInTheDocument()
})

test.each([
  ['记得', 'GOOD'],
  ['不会', 'AGAIN'],
  ['困难', 'HARD'],
  ['很简单', 'EASY'],
] as const)('submits %s with the %s rating contract', async (buttonName, rating) => {
  const user = userEvent.setup()
  const requests: unknown[] = []
  server.use(http.post('*/api/reviews/:id', async ({ request }) => { requests.push(await request.json()); return HttpResponse.json({ ...goodSubmission, rating }) }))
  renderWithProviders(<ReviewPage />, ['/review'])
  await user.click(await screen.findByRole('button', { name: '查看答案' }))
  await user.click(screen.getByRole('button', { name: buttonName }))
  await waitFor(() => expect(requests).toEqual([{ rating }]))
})

test('moves to the next due item after GOOD and uses the server nextReviewAt feedback', async () => {
  const user = userEvent.setup()
  let dueCalls = 0
  server.use(
    http.get(dueEndpoint, () => HttpResponse.json(dueCalls++ === 0 ? duePage : page([duePhrase], { size: 1, totalElements: 1, totalPages: 1 }))),
    http.post('*/api/reviews/:id', () => HttpResponse.json(goodSubmission)),
  )
  renderWithProviders(<ReviewPage />, ['/review'])
  await user.click(await screen.findByRole('button', { name: '查看答案' }))
  await user.click(screen.getByRole('button', { name: '记得' }))
  expect(await screen.findByRole('heading', { name: /take it easy/ })).toBeInTheDocument()
  expect(screen.getByText('已记录，下次复习时间：7/16/2026, 5:00:00 AM')).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: '记得' })).not.toBeInTheDocument()
})

test('records AGAIN once and shows the completion state after the last item', async () => {
  const user = userEvent.setup()
  let dueCalls = 0
  server.use(
    http.get(dueEndpoint, () => HttpResponse.json(dueCalls++ === 0 ? duePage : emptyDuePage)),
    http.post('*/api/reviews/:id', () => HttpResponse.json(againSubmission)),
  )
  renderWithProviders(<ReviewPage />, ['/review'])
  await user.click(await screen.findByRole('button', { name: '查看答案' }))
  await user.click(screen.getByRole('button', { name: '不会' }))
  expect(await screen.findByText('本次已复习 1 项。')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: '查看本次结果' })).toBeInTheDocument()
})

test('disables every rating while submitting and prevents duplicate requests', async () => {
  const user = userEvent.setup()
  let complete!: () => void
  let requests = 0
  server.use(http.post('*/api/reviews/:id', () => new Promise(resolve => { requests += 1; complete = () => resolve(HttpResponse.json(goodSubmission)) })))
  renderWithProviders(<ReviewPage />, ['/review'])
  await user.click(await screen.findByRole('button', { name: '查看答案' }))
  await user.click(screen.getByRole('button', { name: '记得' }))
  await waitFor(() => ratingsDisabled())
  await user.click(screen.getByRole('button', { name: '记得' }))
  expect(requests).toBe(1)
  complete()
  expect(await screen.findByRole('button', { name: '查看答案' })).toBeInTheDocument()
})

test('keeps the revealed item after a backend error and exposes requestId with retry', async () => {
  const user = userEvent.setup()
  server.use(http.post('*/api/reviews/:id', () => apiError(409, 'REVIEW_CONFLICT', '无法提交复习')))
  renderWithProviders(<ReviewPage />, ['/review'])
  await user.click(await screen.findByRole('button', { name: '查看答案' }))
  await user.click(screen.getByRole('button', { name: '记得' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('无法提交复习')
  expect(screen.getByRole('alert')).toHaveTextContent('test-request-id')
  expect(screen.getByRole('heading', { name: /unwind/ })).toBeInTheDocument()
  expect(screen.getByText('放松')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: '记得' })).toBeInTheDocument()
  await user.click(screen.getByRole('button', { name: '重试' }))
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
})

function ratingsDisabled() {
  for (const name of ['不会', '困难', '记得', '很简单']) expect(screen.getByRole('button', { name })).toBeDisabled()
}
