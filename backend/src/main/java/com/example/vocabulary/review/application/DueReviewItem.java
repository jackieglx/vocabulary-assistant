package com.example.vocabulary.review.application;

import com.example.vocabulary.review.domain.ReviewStatus;
import com.example.vocabulary.vocabulary.domain.TermType;
import java.time.Instant;

public record DueReviewItem(long id, String term, TermType termType, String phonetic, String partOfSpeech,
                            String meaningZh, String exampleEn, String exampleZh, ReviewStatus reviewStatus,
                            int familiarityLevel, int reviewCount, int correctCount, int incorrectCount, int consecutiveCorrectCount,
                            Instant lastReviewedAt, Instant nextReviewAt) { }
