package com.example.vocabulary.vocabulary.domain;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class VocabularyNormalizerTest {
    private final VocabularyNormalizer normalizer = new VocabularyNormalizer();
    @Test void normalizes_case_whitespace_unicode_and_terminal_question_marks() {
        assertThat(normalizer.normalize("  DON’T   panic?? ")).isEqualTo("don’t panic");
    }
    @Test void retains_meaningful_apostrophes_and_hyphens() {
        assertThat(normalizer.normalize(" Mother-in-Law ")).isEqualTo("mother-in-law");
        assertThat(normalizer.normalize("don't")).isEqualTo("don't");
    }
}

