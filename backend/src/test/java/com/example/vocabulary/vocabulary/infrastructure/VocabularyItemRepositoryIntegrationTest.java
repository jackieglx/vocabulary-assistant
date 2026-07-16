package com.example.vocabulary.vocabulary.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import com.example.vocabulary.review.domain.ReviewRating;
import com.example.vocabulary.review.domain.ReviewRecord;
import com.example.vocabulary.review.domain.ReviewScheduler;
import com.example.vocabulary.review.domain.ReviewState;
import com.example.vocabulary.review.infrastructure.ReviewRecordRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.PostgreSQLContainer;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class VocabularyItemRepositoryIntegrationTest {
    @Container static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.5");
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    @Autowired VocabularyItemRepository repository;
    @Autowired ReviewRecordRepository reviewRecords;
    @Test void database_enforces_user_scoped_normalized_term_uniqueness() {
        Instant now = Instant.parse("2026-07-15T20:30:00Z");
        repository.saveAndFlush(new VocabularyItem(1, "unwind", "unwind", TermType.WORD, null, null, "放松", null, null, now));
        assertThatThrownBy(() -> repository.saveAndFlush(new VocabularyItem(1, "UNWIND", "unwind", TermType.WORD, null, null, "放松", null, null, now)))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test void migration_initializes_new_items_as_immediately_due_and_persists_review_history() {
        Instant now = Instant.parse("2026-07-16T12:00:00Z");
        VocabularyItem item = repository.saveAndFlush(new VocabularyItem(1, "recall", "recall", TermType.WORD, null, null, "å›žå¿†", null, null, now));
        assertThat(item.getReviewCount()).isZero();
        assertThat(item.getNextReviewAt()).isEqualTo(now);
        assertThat(item.getReviewStatus().name()).isEqualTo("NEW");
        assertThat(repository.findByUserIdAndNextReviewAtLessThanEqual(1, now, org.springframework.data.domain.Pageable.unpaged()).getContent()).extracting(VocabularyItem::getId).contains(item.getId());

        ReviewState previous = item.reviewState();
        var schedule = new ReviewScheduler().schedule(previous, ReviewRating.GOOD, now);
        item.applyReview(schedule);
        reviewRecords.saveAndFlush(new ReviewRecord(1, item, ReviewRating.GOOD, previous, schedule));

        assertThat(item.getReviewCount()).isEqualTo(1);
        assertThat(item.getCorrectCount()).isEqualTo(1);
        assertThat(reviewRecords.count()).isEqualTo(1);
        assertThat(reviewRecords.findAll().getFirst().getRating()).isEqualTo(ReviewRating.GOOD);
    }
}
