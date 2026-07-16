package com.example.vocabulary.vocabulary.api.dto;

import java.util.List;

public record PagedVocabularyItemResponse(List<VocabularyItemResponse> content, int page, int size,
                                          long totalElements, int totalPages) {
    public static PagedVocabularyItemResponse of(List<VocabularyItemResponse> content,
                                                 int page, int size, long totalElements, int totalPages) {
        return new PagedVocabularyItemResponse(content, page, size, totalElements, totalPages);
    }
}
