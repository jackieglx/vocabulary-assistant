package com.example.vocabulary.review.domain;

public record ReviewState(int familiarityLevel, int reviewCount, int correctCount, int incorrectCount,
                          int consecutiveCorrectCount, ReviewStatus reviewStatus) { }
