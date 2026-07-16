package com.example.vocabulary.vocabulary.domain;

import java.text.Normalizer;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class VocabularyNormalizer {
    public String normalize(String term) {
        if (term == null) return null;
        String normalized = Normalizer.normalize(term, Normalizer.Form.NFC)
            .trim()
            .replaceAll("\\s+", " ")
            .toLowerCase(Locale.ROOT);
        return normalized.replaceFirst("[?？]+$", "").trim();
    }
}

