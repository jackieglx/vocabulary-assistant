# Domain model

`VocabularyItem` is the single persisted aggregate for both `WORD` and `PHRASE`. The first version is deliberately a local single-user system: every operation uses development `userId = 1`; it does not implement authentication or multi-user authorization.

`normalizedTerm` is NFC-normalized, trimmed, whitespace-collapsed, lower-cased, and stripped only of terminal question marks. Apostrophes and hyphens are retained. PostgreSQL enforces `UNIQUE (user_id, normalized_term)`.

An upsert records an explicit user lookup: it creates an item with `queryCount = 1`, or increments an existing item while preserving `firstQueriedAt`. Read APIs and manual edits never increment the counter.

