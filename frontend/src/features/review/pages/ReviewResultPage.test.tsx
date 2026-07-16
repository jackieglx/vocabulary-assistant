import { screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import { renderWithProviders } from '../../../test/render'
import type { ReviewSession } from '../types'
import { ReviewResultPage } from './ReviewPages'

const session: ReviewSession = { startedAt: '2026-07-15T10:00:00Z', completedAt: '2026-07-15T10:12:00Z', reviewedCount: 4, againCount: 1, hardCount: 1, goodCount: 1, easyCount: 1, correctCount: 3, incorrectCount: 1, remainingDueCount: 2 }

test('renders every session counter and the calculated accuracy', () => {
  renderWithProviders(<ReviewResultPage />, [{ pathname: '/review/result', state: session }])
  for (const value of ['4', '1', '3', '75%', '2']) expect(screen.getAllByText(value).length).toBeGreaterThan(0)
  expect(screen.getByText('开始时间')).toBeInTheDocument()
  expect(screen.getByText('完成时间')).toBeInTheDocument()
})

test('uses a safe fallback when session state is unavailable', () => {
  renderWithProviders(<ReviewResultPage />, ['/review/result'])
  expect(screen.getByRole('heading', { name: '本次复习记录已不可恢复' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: '返回仪表盘' })).toHaveAttribute('href', '/')
  expect(screen.getByRole('link', { name: '返回今日复习' })).toHaveAttribute('href', '/review')
  expect(screen.getByRole('link', { name: '查看复习历史' })).toHaveAttribute('href', '/review/history')
})
