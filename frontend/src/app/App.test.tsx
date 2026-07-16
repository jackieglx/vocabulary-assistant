import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import { App } from './App'
import { AppProviders } from './providers'

test('renders the dashboard route', async () => { render(<AppProviders><App /></AppProviders>); expect(await screen.findByRole('heading', { name: '词汇学习面板' })).toBeInTheDocument() })
