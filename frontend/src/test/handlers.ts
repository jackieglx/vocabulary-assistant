import { http, HttpResponse } from 'msw'
import { againSubmission, duePage, goodSubmission, historyPage, reviewStats, vocabularyDetail, vocabularyPage } from './fixtures'

export const handlers = [
  http.get('*/api/reviews/due', () => HttpResponse.json(duePage)),
  http.get('*/api/reviews/due/count', () => HttpResponse.json({ count: duePage.totalElements })),
  http.post('*/api/reviews/:id', async ({ request }) => {
    const body = await request.json() as { rating: string }
    return HttpResponse.json(body.rating === 'AGAIN' ? againSubmission : goodSubmission)
  }),
  http.get('*/api/reviews/stats', () => HttpResponse.json(reviewStats)),
  http.get('*/api/reviews/history', () => HttpResponse.json(historyPage)),
  http.get('*/api/vocabulary-items/:id', () => HttpResponse.json(vocabularyDetail)),
  http.get('*/api/vocabulary-items', () => HttpResponse.json(vocabularyPage)),
]
