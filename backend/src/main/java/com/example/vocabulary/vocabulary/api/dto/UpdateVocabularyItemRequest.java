package com.example.vocabulary.vocabulary.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateVocabularyItemRequest(
    @Size(max = 255) String phonetic,
    @Size(max = 100) String partOfSpeech,
    String meaningZh,
    String exampleEn,
    String exampleZh
) { }

