package com.example.vocabulary.review.application;

import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.review.domain.ReviewRecord;
import com.example.vocabulary.review.domain.ReviewSchedule;
import com.example.vocabulary.review.domain.ReviewScheduler;
import com.example.vocabulary.review.domain.ReviewState;
import com.example.vocabulary.review.infrastructure.ReviewRecordRepository;
import com.example.vocabulary.vocabulary.application.PagedResult;
import com.example.vocabulary.vocabulary.application.VocabularyItemNotFoundException;
import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import com.example.vocabulary.vocabulary.infrastructure.VocabularyItemRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import com.example.vocabulary.review.domain.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewApplicationService {
    private static final long DEVELOPMENT_USER_ID = 1L;
    private final VocabularyItemRepository vocabularyItems;
    private final ReviewRecordRepository reviewRecords;
    private final ReviewScheduler scheduler;
    private final Clock clock;

    public ReviewApplicationService(VocabularyItemRepository vocabularyItems, ReviewRecordRepository reviewRecords, Clock clock) {
        this.vocabularyItems = vocabularyItems; this.reviewRecords = reviewRecords; this.clock = clock; this.scheduler = new ReviewScheduler();
    }

    @Transactional(readOnly = true)
    public PagedResult<DueReviewItem> due(Pageable pageable) {
        Page<VocabularyItem> page = vocabularyItems.findByUserIdAndNextReviewAtLessThanEqual(DEVELOPMENT_USER_ID, clock.instant(), pageable);
        return new PagedResult<>(page.getContent().stream().map(this::dueItem).toList(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public long dueCount() { return vocabularyItems.countByUserIdAndNextReviewAtLessThanEqual(DEVELOPMENT_USER_ID, clock.instant()); }

    @Transactional
    public ReviewSubmissionResult submit(long vocabularyItemId, ReviewRating rating) {
        VocabularyItem item = vocabularyItems.findByIdAndUserId(vocabularyItemId, DEVELOPMENT_USER_ID).orElseThrow(VocabularyItemNotFoundException::new);
        ReviewState previous = item.reviewState();
        ReviewSchedule schedule = scheduler.schedule(previous, rating, clock.instant());
        item.applyReview(schedule);
        reviewRecords.save(new ReviewRecord(DEVELOPMENT_USER_ID, item, rating, previous, schedule));
        return new ReviewSubmissionResult(vocabularyItemId, item.getTerm(), rating, previous, schedule);
    }

    @Transactional(readOnly = true)
    public PagedResult<ReviewHistoryItem> history(ReviewRating rating, Long vocabularyItemId, Pageable pageable) {
        Page<ReviewRecord> page = rating == null
            ? vocabularyItemId == null ? reviewRecords.findByUserId(DEVELOPMENT_USER_ID, pageable) : reviewRecords.findByUserIdAndVocabularyItem_Id(DEVELOPMENT_USER_ID, vocabularyItemId, pageable)
            : vocabularyItemId == null ? reviewRecords.findByUserIdAndRating(DEVELOPMENT_USER_ID, rating, pageable) : reviewRecords.findByUserIdAndRatingAndVocabularyItem_Id(DEVELOPMENT_USER_ID, rating, vocabularyItemId, pageable);
        return new PagedResult<>(page.getContent().stream().map(record -> new ReviewHistoryItem(record.getId(), record.getVocabularyItem().getId(), record.getVocabularyItem().getTerm(), record.getVocabularyItem().getTermType(), record.getRating(), record.getPreviousStatus(), record.getNewStatus(), record.getPreviousFamiliarityLevel(), record.getNewFamiliarityLevel(), record.getPreviousConsecutiveCorrectCount(), record.getNewConsecutiveCorrectCount(), record.getReviewedAt(), record.getNextReviewAt())).toList(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ReviewStats stats() {
        Instant now = clock.instant(); Instant start = now.atZone(ZoneOffset.UTC).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant(); Instant end = start.plusSeconds(86_400);
        long again = reviewed(ReviewRating.AGAIN, start, end), hard = reviewed(ReviewRating.HARD, start, end), good = reviewed(ReviewRating.GOOD, start, end), easy = reviewed(ReviewRating.EASY, start, end);
        return new ReviewStats(vocabularyItems.countByUserId(DEVELOPMENT_USER_ID), vocabularyItems.countByUserIdAndNextReviewAtLessThanEqual(DEVELOPMENT_USER_ID, now), vocabularyItems.countByUserIdAndReviewStatus(DEVELOPMENT_USER_ID, ReviewStatus.NEW), vocabularyItems.countByUserIdAndReviewStatus(DEVELOPMENT_USER_ID, ReviewStatus.LEARNING), vocabularyItems.countByUserIdAndReviewStatus(DEVELOPMENT_USER_ID, ReviewStatus.REVIEWING), vocabularyItems.countByUserIdAndReviewStatus(DEVELOPMENT_USER_ID, ReviewStatus.MASTERED), reviewRecords.countByUserIdAndReviewedAtGreaterThanEqualAndReviewedAtLessThan(DEVELOPMENT_USER_ID, start, end), again, hard, good, easy, hard + good + easy, again);
    }

    private long reviewed(ReviewRating rating, Instant start, Instant end) { return reviewRecords.countByUserIdAndRatingAndReviewedAtGreaterThanEqualAndReviewedAtLessThan(DEVELOPMENT_USER_ID, rating, start, end); }

    private DueReviewItem dueItem(VocabularyItem item) {
        return new DueReviewItem(item.getId(), item.getTerm(), item.getTermType(), item.getPhonetic(), item.getPartOfSpeech(),
            item.getMeaningZh(), item.getExampleEn(), item.getExampleZh(), item.getReviewStatus(), item.getFamiliarityLevel(),
            item.getReviewCount(), item.getCorrectCount(), item.getIncorrectCount(), item.getConsecutiveCorrectCount(), item.getLastReviewedAt(), item.getNextReviewAt());
    }
}
