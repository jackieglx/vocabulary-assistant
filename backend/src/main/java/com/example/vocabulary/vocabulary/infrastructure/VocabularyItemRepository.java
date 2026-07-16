package com.example.vocabulary.vocabulary.infrastructure;

import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import com.example.vocabulary.review.domain.ReviewStatus;
import java.util.Optional;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VocabularyItemRepository extends JpaRepository<VocabularyItem, Long> {
    Optional<VocabularyItem> findByIdAndUserId(Long id, long userId);
    Optional<VocabularyItem> findByUserIdAndNormalizedTerm(long userId, String normalizedTerm);
    Page<VocabularyItem> findByUserId(long userId, Pageable pageable);
    Page<VocabularyItem> findByUserIdAndTermType(long userId, TermType termType, Pageable pageable);
    Page<VocabularyItem> findByUserIdAndNextReviewAtLessThanEqual(long userId, Instant now, Pageable pageable);
    long countByUserIdAndNextReviewAtLessThanEqual(long userId, Instant now);
    long countByUserId(long userId);
    long countByUserIdAndReviewStatus(long userId, ReviewStatus reviewStatus);

    @Query("select item from VocabularyItem item where item.userId = :userId "
        + "and lower(item.term) like lower(concat('%', :keyword, '%'))")
    Page<VocabularyItem> searchByKeyword(@Param("userId") long userId, @Param("keyword") String keyword,
                                         Pageable pageable);

    @Query("select item from VocabularyItem item where item.userId = :userId "
        + "and item.termType = :termType "
        + "and lower(item.term) like lower(concat('%', :keyword, '%'))")
    Page<VocabularyItem> searchByKeywordAndTermType(@Param("userId") long userId, @Param("keyword") String keyword,
                                                    @Param("termType") TermType termType, Pageable pageable);
}
