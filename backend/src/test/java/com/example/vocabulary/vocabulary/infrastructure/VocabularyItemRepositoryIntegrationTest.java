package com.example.vocabulary.vocabulary.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.PostgreSQLContainer;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class VocabularyItemRepositoryIntegrationTest {
    @Container static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.5");
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    @Autowired VocabularyItemRepository repository;
    @Test void database_enforces_user_scoped_normalized_term_uniqueness() {
        Instant now = Instant.parse("2026-07-15T20:30:00Z");
        repository.saveAndFlush(new VocabularyItem(1, "unwind", "unwind", TermType.WORD, null, null, "放松", null, null, now));
        assertThatThrownBy(() -> repository.saveAndFlush(new VocabularyItem(1, "UNWIND", "unwind", TermType.WORD, null, null, "放松", null, null, now)))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}
