import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { PropsWithChildren } from 'react'

export function AppProviders({ children, client = new QueryClient({ defaultOptions: { queries: { retry: 1 } } }) }: PropsWithChildren<{ client?: QueryClient }>) { return <QueryClientProvider client={client}>{children}</QueryClientProvider> }
