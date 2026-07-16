package com.example.vocabulary.review.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.review.infrastructure.ReviewRecordRepository;
import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import com.example.vocabulary.vocabulary.infrastructure.VocabularyItemRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewApplicationServiceTest {
    @Mock VocabularyItemRepository vocabularyItems;
    @Mock ReviewRecordRepository reviewRecords;

    @Test void submit_updates_item_and_writes_exactly_one_history_record() {
        Instant now = Instant.parse("2026-07-16T12:00:00Z");
        VocabularyItem item = new VocabularyItem(1, "recall", "recall", TermType.WORD, null, null, "å›žå¿†", null, null, now);
        when(vocabularyItems.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(item));
        ReviewApplicationService service = new ReviewApplicationService(vocabularyItems, reviewRecords, Clock.fixed(now, ZoneOffset.UTC));

        ReviewSubmissionResult result = service.submit(1, ReviewRating.GOOD);

        assertThat(result.rating()).isEqualTo(ReviewRating.GOOD);
        assertThat(item.getReviewCount()).isEqualTo(1);
        assertThat(item.getCorrectCount()).isEqualTo(1);
        assertThat(item.getNextReviewAt()).isEqualTo(now.plusSeconds(86_400));
        verify(reviewRecords).save(any());
    }
}
