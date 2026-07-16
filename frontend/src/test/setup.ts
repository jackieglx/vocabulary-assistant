import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterAll, afterEach, beforeAll } from 'vitest'
import { server } from './server'
const nativeFetch = globalThis.fetch

beforeAll(() => {
  server.listen({ onUnhandledRequest: 'error' })
  const interceptedFetch = globalThis.fetch
  // MSW's Node interceptor cannot consume jsdom's AbortSignal. Production keeps
  // timeout cancellation; component tests omit only this incompatible signal.
  globalThis.fetch = (input, init) => {
    const requestInit = { ...init }
    delete requestInit.signal
    return interceptedFetch(input, requestInit)
  }
})
afterEach(() => { cleanup(); server.resetHandlers() })
afterAll(() => { server.close(); globalThis.fetch = nativeFetch })
