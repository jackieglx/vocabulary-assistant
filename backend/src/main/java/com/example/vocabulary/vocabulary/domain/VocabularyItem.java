package com.example.vocabulary.vocabulary.domain;

import com.example.vocabulary.vocabulary.application.UpsertVocabularyItemCommand;
import com.example.vocabulary.vocabulary.application.UpdateVocabularyItemCommand;
import com.example.vocabulary.review.domain.ReviewSchedule;
import com.example.vocabulary.review.domain.ReviewState;
import com.example.vocabulary.review.domain.ReviewStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "vocabulary_items")
public class VocabularyItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private long userId;
    @Column(nullable = false) private String term;
    @Column(name = "normalized_term", nullable = false) private String normalizedTerm;
    @Enumerated(EnumType.STRING) @Column(name = "term_type", nullable = false) private TermType termType;
    private String phonetic;
    @Column(name = "part_of_speech") private String partOfSpeech;
    @Column(name = "meaning_zh", nullable = false) private String meaningZh;
    @Column(name = "example_en") private String exampleEn;
    @Column(name = "example_zh") private String exampleZh;
    @Column(name = "query_count", nullable = false) private int queryCount;
    @Column(name = "first_queried_at", nullable = false) private Instant firstQueriedAt;
    @Column(name = "last_queried_at", nullable = false) private Instant lastQueriedAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "familiarity_level", nullable = false) private int familiarityLevel;
    @Column(name = "review_count", nullable = false) private int reviewCount;
    @Column(name = "correct_count", nullable = false) private int correctCount;
    @Column(name = "incorrect_count", nullable = false) private int incorrectCount;
    @Column(name = "consecutive_correct_count", nullable = false) private int consecutiveCorrectCount;
    @Column(name = "last_reviewed_at") private Instant lastReviewedAt;
    @Column(name = "next_review_at", nullable = false) private Instant nextReviewAt;
    @Enumerated(EnumType.STRING) @Column(name = "review_status", nullable = false) private ReviewStatus reviewStatus;

    protected VocabularyItem() { }

    public VocabularyItem(long userId, String term, String normalizedTerm, TermType termType,
                          String phonetic, String partOfSpeech, String meaningZh, String exampleEn,
                          String exampleZh, Instant now) {
        this.userId = userId; this.term = term; this.normalizedTerm = normalizedTerm; this.termType = termType;
        this.phonetic = phonetic; this.partOfSpeech = partOfSpeech; this.meaningZh = meaningZh;
        this.exampleEn = exampleEn; this.exampleZh = exampleZh; this.queryCount = 1;
        this.firstQueriedAt = now; this.lastQueriedAt = now; this.createdAt = now; this.updatedAt = now;
        this.familiarityLevel = 0; this.reviewCount = 0; this.correctCount = 0; this.incorrectCount = 0;
        this.consecutiveCorrectCount = 0; this.lastReviewedAt = null; this.nextReviewAt = now; this.reviewStatus = ReviewStatus.NEW;
    }

    public void recordQuery(UpsertVocabularyItemCommand command, Instant now) {
        if (termType != command.termType()) throw new IllegalArgumentException("term type cannot change for an existing item");
        if (command.phonetic() != null) phonetic = command.phonetic();
        if (command.partOfSpeech() != null) partOfSpeech = command.partOfSpeech();
        if (command.meaningZh() != null) meaningZh = command.meaningZh();
        if (command.exampleEn() != null) exampleEn = command.exampleEn();
        if (command.exampleZh() != null) exampleZh = command.exampleZh();
        queryCount++; lastQueriedAt = now; updatedAt = now;
    }

    public void update(UpdateVocabularyItemCommand command, Instant now) {
        if (command.phonetic() != null) phonetic = command.phonetic();
        if (command.partOfSpeech() != null) partOfSpeech = command.partOfSpeech();
        if (command.meaningZh() != null) meaningZh = command.meaningZh();
        if (command.exampleEn() != null) exampleEn = command.exampleEn();
        if (command.exampleZh() != null) exampleZh = command.exampleZh();
        updatedAt = now;
    }

    public ReviewState reviewState() {
        return new ReviewState(familiarityLevel, reviewCount, correctCount, incorrectCount, consecutiveCorrectCount, reviewStatus);
    }

    public void applyReview(ReviewSchedule schedule) {
        familiarityLevel = schedule.familiarityLevel(); reviewCount = schedule.reviewCount(); correctCount = schedule.correctCount();
        incorrectCount = schedule.incorrectCount(); consecutiveCorrectCount = schedule.consecutiveCorrectCount();
        reviewStatus = schedule.reviewStatus(); lastReviewedAt = schedule.reviewedAt(); nextReviewAt = schedule.nextReviewAt(); updatedAt = schedule.reviewedAt();
    }

    public Long getId() { return id; } public long getUserId() { return userId; } public String getTerm() { return term; }
    public String getNormalizedTerm() { return normalizedTerm; } public TermType getTermType() { return termType; }
    public String getPhonetic() { return phonetic; } public String getPartOfSpeech() { return partOfSpeech; }
    public String getMeaningZh() { return meaningZh; } public String getExampleEn() { return exampleEn; }
    public String getExampleZh() { return exampleZh; } public int getQueryCount() { return queryCount; }
    public Instant getFirstQueriedAt() { return firstQueriedAt; } public Instant getLastQueriedAt() { return lastQueriedAt; }
    public Instant getCreatedAt() { return createdAt; } public Instant getUpdatedAt() { return updatedAt; }
    public int getFamiliarityLevel() { return familiarityLevel; } public int getReviewCount() { return reviewCount; }
    public int getCorrectCount() { return correctCount; } public int getIncorrectCount() { return incorrectCount; }
    public int getConsecutiveCorrectCount() { return consecutiveCorrectCount; } public Instant getLastReviewedAt() { return lastReviewedAt; }
    public Instant getNextReviewAt() { return nextReviewAt; } public ReviewStatus getReviewStatus() { return reviewStatus; }
}
