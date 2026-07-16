import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import { App } from './App'
import { AppProviders } from './providers'

test('renders the dashboard route', async () => { globalThis.fetch = async () => new Response(JSON.stringify({ content: [], page: 0, size: 1, totalElements: 0, totalPages: 0 }), { status: 200 }); render(<AppProviders><App /></AppProviders>); expect(await screen.findByRole('heading', { name: '词汇学习面板' })).toBeInTheDocument() })
