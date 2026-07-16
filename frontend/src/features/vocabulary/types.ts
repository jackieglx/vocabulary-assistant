export type TermType = 'WORD' | 'PHRASE'
export type VocabularyItem = { id: number; term: string; normalizedTerm: string; termType: TermType; phonetic: string | null; partOfSpeech: string | null; meaningZh: string; exampleEn: string | null; exampleZh: string | null; queryCount: number; firstQueriedAt: string; lastQueriedAt: string; createdAt: string; updatedAt: string; created: boolean }
export type VocabularyListItem = VocabularyItem
export type VocabularyPage = { content: VocabularyListItem[]; page: number; size: number; totalElements: number; totalPages: number }
export type CreateVocabularyRequest = { term: string; termType: TermType; phonetic: string | null; partOfSpeech: string | null; meaningZh: string; exampleEn: string | null; exampleZh: string | null }
export type UpdateVocabularyRequest = Omit<CreateVocabularyRequest, 'term' | 'termType'>
export type VocabularyFilters = { keyword?: string; termType?: TermType; page: number; size: number; sort: string }
