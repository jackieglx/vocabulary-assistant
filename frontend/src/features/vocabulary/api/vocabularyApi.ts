import { apiClient } from '../../../shared/api/apiClient'
import type { CreateVocabularyRequest, UpdateVocabularyRequest, VocabularyFilters, VocabularyItem, VocabularyPage } from '../types'

function query(filters: VocabularyFilters) { const params = new URLSearchParams({ page: String(filters.page), size: String(filters.size), sort: filters.sort }); if (filters.keyword) params.set('keyword', filters.keyword); if (filters.termType) params.set('termType', filters.termType); return params.toString() }
export const vocabularyApi = {
  list: (filters: VocabularyFilters) => apiClient<VocabularyPage>(`/vocabulary-items?${query(filters)}`),
  get: (id: number) => apiClient<VocabularyItem>(`/vocabulary-items/${id}`),
  create: (body: CreateVocabularyRequest) => apiClient<VocabularyItem>('/vocabulary-items', { method: 'POST', body: JSON.stringify(body) }),
  update: (id: number, body: UpdateVocabularyRequest) => apiClient<VocabularyItem>(`/vocabulary-items/${id}`, { method: 'PATCH', body: JSON.stringify(body) }),
  delete: (id: number) => apiClient<void>(`/vocabulary-items/${id}`, { method: 'DELETE' }),
}
