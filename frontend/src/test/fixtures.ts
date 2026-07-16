import type { DueReviewItem, ReviewHistoryItem, ReviewPage, ReviewStats, SubmitReviewResponse } from '../features/review/types'
import type { VocabularyItem, VocabularyPage } from '../features/vocabulary/types'

const timestamp = '2026-07-15T12:00:00Z'
const nextReviewAt = '2026-07-16T12:00:00Z'

export function page<T>(content: T[], overrides: Partial<ReviewPage<T>> = {}): ReviewPage<T> {
  return { content, page: 0, size: 20, totalElements: content.length, totalPages: content.length ? 1 : 0, ...overrides }
}

export const dueWord: DueReviewItem = { id: 11, term: 'unwind', termType: 'WORD', phonetic: '/ʌnˈwaɪnd/', partOfSpeech: 'verb', meaningZh: '放松', exampleEn: 'I need time to unwind.', exampleZh: '我需要时间放松。', reviewStatus: 'LEARNING', familiarityLevel: 2, reviewCount: 3, correctCount: 2, incorrectCount: 1, consecutiveCorrectCount: 1, lastReviewedAt: timestamp, nextReviewAt }
export const duePhrase: DueReviewItem = { ...dueWord, id: 12, term: 'take it easy', termType: 'PHRASE', phonetic: null, meaningZh: '放轻松', reviewStatus: 'REVIEWING', familiarityLevel: 3, consecutiveCorrectCount: 2 }
export const emptyDuePage = page<DueReviewItem>([])
export const duePage = page([dueWord], { size: 1, totalElements: 1, totalPages: 1 })

export const goodSubmission: SubmitReviewResponse = { vocabularyItemId: dueWord.id, term: dueWord.term, rating: 'GOOD', previousStatus: 'LEARNING', newStatus: 'REVIEWING', previousFamiliarityLevel: 2, newFamiliarityLevel: 3, reviewCount: 4, correctCount: 3, incorrectCount: 1, consecutiveCorrectCount: 2, lastReviewedAt: timestamp, nextReviewAt }
export const againSubmission: SubmitReviewResponse = { ...goodSubmission, rating: 'AGAIN', newStatus: 'LEARNING', newFamiliarityLevel: 1, correctCount: 2, incorrectCount: 2, consecutiveCorrectCount: 0 }

export const reviewStats: ReviewStats = { totalVocabulary: 12, dueNow: 4, newCount: 3, learningCount: 2, reviewingCount: 5, masteredCount: 2, reviewedToday: 6, againToday: 1, hardToday: 1, goodToday: 3, easyToday: 1, correctToday: 5, incorrectToday: 1 }
export const historyItem: ReviewHistoryItem = { id: 101, vocabularyItemId: dueWord.id, term: dueWord.term, termType: 'WORD', rating: 'GOOD', previousStatus: 'LEARNING', newStatus: 'REVIEWING', previousFamiliarityLevel: 2, newFamiliarityLevel: 3, previousConsecutiveCorrectCount: 1, newConsecutiveCorrectCount: 2, reviewedAt: timestamp, nextReviewAt }
export const historyPage = page([historyItem])

export const vocabularyDetail: VocabularyItem = { id: dueWord.id, term: dueWord.term, normalizedTerm: dueWord.term, termType: 'WORD', phonetic: dueWord.phonetic, partOfSpeech: dueWord.partOfSpeech, meaningZh: dueWord.meaningZh, exampleEn: dueWord.exampleEn, exampleZh: dueWord.exampleZh, queryCount: 1, firstQueriedAt: timestamp, lastQueriedAt: timestamp, createdAt: timestamp, updatedAt: timestamp, created: true, reviewStatus: 'NEW', familiarityLevel: 0, reviewCount: 0, correctCount: 0, incorrectCount: 0, consecutiveCorrectCount: 0, lastReviewedAt: null, nextReviewAt }
export const vocabularyPage: VocabularyPage = { content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 }
