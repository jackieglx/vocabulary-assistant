package com.example.vocabulary.review.domain;

import java.time.Instant;

public record ReviewSchedule(int familiarityLevel, int reviewCount, int correctCount, int incorrectCount,
                             int consecutiveCorrectCount, ReviewStatus reviewStatus, Instant reviewedAt,
                             Instant nextReviewAt) { }
