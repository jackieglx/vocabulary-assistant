package com.example.vocabulary.review.domain;

import java.time.Duration;
import java.time.Instant;

public final class ReviewScheduler {
    private static final Duration AGAIN_INTERVAL = Duration.ofMinutes(10);
    private static final Duration HARD_INTERVAL = Duration.ofDays(1);
    private static final long[] GOOD_DAYS = {1, 3, 7, 14, 30};
    private static final long[] EASY_DAYS = {3, 7, 14, 30, 60};

    public ReviewSchedule schedule(ReviewState state, ReviewRating rating, Instant now) {
        return switch (rating) {
            case AGAIN -> new ReviewSchedule(Math.max(0, state.familiarityLevel() - 1), state.reviewCount() + 1,
                state.correctCount(), state.incorrectCount() + 1, 0, ReviewStatus.LEARNING, now, now.plus(AGAIN_INTERVAL));
            case HARD -> correct(state, 1, HARD_INTERVAL, ReviewStatus.LEARNING, now);
            case GOOD -> good(state, now);
            case EASY -> easy(state, now);
        };
    }

    private ReviewSchedule good(ReviewState state, Instant now) {
        int consecutive = state.consecutiveCorrectCount() + 1;
        int familiarity = Math.min(5, state.familiarityLevel() + 1);
        ReviewStatus status = familiarity == 5 && consecutive >= 5 ? ReviewStatus.MASTERED
            : consecutive >= 3 ? ReviewStatus.REVIEWING : ReviewStatus.LEARNING;
        return correct(state, 1, Duration.ofDays(interval(GOOD_DAYS, consecutive)), status, now);
    }

    private ReviewSchedule easy(ReviewState state, Instant now) {
        int consecutive = state.consecutiveCorrectCount() + 1;
        int familiarity = Math.min(5, state.familiarityLevel() + 2);
        ReviewStatus status = familiarity == 5 && consecutive >= 4 ? ReviewStatus.MASTERED : ReviewStatus.REVIEWING;
        return correct(state, 2, Duration.ofDays(interval(EASY_DAYS, consecutive)), status, now);
    }

    private ReviewSchedule correct(ReviewState state, int familiarityIncrease, Duration interval,
                                   ReviewStatus status, Instant now) {
        return new ReviewSchedule(Math.min(5, state.familiarityLevel() + familiarityIncrease), state.reviewCount() + 1,
            state.correctCount() + 1, state.incorrectCount(), state.consecutiveCorrectCount() + 1, status, now, now.plus(interval));
    }

    private long interval(long[] days, int consecutive) { return days[Math.min(days.length, consecutive) - 1]; }
}
