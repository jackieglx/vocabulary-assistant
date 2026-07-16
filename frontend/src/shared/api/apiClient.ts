import { ApiError, type ApiErrorResponse } from './ApiError'

const baseUrl = (import.meta.env.VITE_API_BASE_URL ?? '/api').replace(/\/$/, '')

export async function apiClient<T>(path: string, init: RequestInit = {}): Promise<T> {
  const controller = new AbortController()
  const timeout = globalThis.setTimeout(() => controller.abort(), 12_000)
  const requestId = crypto.randomUUID()
  try {
    const target = `${baseUrl}${path}`
    const origin = globalThis.location?.origin ?? 'http://localhost'
    const response = await globalThis.fetch(baseUrl.startsWith('http') ? target : new URL(target, origin).toString(), {
      ...init,
      signal: init.signal ?? controller.signal,
      credentials: 'same-origin',
      headers: { Accept: 'application/json', 'X-Request-Id': requestId, ...(init.body ? { 'Content-Type': 'application/json' } : {}), ...init.headers },
    })
    if (response.status === 204) return undefined as T
    const body = await response.json().catch(() => null)
    if (!response.ok) {
      const fallback: ApiErrorResponse = { status: response.status, code: 'INTERNAL_ERROR', message: response.statusText || 'Request failed', requestId: response.headers.get('X-Request-Id') ?? undefined }
      throw new ApiError((body && typeof body === 'object' ? body : fallback) as ApiErrorResponse)
    }
    return body as T
  } catch (error) {
    if (error instanceof ApiError) throw error
    throw new ApiError({ status: 0, code: 'NETWORK_ERROR', message: error instanceof DOMException && error.name === 'AbortError' ? 'The request timed out' : 'Network request failed', requestId })
  } finally { globalThis.clearTimeout(timeout) }
}
