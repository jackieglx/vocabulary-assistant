import { screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import { Route, Routes } from 'react-router-dom'
import { http, HttpResponse, server } from '../../../test/server'
import { vocabularyDetail } from '../../../test/fixtures'
import { renderWithProviders } from '../../../test/render'
import { EditVocabularyPage, VocabularyDetailPage } from './VocabularyPages'

function renderDetail() {
  return renderWithProviders(<Routes><Route path="/vocabulary/:id" element={<VocabularyDetailPage />} /></Routes>, ['/vocabulary/11'])
}

function renderEdit() {
  return renderWithProviders(<Routes><Route path="/vocabulary/:id/edit" element={<EditVocabularyPage />} /></Routes>, ['/vocabulary/11/edit'])
}

test.each([
  ['NEW', '新词'],
  ['LEARNING', '学习中'],
  ['REVIEWING', '复习中'],
  ['MASTERED', '已掌握'],
] as const)('maps the %s review status in vocabulary detail', async (reviewStatus, label) => {
  server.use(http.get('*/api/vocabulary-items/:id', () => HttpResponse.json({ ...vocabularyDetail, reviewStatus, familiarityLevel: 3, reviewCount: 4, correctCount: 3, incorrectCount: 1, consecutiveCorrectCount: 2 })))
  renderDetail()
  expect(await screen.findByText(label)).toBeInTheDocument()
  expect(screen.getByText('3 / 5')).toBeInTheDocument()
  expect(screen.getByText('尚未复习')).toBeInTheDocument()
  for (const value of ['4', '3', '1', '2']) expect(screen.getAllByText(value).length).toBeGreaterThan(0)
})

test('does not expose review metadata as editable fields', async () => {
  renderEdit()
  expect(await screen.findByRole('heading', { name: /编辑 unwind/ })).toBeInTheDocument()
  for (const label of ['复习状态', '熟悉程度', '复习次数', '正确次数', '错误次数', '连续答对次数', '最近复习时间', '下次复习时间']) expect(screen.queryByLabelText(label)).not.toBeInTheDocument()
})
