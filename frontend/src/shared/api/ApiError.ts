export type FieldError = { field: string; message: string }
export type ApiErrorResponse = { timestamp?: string; status: number; code: string; message: string; path?: string; requestId?: string; fieldErrors?: FieldError[] }

export class ApiError extends Error {
  constructor(public readonly response: ApiErrorResponse) { super(response.message) }
}
