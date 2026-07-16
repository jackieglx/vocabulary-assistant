package com.example.vocabulary.vocabulary.application;

public class VocabularyItemNotFoundException extends RuntimeException {
    public VocabularyItemNotFoundException() { super("Vocabulary item was not found"); }
}

