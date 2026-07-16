package com.example.vocabulary.vocabulary.api;

import com.example.vocabulary.vocabulary.api.dto.PagedVocabularyItemResponse;
import com.example.vocabulary.vocabulary.api.dto.UpdateVocabularyItemRequest;
import com.example.vocabulary.vocabulary.api.dto.UpsertVocabularyItemRequest;
import com.example.vocabulary.vocabulary.api.dto.VocabularyItemResponse;
import com.example.vocabulary.vocabulary.application.PagedResult;
import com.example.vocabulary.vocabulary.application.UpdateVocabularyItemCommand;
import com.example.vocabulary.vocabulary.application.UpsertVocabularyItemCommand;
import com.example.vocabulary.vocabulary.application.VocabularyApplicationService;
import com.example.vocabulary.vocabulary.application.VocabularyItemResult;
import com.example.vocabulary.vocabulary.domain.TermType;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vocabulary-items")
public class VocabularyController {
    private final VocabularyApplicationService service;
    public VocabularyController(VocabularyApplicationService service) { this.service = service; }

    @PostMapping
    ResponseEntity<VocabularyItemResponse> upsert(@Valid @RequestBody UpsertVocabularyItemRequest request) {
        VocabularyItemResult result = service.upsert(new UpsertVocabularyItemCommand(request.term(), request.termType(),
            request.phonetic(), request.partOfSpeech(), request.meaningZh(), request.exampleEn(), request.exampleZh()));
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(VocabularyItemResponse.from(result));
    }

    @GetMapping("/{id}")
    VocabularyItemResponse get(@PathVariable long id) { return VocabularyItemResponse.from(service.getById(id)); }

    @GetMapping("/by-term")
    VocabularyItemResponse getByTerm(@RequestParam String term) { return VocabularyItemResponse.from(service.getByTerm(term)); }

    @GetMapping
    PagedVocabularyItemResponse list(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) TermType termType,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size,
                                     @RequestParam(defaultValue = "lastQueriedAt,desc") String sort) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("invalid pagination");
        String[] sortParts = sort.split(",", -1);
        String property = sortParts[0];
        if (!(property.equals("lastQueriedAt") || property.equals("createdAt") || property.equals("term"))) {
            throw new IllegalArgumentException("invalid sort property");
        }
        Sort.Direction direction = sortParts.length == 2 ? Sort.Direction.fromString(sortParts[1]) : Sort.Direction.ASC;
        PagedResult<VocabularyItemResult> result = service.search(keyword, termType, PageRequest.of(page, size, Sort.by(direction, property)));
        List<VocabularyItemResponse> content = result.content().stream().map(VocabularyItemResponse::from).toList();
        return PagedVocabularyItemResponse.of(content, result.page(), result.size(), result.totalElements(), result.totalPages());
    }

    @PatchMapping("/{id}")
    VocabularyItemResponse update(@PathVariable long id, @Valid @RequestBody UpdateVocabularyItemRequest request) {
        return VocabularyItemResponse.from(service.update(id, new UpdateVocabularyItemCommand(request.phonetic(),
            request.partOfSpeech(), request.meaningZh(), request.exampleEn(), request.exampleZh())));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
