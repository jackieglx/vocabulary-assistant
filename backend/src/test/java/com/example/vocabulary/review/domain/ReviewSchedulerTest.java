package com.example.vocabulary.review.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ReviewSchedulerTest {
    private final ReviewScheduler scheduler = new ReviewScheduler();
    private final Instant now = Instant.parse("2026-07-16T12:00:00Z");

    @Test void again_resets_progress_and_schedules_ten_minutes() {
        ReviewSchedule result = scheduler.schedule(new ReviewState(3, 4, 3, 1, 3, ReviewStatus.MASTERED), ReviewRating.AGAIN, now);
        assertThat(result.familiarityLevel()).isEqualTo(2); assertThat(result.reviewCount()).isEqualTo(5);
        assertThat(result.incorrectCount()).isEqualTo(2); assertThat(result.consecutiveCorrectCount()).isZero();
        assertThat(result.reviewStatus()).isEqualTo(ReviewStatus.LEARNING); assertThat(result.nextReviewAt()).isEqualTo(now.plusSeconds(600));
    }

    @Test void hard_increases_once_and_schedules_one_day() {
        ReviewSchedule result = scheduler.schedule(new ReviewState(0, 0, 0, 0, 0, ReviewStatus.NEW), ReviewRating.HARD, now);
        assertThat(result.familiarityLevel()).isEqualTo(1); assertThat(result.correctCount()).isEqualTo(1);
        assertThat(result.nextReviewAt()).isEqualTo(now.plusSeconds(86_400)); assertThat(result.reviewStatus()).isEqualTo(ReviewStatus.LEARNING);
    }

    @Test void good_uses_all_progression_intervals_and_statuses() {
        long[] days = {1, 3, 7, 14, 30};
        for (int previous = 0; previous < days.length; previous++) {
            ReviewSchedule result = scheduler.schedule(new ReviewState(4, previous, previous, 0, previous, ReviewStatus.LEARNING), ReviewRating.GOOD, now);
            assertThat(result.nextReviewAt()).isEqualTo(now.plusSeconds(days[previous] * 86_400));
        }
        assertThat(scheduler.schedule(new ReviewState(3, 2, 2, 0, 2, ReviewStatus.LEARNING), ReviewRating.GOOD, now).reviewStatus()).isEqualTo(ReviewStatus.REVIEWING);
        assertThat(scheduler.schedule(new ReviewState(4, 4, 4, 0, 4, ReviewStatus.REVIEWING), ReviewRating.GOOD, now).reviewStatus()).isEqualTo(ReviewStatus.MASTERED);
    }

    @Test void easy_caps_familiarity_and_reaches_mastered_after_four_correct() {
        long[] days = {3, 7, 14, 30, 60};
        for (int previous = 0; previous < days.length; previous++) {
            ReviewSchedule result = scheduler.schedule(new ReviewState(4, previous, previous, 0, previous, ReviewStatus.REVIEWING), ReviewRating.EASY, now);
            assertThat(result.nextReviewAt()).isEqualTo(now.plusSeconds(days[previous] * 86_400));
        }
        ReviewSchedule mastered = scheduler.schedule(new ReviewState(4, 3, 3, 0, 3, ReviewStatus.REVIEWING), ReviewRating.EASY, now);
        assertThat(mastered.familiarityLevel()).isEqualTo(5); assertThat(mastered.reviewStatus()).isEqualTo(ReviewStatus.MASTERED);
    }
}
