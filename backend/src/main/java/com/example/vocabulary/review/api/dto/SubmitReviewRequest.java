package com.example.vocabulary.review.api.dto;
import com.example.vocabulary.review.domain.ReviewRating;
import jakarta.validation.constraints.NotNull;
public record SubmitReviewRequest(@NotNull ReviewRating rating) { }
