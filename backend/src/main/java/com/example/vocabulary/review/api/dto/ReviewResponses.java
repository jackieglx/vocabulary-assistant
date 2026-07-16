package com.example.vocabulary.review.api.dto;
import com.example.vocabulary.review.application.DueReviewItem;
import com.example.vocabulary.review.application.ReviewHistoryItem;
import com.example.vocabulary.review.application.ReviewStats;
import com.example.vocabulary.review.application.ReviewSubmissionResult;
import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.review.domain.ReviewStatus;
import com.example.vocabulary.vocabulary.domain.TermType;
import java.time.Instant;
import java.util.List;
public final class ReviewResponses {
 private ReviewResponses() { }
 public record Page<T>(List<T> content, int page, int size, long totalElements, int totalPages) { }
 public record Count(long count) { }
 public static Due due(DueReviewItem x) { return new Due(x.id(),x.term(),x.termType(),x.phonetic(),x.partOfSpeech(),x.meaningZh(),x.exampleEn(),x.exampleZh(),x.reviewStatus(),x.familiarityLevel(),x.reviewCount(),x.correctCount(),x.incorrectCount(),x.consecutiveCorrectCount(),x.lastReviewedAt(),x.nextReviewAt()); }
 public static History history(ReviewHistoryItem x) { return new History(x.id(),x.vocabularyItemId(),x.term(),x.termType(),x.rating(),x.previousStatus(),x.newStatus(),x.previousFamiliarityLevel(),x.newFamiliarityLevel(),x.previousConsecutiveCorrectCount(),x.newConsecutiveCorrectCount(),x.reviewedAt(),x.nextReviewAt()); }
 public static Submission submission(ReviewSubmissionResult x) { var s=x.schedule(); var p=x.previous(); return new Submission(x.vocabularyItemId(),x.term(),x.rating(),p.reviewStatus(),s.reviewStatus(),p.familiarityLevel(),s.familiarityLevel(),s.reviewCount(),s.correctCount(),s.incorrectCount(),s.consecutiveCorrectCount(),s.reviewedAt(),s.nextReviewAt()); }
 public static Stats stats(ReviewStats x) { return new Stats(x.totalVocabulary(),x.dueNow(),x.newCount(),x.learningCount(),x.reviewingCount(),x.masteredCount(),x.reviewedToday(),x.againToday(),x.hardToday(),x.goodToday(),x.easyToday(),x.correctToday(),x.incorrectToday()); }
 public record Due(long id,String term,TermType termType,String phonetic,String partOfSpeech,String meaningZh,String exampleEn,String exampleZh,ReviewStatus reviewStatus,int familiarityLevel,int reviewCount,int correctCount,int incorrectCount,int consecutiveCorrectCount,Instant lastReviewedAt,Instant nextReviewAt) { }
 public record History(long id,long vocabularyItemId,String term,TermType termType,ReviewRating rating,ReviewStatus previousStatus,ReviewStatus newStatus,int previousFamiliarityLevel,int newFamiliarityLevel,int previousConsecutiveCorrectCount,int newConsecutiveCorrectCount,Instant reviewedAt,Instant nextReviewAt) { }
 public record Submission(long vocabularyItemId,String term,ReviewRating rating,ReviewStatus previousStatus,ReviewStatus newStatus,int previousFamiliarityLevel,int newFamiliarityLevel,int reviewCount,int correctCount,int incorrectCount,int consecutiveCorrectCount,Instant lastReviewedAt,Instant nextReviewAt) { }
 public record Stats(long totalVocabulary,long dueNow,long newCount,long learningCount,long reviewingCount,long masteredCount,long reviewedToday,long againToday,long hardToday,long goodToday,long easyToday,long correctToday,long incorrectToday) { }
}
