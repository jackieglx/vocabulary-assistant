package com.example.vocabulary.vocabulary.application;

import com.example.vocabulary.vocabulary.domain.TermType;
import com.example.vocabulary.vocabulary.domain.VocabularyItem;
import com.example.vocabulary.vocabulary.domain.VocabularyNormalizer;
import com.example.vocabulary.vocabulary.infrastructure.VocabularyItemRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class VocabularyApplicationService {
    private static final long DEVELOPMENT_USER_ID = 1L;
    private final VocabularyItemRepository repository;
    private final VocabularyNormalizer normalizer;
    private final Clock clock;
    private final TransactionTemplate writeTransaction;

    public VocabularyApplicationService(VocabularyItemRepository repository, VocabularyNormalizer normalizer,
                                        Clock clock, PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.normalizer = normalizer;
        this.clock = clock;
        this.writeTransaction = new TransactionTemplate(transactionManager);
        this.writeTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public VocabularyItemResult upsert(UpsertVocabularyItemCommand command) {
        String normalizedTerm = normalizer.normalize(command.term());
        try {
            return writeTransaction.execute(status -> upsertOnce(command, normalizedTerm));
        } catch (DataIntegrityViolationException exception) {
            return writeTransaction.execute(status -> updateConcurrentInsert(command, normalizedTerm));
        }
    }

    private VocabularyItemResult upsertOnce(UpsertVocabularyItemCommand command, String normalizedTerm) {
        return repository.findByUserIdAndNormalizedTerm(DEVELOPMENT_USER_ID, normalizedTerm)
            .map(existing -> updateExisting(existing, command))
            .orElseGet(() -> create(command, normalizedTerm));
    }

    private VocabularyItemResult updateConcurrentInsert(UpsertVocabularyItemCommand command, String normalizedTerm) {
        VocabularyItem item = repository.findByUserIdAndNormalizedTerm(DEVELOPMENT_USER_ID, normalizedTerm)
            .orElseThrow(() -> new VocabularyItemConflictException("Vocabulary item could not be saved due to a concurrent update"));
        return updateExisting(item, command);
    }

    private VocabularyItemResult create(UpsertVocabularyItemCommand command, String normalizedTerm) {
        Instant now = clock.instant();
        VocabularyItem item = new VocabularyItem(DEVELOPMENT_USER_ID, command.term().trim(), normalizedTerm,
            command.termType(), command.phonetic(), command.partOfSpeech(), command.meaningZh(), command.exampleEn(),
            command.exampleZh(), now);
        repository.saveAndFlush(item);
        return toResult(item, true);
    }

    private VocabularyItemResult updateExisting(VocabularyItem item, UpsertVocabularyItemCommand command) {
        if (item.getTermType() != command.termType()) {
            throw new VocabularyItemConflictException("An existing vocabulary item has a different term type");
        }
        item.recordQuery(command, clock.instant());
        return toResult(item, false);
    }

    @Transactional(readOnly = true)
    public VocabularyItemResult getById(long id) {
        return toResult(find(id), false);
    }

    @Transactional(readOnly = true)
    public VocabularyItemResult getByTerm(String term) {
        String normalizedTerm = normalizer.normalize(term);
        VocabularyItem item = repository.findByUserIdAndNormalizedTerm(DEVELOPMENT_USER_ID, normalizedTerm)
            .orElseThrow(VocabularyItemNotFoundException::new);
        return toResult(item, false);
    }

    @Transactional(readOnly = true)
    public PagedResult<VocabularyItemResult> search(String keyword, TermType termType, Pageable pageable) {
        String safeKeyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Page<VocabularyItem> result;
        if (safeKeyword == null) {
            result = termType == null
                ? repository.findByUserId(DEVELOPMENT_USER_ID, pageable)
                : repository.findByUserIdAndTermType(DEVELOPMENT_USER_ID, termType, pageable);
        } else {
            result = termType == null
                ? repository.searchByKeyword(DEVELOPMENT_USER_ID, safeKeyword, pageable)
                : repository.searchByKeywordAndTermType(DEVELOPMENT_USER_ID, safeKeyword, termType, pageable);
        }
        return new PagedResult<>(result.getContent().stream().map(item -> toResult(item, false)).toList(),
            result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PagedResult<VocabularyItemResult> recent(int limit) {
        return search(null, null, org.springframework.data.domain.PageRequest.of(0, limit,
            org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "lastQueriedAt")));
    }

    @Transactional
    public VocabularyItemResult update(long id, UpdateVocabularyItemCommand command) {
        VocabularyItem item = find(id);
        item.update(command, clock.instant());
        return toResult(item, false);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }

    private VocabularyItem find(long id) {
        return repository.findByIdAndUserId(id, DEVELOPMENT_USER_ID).orElseThrow(VocabularyItemNotFoundException::new);
    }

    private VocabularyItemResult toResult(VocabularyItem item, boolean created) {
        return new VocabularyItemResult(item.getId(), item.getTerm(), item.getNormalizedTerm(), item.getTermType(),
            item.getPhonetic(), item.getPartOfSpeech(), item.getMeaningZh(), item.getExampleEn(), item.getExampleZh(),
            item.getQueryCount(), item.getFirstQueriedAt(), item.getLastQueriedAt(), item.getCreatedAt(),
            item.getUpdatedAt(), created, item.getReviewStatus(), item.getFamiliarityLevel(), item.getReviewCount(),
            item.getCorrectCount(), item.getIncorrectCount(), item.getConsecutiveCorrectCount(), item.getLastReviewedAt(), item.getNextReviewAt());
    }
}
