package com.example.vocabulary.mcp;

import static com.example.vocabulary.mcp.dto.McpVocabularyDtos.*;

import com.example.vocabulary.vocabulary.application.PagedResult;
import com.example.vocabulary.vocabulary.application.UpsertVocabularyItemCommand;
import com.example.vocabulary.vocabulary.application.VocabularyApplicationService;
import com.example.vocabulary.vocabulary.application.VocabularyItemConflictException;
import com.example.vocabulary.vocabulary.application.VocabularyItemNotFoundException;
import com.example.vocabulary.vocabulary.application.VocabularyItemResult;
import com.example.vocabulary.vocabulary.domain.TermType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class VocabularyMcpTools {
    private final VocabularyApplicationService service;
    private final Validator validator;

    public VocabularyMcpTools(VocabularyApplicationService service, Validator validator) {
        this.service = service;
        this.validator = validator;
    }

    @McpTool(name = "upsert_vocabulary_item", description = "Record an explicitly queried English vocabulary item. Use WORD for a single word and PHRASE for fixed collocations, phrasal verbs, idioms, or full phrases. If a target word is queried inside a sentence, save the target word as term and the sentence as exampleEn. Do not split a phrase into individual words. Repeated calls record another query and increment queryCount.")
    public Result upsertVocabularyItem(UpsertRequest request) {
        Result invalid = validate(request); if (invalid != null) return invalid;
        TermType termType = parseTermType(request.termType()); if (termType == null) return invalidTermType();
        try {
            return Result.item(Item.from(service.upsert(new UpsertVocabularyItemCommand(request.term(), termType,
                request.phonetic(), request.partOfSpeech(), request.meaningZh(), request.exampleEn(), request.exampleZh()))));
        } catch (VocabularyItemConflictException exception) { return error("VOCABULARY_ITEM_CONFLICT", exception.getMessage()); }
        catch (RuntimeException exception) { return error("INTERNAL_ERROR", "The vocabulary item could not be recorded"); }
    }

    @McpTool(name = "get_vocabulary_item", description = "Read an existing vocabulary item by its term. This is read-only and does not increment queryCount or update lastQueriedAt.")
    public Result getVocabularyItem(GetRequest request) {
        Result invalid = validate(request); if (invalid != null) return invalid;
        try { return Result.item(Item.from(service.getByTerm(request.term()))); }
        catch (VocabularyItemNotFoundException exception) { return error("VOCABULARY_ITEM_NOT_FOUND", exception.getMessage()); }
        catch (RuntimeException exception) { return error("INTERNAL_ERROR", "The vocabulary item could not be read"); }
    }

    @McpTool(name = "search_vocabulary_items", description = "Search saved vocabulary without recording a query. Filter by optional WORD or PHRASE, use zero-based page and size from 1 to 100, and sort by lastQueriedAt, createdAt, or term with an optional asc or desc direction.")
    public Result searchVocabularyItems(SearchRequest request) {
        Result invalid = validate(request); if (invalid != null) return invalid;
        TermType termType = request.termType() == null || request.termType().isBlank() ? null : parseTermType(request.termType());
        if (request.termType() != null && !request.termType().isBlank() && termType == null) return invalidTermType();
        Sort sort;
        try { sort = parseSort(request.sort()); } catch (IllegalArgumentException exception) { return error("VALIDATION_ERROR", exception.getMessage()); }
        int page = request.page() == null ? 0 : request.page();
        int size = request.size() == null ? 20 : request.size();
        PagedResult<VocabularyItemResult> result = service.search(request.keyword(), termType, PageRequest.of(page, size, sort));
        return Result.page(Page.from(result));
    }

    @McpTool(name = "list_recent_vocabulary_items", description = "List the most recently queried vocabulary items ordered by lastQueriedAt descending. This is read-only and does not change queryCount.")
    public Result listRecentVocabularyItems(@McpToolParam(required = false, description = "Optional recent-list request; omit it to use the default limit of 20") RecentRequest request) {
        if (request == null) request = new RecentRequest(null);
        Result invalid = validate(request); if (invalid != null) return invalid;
        int limit = request.limit() == null ? 20 : request.limit();
        return Result.page(Page.from(service.recent(limit)));
    }

    @McpTool(name = "delete_vocabulary_item", description = "Destructively and permanently delete one vocabulary item by term. Use this tool only when the user explicitly requests deletion.")
    public Result deleteVocabularyItem(DeleteRequest request) {
        Result invalid = validate(request); if (invalid != null) return invalid;
        try {
            VocabularyItemResult item = service.getByTerm(request.term());
            service.delete(item.id());
            return Result.deletion(new Deletion(item.term(), true));
        } catch (VocabularyItemNotFoundException exception) { return error("VOCABULARY_ITEM_NOT_FOUND", exception.getMessage()); }
        catch (RuntimeException exception) { return error("INTERNAL_ERROR", "The vocabulary item could not be deleted"); }
    }

    private <T> Result validate(T request) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        if (violations.isEmpty()) return null;
        return Result.error("VALIDATION_ERROR", "Tool input validation failed", violations.stream()
            .map(violation -> new FieldError(violation.getPropertyPath().toString(), violation.getMessage())).toList());
    }
    private TermType parseTermType(String value) {
        try { return TermType.valueOf(value.trim().toUpperCase(Locale.ROOT)); } catch (IllegalArgumentException exception) { return null; }
    }
    private Result invalidTermType() { return error("INVALID_TERM_TYPE", "termType must be WORD or PHRASE"); }
    private Sort parseSort(String value) {
        String raw = value == null || value.isBlank() ? "lastQueriedAt,desc" : value;
        String[] parts = raw.split(",", -1);
        if (parts.length > 2 || !(parts[0].equals("lastQueriedAt") || parts[0].equals("createdAt") || parts[0].equals("term"))) throw new IllegalArgumentException("sort must use lastQueriedAt, createdAt, or term");
        Sort.Direction direction = parts.length == 2 ? Sort.Direction.fromString(parts[1]) : Sort.Direction.ASC;
        return Sort.by(direction, parts[0]);
    }
    private Result error(String code, String message) { return Result.error(code, message, List.of()); }
}
