ALTER TABLE vocabulary_items
    ADD COLUMN familiarity_level INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN review_count INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN correct_count INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN incorrect_count INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN consecutive_correct_count INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN last_reviewed_at TIMESTAMPTZ,
    ADD COLUMN next_review_at TIMESTAMPTZ,
    ADD COLUMN review_status VARCHAR(20) NOT NULL DEFAULT 'NEW';

UPDATE vocabulary_items SET next_review_at = created_at WHERE next_review_at IS NULL;

ALTER TABLE vocabulary_items
    ALTER COLUMN next_review_at SET NOT NULL,
    ADD CONSTRAINT ck_vocabulary_familiarity_level CHECK (familiarity_level BETWEEN 0 AND 5),
    ADD CONSTRAINT ck_vocabulary_review_counts CHECK (review_count >= 0 AND correct_count >= 0 AND incorrect_count >= 0 AND consecutive_correct_count >= 0),
    ADD CONSTRAINT ck_vocabulary_review_status CHECK (review_status IN ('NEW', 'LEARNING', 'REVIEWING', 'MASTERED'));

CREATE INDEX idx_vocabulary_user_next_review_at ON vocabulary_items (user_id, next_review_at);
