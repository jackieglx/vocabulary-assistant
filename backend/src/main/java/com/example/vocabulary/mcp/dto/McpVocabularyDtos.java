package com.example.vocabulary.mcp.dto;

import com.example.vocabulary.vocabulary.application.PagedResult;
import com.example.vocabulary.vocabulary.application.VocabularyItemResult;
import com.example.vocabulary.vocabulary.domain.TermType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class McpVocabularyDtos {
    private McpVocabularyDtos() { }

    public record UpsertRequest(
        @NotBlank @Size(max = 255) String term,
        @NotBlank String termType,
        @Size(max = 255) String phonetic,
        @Size(max = 100) String partOfSpeech,
        @NotBlank String meaningZh,
        String exampleEn,
        String exampleZh
    ) { }

    public record GetRequest(@NotBlank @Size(max = 255) String term) { }
    public record DeleteRequest(@NotBlank @Size(max = 255) String term) { }
    public record SearchRequest(String keyword, String termType, @Min(0) Integer page, @Min(1) @Max(100) Integer size, String sort) { }
    public record RecentRequest(@Min(1) @Max(100) Integer limit) { }

    public record Item(Long id, String term, String normalizedTerm, TermType termType, String phonetic,
                       String partOfSpeech, String meaningZh, String exampleEn, String exampleZh,
                       int queryCount, boolean created, Instant firstQueriedAt, Instant lastQueriedAt,
                       Instant createdAt, Instant updatedAt) {
        public static Item from(VocabularyItemResult value) {
            return new Item(value.id(), value.term(), value.normalizedTerm(), value.termType(), value.phonetic(),
                value.partOfSpeech(), value.meaningZh(), value.exampleEn(), value.exampleZh(), value.queryCount(),
                value.created(), value.firstQueriedAt(), value.lastQueriedAt(), value.createdAt(), value.updatedAt());
        }
    }

    public record Page(List<Item> items, int page, int size, long totalElements, int totalPages) {
        public static Page from(PagedResult<VocabularyItemResult> value) {
            return new Page(value.content().stream().map(Item::from).toList(), value.page(), value.size(),
                value.totalElements(), value.totalPages());
        }
    }

    public record Deletion(String term, boolean deleted) { }
    public record FieldError(String field, String message) { }
    public record Error(String code, String message, List<FieldError> fieldErrors) { }
    public record Result(boolean success, Item item, Page page, Deletion deletion, Error error) {
        public static Result item(Item item) { return new Result(true, item, null, null, null); }
        public static Result page(Page page) { return new Result(true, null, page, null, null); }
        public static Result deletion(Deletion deletion) { return new Result(true, null, null, deletion, null); }
        public static Result error(String code, String message, List<FieldError> fieldErrors) {
            return new Result(false, null, null, null, new Error(code, message, fieldErrors));
        }
    }
}
