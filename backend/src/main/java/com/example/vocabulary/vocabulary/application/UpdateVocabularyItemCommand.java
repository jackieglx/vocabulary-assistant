package com.example.vocabulary.vocabulary.application;

public record UpdateVocabularyItemCommand(String phonetic, String partOfSpeech, String meaningZh,
                                          String exampleEn, String exampleZh) { }

