/** @vitest-environment node */
import { afterEach, expect, test, vi } from 'vitest'
import { apiClient } from './apiClient'
import { ApiError } from './ApiError'
import { apiError, http, HttpResponse, server } from '../../test/server'

test('parses a 200 JSON response through MSW', async () => { server.use(http.get('*/api/vocabulary-items/1', () => HttpResponse.json({ id: 1, term: 'unwind' }))); await expect(apiClient<{ id: number; term: string }>('/vocabulary-items/1')).resolves.toEqual({ id: 1, term: 'unwind' }) })
test('returns undefined for 204', async () => { server.use(http.delete('*/api/vocabulary-items/1', () => new HttpResponse(null, { status: 204 }))); await expect(apiClient<void>('/vocabulary-items/1', { method: 'DELETE' })).resolves.toBeUndefined() })
test('preserves structured backend field errors', async () => { server.use(http.post('*/api/vocabulary-items', () => apiError(400, 'VALIDATION_ERROR', 'Invalid', [{ field: 'term', message: 'required' }]))); await expect(apiClient('/vocabulary-items', { method: 'POST', body: '{}' })).rejects.toMatchObject({ response: { code: 'VALIDATION_ERROR', requestId: 'test-request-id', fieldErrors: [{ field: 'term' }] } }) })
test('maps network errors to ApiError', async () => { server.use(http.get('*/api/offline', () => HttpResponse.error())); await expect(apiClient('/offline')).rejects.toBeInstanceOf(ApiError) })
test('maps an aborted request to a timeout error', async () => {
  vi.useFakeTimers()
  vi.stubGlobal('fetch', vi.fn((_url: string, init?: RequestInit) => new Promise((_, reject) => init?.signal?.addEventListener('abort', () => reject(new DOMException('Aborted', 'AbortError'))))))
  const request = apiClient('/slow')
  const assertion = expect(request).rejects.toMatchObject({ response: { code: 'NETWORK_ERROR', message: 'The request timed out' } })
  await vi.advanceTimersByTimeAsync(12_000)
  await assertion
})
afterEach(() => { vi.useRealTimers(); vi.unstubAllGlobals() })
