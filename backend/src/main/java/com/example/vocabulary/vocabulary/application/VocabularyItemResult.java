package com.example.vocabulary.vocabulary.application;

import com.example.vocabulary.vocabulary.domain.TermType;
import java.time.Instant;

public record VocabularyItemResult(Long id, String term, String normalizedTerm, TermType termType,
                                   String phonetic, String partOfSpeech, String meaningZh, String exampleEn,
                                   String exampleZh, int queryCount, Instant firstQueriedAt,
                                   Instant lastQueriedAt, Instant createdAt, Instant updatedAt, boolean created) { }

