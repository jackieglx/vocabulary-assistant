package com.example.vocabulary.review.application;

import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.review.domain.ReviewSchedule;
import com.example.vocabulary.review.domain.ReviewState;

public record ReviewSubmissionResult(long vocabularyItemId, String term, ReviewRating rating, ReviewState previous, ReviewSchedule schedule) { }
