package com.example.vocabulary.vocabulary.api.dto;

import com.example.vocabulary.vocabulary.domain.TermType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpsertVocabularyItemRequest(
    @NotBlank @Size(max = 255) String term,
    @NotNull TermType termType,
    @Size(max = 255) String phonetic,
    @Size(max = 100) String partOfSpeech,
    @NotBlank String meaningZh,
    String exampleEn,
    String exampleZh
) { }

