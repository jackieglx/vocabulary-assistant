CREATE TABLE review_records (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    vocabulary_item_id BIGINT NOT NULL REFERENCES vocabulary_items(id) ON DELETE CASCADE,
    rating VARCHAR(10) NOT NULL,
    previous_status VARCHAR(20) NOT NULL,
    new_status VARCHAR(20) NOT NULL,
    previous_familiarity_level INTEGER NOT NULL,
    new_familiarity_level INTEGER NOT NULL,
    previous_consecutive_correct_count INTEGER NOT NULL,
    new_consecutive_correct_count INTEGER NOT NULL,
    reviewed_at TIMESTAMPTZ NOT NULL,
    next_review_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_review_record_rating CHECK (rating IN ('AGAIN', 'HARD', 'GOOD', 'EASY')),
    CONSTRAINT ck_review_record_status CHECK (previous_status IN ('NEW', 'LEARNING', 'REVIEWING', 'MASTERED') AND new_status IN ('NEW', 'LEARNING', 'REVIEWING', 'MASTERED')),
    CONSTRAINT ck_review_record_familiarity CHECK (previous_familiarity_level BETWEEN 0 AND 5 AND new_familiarity_level BETWEEN 0 AND 5),
    CONSTRAINT ck_review_record_consecutive CHECK (previous_consecutive_correct_count >= 0 AND new_consecutive_correct_count >= 0)
);

CREATE INDEX idx_review_records_user_reviewed_at ON review_records (user_id, reviewed_at DESC);
CREATE INDEX idx_review_records_item_reviewed_at ON review_records (vocabulary_item_id, reviewed_at DESC);
