CREATE TABLE vocabulary_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    term VARCHAR(255) NOT NULL,
    normalized_term VARCHAR(255) NOT NULL,
    term_type VARCHAR(20) NOT NULL,
    phonetic VARCHAR(255),
    part_of_speech VARCHAR(100),
    meaning_zh TEXT NOT NULL,
    example_en TEXT,
    example_zh TEXT,
    query_count INTEGER NOT NULL DEFAULT 1,
    first_queried_at TIMESTAMPTZ NOT NULL,
    last_queried_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_vocabulary_term_type CHECK (term_type IN ('WORD', 'PHRASE')),
    CONSTRAINT ck_vocabulary_query_count CHECK (query_count >= 1),
    CONSTRAINT uk_vocabulary_user_normalized_term UNIQUE (user_id, normalized_term)
);

CREATE INDEX idx_vocabulary_user_last_queried_at
    ON vocabulary_items (user_id, last_queried_at DESC);

CREATE INDEX idx_vocabulary_user_term_type
    ON vocabulary_items (user_id, term_type);

