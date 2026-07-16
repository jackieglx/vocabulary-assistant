# REST API contract

All endpoints use `/api/vocabulary-items` and return DTOs, never persistence entities.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/` | Upsert and record an explicit query |
| GET | `/{id}` | Read one item |
| GET | `/by-term?term=` | Read by normalized term |
| GET | `?keyword=&termType=&page=&size=&sort=` | Search and paginate |
| PATCH | `/{id}` | Manually update descriptive fields |
| DELETE | `/{id}` | Delete an item, returning 204 |

Errors use `{ timestamp, status, code, message, path, requestId, fieldErrors }`. Supported codes are `VALIDATION_ERROR`, `INVALID_TERM_TYPE`, `VOCABULARY_ITEM_NOT_FOUND`, `VOCABULARY_ITEM_CONFLICT`, and `INTERNAL_ERROR`.

