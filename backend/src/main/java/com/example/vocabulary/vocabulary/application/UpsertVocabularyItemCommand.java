package com.example.vocabulary.vocabulary.application;

import com.example.vocabulary.vocabulary.domain.TermType;

public record UpsertVocabularyItemCommand(String term, TermType termType, String phonetic,
                                          String partOfSpeech, String meaningZh, String exampleEn,
                                          String exampleZh) { }

