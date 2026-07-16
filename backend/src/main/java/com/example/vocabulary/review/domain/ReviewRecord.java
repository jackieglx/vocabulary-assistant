package com.example.vocabulary.review.domain;

import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "review_records")
public class ReviewRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "user_id", nullable = false) private long userId;
    @ManyToOne(optional = false) @JoinColumn(name = "vocabulary_item_id", nullable = false) private VocabularyItem vocabularyItem;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ReviewRating rating;
    @Enumerated(EnumType.STRING) @Column(name = "previous_status", nullable = false) private ReviewStatus previousStatus;
    @Enumerated(EnumType.STRING) @Column(name = "new_status", nullable = false) private ReviewStatus newStatus;
    @Column(name = "previous_familiarity_level", nullable = false) private int previousFamiliarityLevel;
    @Column(name = "new_familiarity_level", nullable = false) private int newFamiliarityLevel;
    @Column(name = "previous_consecutive_correct_count", nullable = false) private int previousConsecutiveCorrectCount;
    @Column(name = "new_consecutive_correct_count", nullable = false) private int newConsecutiveCorrectCount;
    @Column(name = "reviewed_at", nullable = false) private Instant reviewedAt;
    @Column(name = "next_review_at", nullable = false) private Instant nextReviewAt;

    protected ReviewRecord() { }
    public ReviewRecord(long userId, VocabularyItem item, ReviewRating rating, ReviewState previous, ReviewSchedule next) {
        this.userId = userId; this.vocabularyItem = item; this.rating = rating; this.previousStatus = previous.reviewStatus();
        this.newStatus = next.reviewStatus(); this.previousFamiliarityLevel = previous.familiarityLevel();
        this.newFamiliarityLevel = next.familiarityLevel(); this.previousConsecutiveCorrectCount = previous.consecutiveCorrectCount();
        this.newConsecutiveCorrectCount = next.consecutiveCorrectCount(); this.reviewedAt = next.reviewedAt(); this.nextReviewAt = next.nextReviewAt();
    }
    public Long getId() { return id; } public ReviewRating getRating() { return rating; }
    public ReviewStatus getPreviousStatus() { return previousStatus; } public ReviewStatus getNewStatus() { return newStatus; }
    public Instant getReviewedAt() { return reviewedAt; } public Instant getNextReviewAt() { return nextReviewAt; }
    public VocabularyItem getVocabularyItem() { return vocabularyItem; }
    public int getPreviousFamiliarityLevel() { return previousFamiliarityLevel; } public int getNewFamiliarityLevel() { return newFamiliarityLevel; }
    public int getPreviousConsecutiveCorrectCount() { return previousConsecutiveCorrectCount; } public int getNewConsecutiveCorrectCount() { return newConsecutiveCorrectCount; }
}
