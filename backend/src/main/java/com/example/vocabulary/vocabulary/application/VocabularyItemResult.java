package com.example.vocabulary.vocabulary.application;

import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.review.domain.ReviewStatus;
import java.time.Instant;

public record VocabularyItemResult(Long id, String term, String normalizedTerm, TermType termType,
                                   String phonetic, String partOfSpeech, String meaningZh, String exampleEn,
                                   String exampleZh, int queryCount, Instant firstQueriedAt,
                                   Instant lastQueriedAt, Instant createdAt, Instant updatedAt, boolean created,
                                   ReviewStatus reviewStatus, int familiarityLevel, int reviewCount, int correctCount,
                                   int incorrectCount, int consecutiveCorrectCount, Instant lastReviewedAt, Instant nextReviewAt) {
    public VocabularyItemResult(Long id, String term, String normalizedTerm, TermType termType,
                                String phonetic, String partOfSpeech, String meaningZh, String exampleEn,
                                String exampleZh, int queryCount, Instant firstQueriedAt, Instant lastQueriedAt,
                                Instant createdAt, Instant updatedAt, boolean created) {
        this(id, term, normalizedTerm, termType, phonetic, partOfSpeech, meaningZh, exampleEn, exampleZh,
            queryCount, firstQueriedAt, lastQueriedAt, createdAt, updatedAt, created, ReviewStatus.NEW,
            0, 0, 0, 0, 0, null, createdAt);
    }
}
