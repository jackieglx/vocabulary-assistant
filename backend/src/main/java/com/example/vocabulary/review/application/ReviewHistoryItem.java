package com.example.vocabulary.review.application;

import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.review.domain.ReviewStatus;
import com.example.vocabulary.vocabulary.domain.TermType;
import java.time.Instant;

public record ReviewHistoryItem(long id, long vocabularyItemId, String term, TermType termType, ReviewRating rating,
                                ReviewStatus previousStatus, ReviewStatus newStatus, int previousFamiliarityLevel,
                                int newFamiliarityLevel, int previousConsecutiveCorrectCount, int newConsecutiveCorrectCount,
                                Instant reviewedAt, Instant nextReviewAt) { }
