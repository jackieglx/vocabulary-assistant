package com.example.vocabulary.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.vocabulary.mcp.dto.McpVocabularyDtos;
import com.example.vocabulary.vocabulary.application.PagedResult;
import com.example.vocabulary.vocabulary.application.VocabularyApplicationService;
import com.example.vocabulary.vocabulary.application.VocabularyItemConflictException;
import com.example.vocabulary.vocabulary.application.VocabularyItemNotFoundException;
import com.example.vocabulary.vocabulary.application.VocabularyItemResult;
import com.example.vocabulary.vocabulary.domain.TermType;
import jakarta.validation.Validation;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VocabularyMcpToolsTest {
    private static jakarta.validation.ValidatorFactory validatorFactory;
    @Mock VocabularyApplicationService service;
    @BeforeAll static void setupValidator() { validatorFactory = Validation.buildDefaultValidatorFactory(); }
    @AfterAll static void closeValidator() { validatorFactory.close(); }

    @Test void upsert_returns_structured_item_from_the_application_service() {
        when(service.upsert(any())).thenReturn(item(1L, "unwind", TermType.WORD, 1, true));
        McpVocabularyDtos.Result result = tools().upsertVocabularyItem(new McpVocabularyDtos.UpsertRequest("unwind", "WORD", null, "verb", "放松", null, null));
        assertThat(result.success()).isTrue(); assertThat(result.item().created()).isTrue(); assertThat(result.item().queryCount()).isEqualTo(1);
        verify(service).upsert(any());
    }

    @Test void invalid_term_type_returns_stable_error() {
        McpVocabularyDtos.Result result = tools().upsertVocabularyItem(new McpVocabularyDtos.UpsertRequest("unwind", "INVALID", null, null, "放松", null, null));
        assertThat(result.success()).isFalse(); assertThat(result.error().code()).isEqualTo("INVALID_TERM_TYPE");
    }

    @Test void validation_and_conflict_errors_are_structured() {
        McpVocabularyDtos.Result invalid = tools().upsertVocabularyItem(new McpVocabularyDtos.UpsertRequest(" ", "WORD", null, null, "", null, null));
        when(service.upsert(any())).thenThrow(new VocabularyItemConflictException("different term type"));
        McpVocabularyDtos.Result conflict = tools().upsertVocabularyItem(new McpVocabularyDtos.UpsertRequest("unwind", "WORD", null, null, "放松", null, null));
        assertThat(invalid.success()).isFalse(); assertThat(invalid.error().code()).isEqualTo("VALIDATION_ERROR");
        assertThat(conflict.success()).isFalse(); assertThat(conflict.error().code()).isEqualTo("VOCABULARY_ITEM_CONFLICT");
    }

    @Test void get_is_read_only_and_not_found_is_structured() {
        when(service.getByTerm("missing")).thenThrow(new VocabularyItemNotFoundException());
        McpVocabularyDtos.Result result = tools().getVocabularyItem(new McpVocabularyDtos.GetRequest("missing"));
        assertThat(result.success()).isFalse(); assertThat(result.error().code()).isEqualTo("VOCABULARY_ITEM_NOT_FOUND");
        verify(service).getByTerm("missing");
    }

    @Test void recent_uses_default_limit_and_returns_a_page() {
        when(service.recent(20)).thenReturn(new PagedResult<>(List.of(item(1L, "unwind", TermType.WORD, 2, false)), 0, 20, 1, 1));
        McpVocabularyDtos.Result result = tools().listRecentVocabularyItems(null);
        assertThat(result.success()).isTrue(); assertThat(result.page().items()).hasSize(1); assertThat(result.page().items().getFirst().queryCount()).isEqualTo(2);
        verify(service).recent(20);
    }

    @Test void delete_reads_the_item_through_the_service_then_deletes_it() {
        when(service.getByTerm("unwind")).thenReturn(item(1L, "unwind", TermType.WORD, 2, false));
        McpVocabularyDtos.Result result = tools().deleteVocabularyItem(new McpVocabularyDtos.DeleteRequest("unwind"));
        assertThat(result.success()).isTrue(); assertThat(result.deletion().deleted()).isTrue();
        verify(service).getByTerm("unwind"); verify(service).delete(1L);
    }

    private VocabularyMcpTools tools() { return new VocabularyMcpTools(service, validatorFactory.getValidator()); }
    private static VocabularyItemResult item(Long id, String term, TermType type, int queryCount, boolean created) {
        Instant now = Instant.parse("2026-07-15T20:30:00Z");
        return new VocabularyItemResult(id, term, term, type, null, null, "meaning", null, null, queryCount, now, now, now, now, created);
    }
}
