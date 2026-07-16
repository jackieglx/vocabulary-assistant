package com.example.vocabulary.vocabulary.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import com.example.vocabulary.vocabulary.domain.VocabularyNormalizer;
import com.example.vocabulary.vocabulary.infrastructure.VocabularyItemRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

@ExtendWith(MockitoExtension.class)
class VocabularyApplicationServiceTest {
    @Mock VocabularyItemRepository repository;
    @Mock PlatformTransactionManager transactionManager;
    private final Clock clock = Clock.fixed(Instant.parse("2026-07-15T20:30:00Z"), ZoneOffset.UTC);

    @Test void creates_a_word_with_query_count_one() {
        when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        when(repository.findByUserIdAndNormalizedTerm(1L, "unwind")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        VocabularyApplicationService service = new VocabularyApplicationService(repository, new VocabularyNormalizer(), clock, transactionManager);
        VocabularyItemResult result = service.upsert(new UpsertVocabularyItemCommand(" Unwind ", TermType.WORD, null, "verb", "放松", null, null));
        assertThat(result.created()).isTrue(); assertThat(result.queryCount()).isEqualTo(1); assertThat(result.normalizedTerm()).isEqualTo("unwind");
    }

    @Test void duplicate_upsert_updates_the_counter_without_overwriting_null_fields() {
        when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        Instant firstLookup = Instant.parse("2026-07-01T00:00:00Z");
        VocabularyItem existing = new VocabularyItem(1L, "take it easy", "take it easy", TermType.PHRASE,
            "/teɪk/", "phrase", "放轻松", "Take it easy.", null, firstLookup);
        when(repository.findByUserIdAndNormalizedTerm(1L, "take it easy")).thenReturn(Optional.of(existing));
        VocabularyApplicationService service = new VocabularyApplicationService(repository, new VocabularyNormalizer(), clock, transactionManager);
        VocabularyItemResult result = service.upsert(new UpsertVocabularyItemCommand("Take It Easy?", TermType.PHRASE,
            null, null, "别紧张", null, null));
        assertThat(result.created()).isFalse();
        assertThat(result.queryCount()).isEqualTo(2);
        assertThat(result.firstQueriedAt()).isEqualTo(firstLookup);
        assertThat(result.lastQueriedAt()).isEqualTo(Instant.parse("2026-07-15T20:30:00Z"));
        assertThat(result.phonetic()).isEqualTo("/teɪk/");
        assertThat(result.meaningZh()).isEqualTo("别紧张");
    }
}
