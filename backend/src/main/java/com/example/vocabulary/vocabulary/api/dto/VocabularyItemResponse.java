package com.example.vocabulary.vocabulary.api.dto;

import com.example.vocabulary.vocabulary.application.VocabularyItemResult;
import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.review.domain.ReviewStatus;
import java.time.Instant;

public record VocabularyItemResponse(Long id, String term, String normalizedTerm, TermType termType,
                                     String phonetic, String partOfSpeech, String meaningZh, String exampleEn,
                                     String exampleZh, int queryCount, Instant firstQueriedAt,
                                     Instant lastQueriedAt, Instant createdAt, Instant updatedAt, boolean created, ReviewStatus reviewStatus,
                                     int familiarityLevel, int reviewCount, int correctCount, int incorrectCount, int consecutiveCorrectCount,
                                     Instant lastReviewedAt, Instant nextReviewAt) {
    public static VocabularyItemResponse from(VocabularyItemResult result) {
        return new VocabularyItemResponse(result.id(), result.term(), result.normalizedTerm(), result.termType(),
            result.phonetic(), result.partOfSpeech(), result.meaningZh(), result.exampleEn(), result.exampleZh(),
            result.queryCount(), result.firstQueriedAt(), result.lastQueriedAt(), result.createdAt(),
            result.updatedAt(), result.created(), result.reviewStatus(), result.familiarityLevel(), result.reviewCount(), result.correctCount(), result.incorrectCount(), result.consecutiveCorrectCount(), result.lastReviewedAt(), result.nextReviewAt());
    }
}
