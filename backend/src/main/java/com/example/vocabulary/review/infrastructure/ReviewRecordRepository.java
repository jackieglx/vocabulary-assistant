package com.example.vocabulary.review.infrastructure;

import com.example.vocabulary.review.domain.ReviewRecord;
import com.example.vocabulary.review.domain.ReviewRating;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRecordRepository extends JpaRepository<ReviewRecord, Long> {
    long countByUserIdAndReviewedAtGreaterThanEqualAndReviewedAtLessThan(long userId, Instant start, Instant end);
    long countByUserIdAndRatingAndReviewedAtGreaterThanEqualAndReviewedAtLessThan(long userId, ReviewRating rating, Instant start, Instant end);
    Page<ReviewRecord> findByUserId(long userId, Pageable pageable);
    Page<ReviewRecord> findByUserIdAndRating(long userId, ReviewRating rating, Pageable pageable);
    Page<ReviewRecord> findByUserIdAndVocabularyItem_Id(long userId, long vocabularyItemId, Pageable pageable);
    Page<ReviewRecord> findByUserIdAndRatingAndVocabularyItem_Id(long userId, ReviewRating rating, long vocabularyItemId, Pageable pageable);
}
