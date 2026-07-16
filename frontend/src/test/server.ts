import { http, HttpResponse } from 'msw'
import type { FieldError } from '../shared/api/ApiError'
import { setupServer } from 'msw/node'
import { handlers } from './handlers'

export const apiError = (status: number, code: string, message: string, fieldErrors: FieldError[] = []) => HttpResponse.json({ status, code, message, requestId: 'test-request-id', fieldErrors }, { status, headers: { 'X-Request-Id': 'header-request-id' } })
export const server = setupServer(...handlers)
export { http, HttpResponse }
