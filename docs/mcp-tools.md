# MCP tools

The local MCP server uses Spring AI 1.1.8 stdio transport. All tool requests use a `request` object and all responses use `{ success, item, page, deletion, error }`; only the field relevant to the operation is populated. Errors are structured as `{ code, message, fieldErrors }` and use `VALIDATION_ERROR`, `INVALID_TERM_TYPE`, `VOCABULARY_ITEM_NOT_FOUND`, `VOCABULARY_ITEM_CONFLICT`, or `INTERNAL_ERROR`.

| Tool | Input | Result | queryCount | Destructive |
| --- | --- | --- | --- | --- |
| `upsert_vocabulary_item` | `request: { term, termType, phonetic, partOfSpeech, meaningZh, exampleEn, exampleZh }` | `item` | Increments | No |
| `get_vocabulary_item` | `request: { term }` | `item` | Unchanged | No |
| `search_vocabulary_items` | `request: { keyword, termType, page, size, sort }` | `page: { items, page, size, totalElements, totalPages }` | Unchanged | No |
| `list_recent_vocabulary_items` | optional `request: { limit }`, defaults to 20 | `page` sorted by `lastQueriedAt desc` | Unchanged | No |
| `delete_vocabulary_item` | `request: { term }` | `deletion: { term, deleted }` | N/A | Yes — explicit user request only |

`WORD` is one word. `PHRASE` is a fixed collocation, phrasal verb, idiom, or complete phrase. A sentence that illustrates a target word belongs in `exampleEn`; phrases are never split into new words.

Example call:

```json
{"name":"upsert_vocabulary_item","arguments":{"request":{"term":"unwind","termType":"WORD","phonetic":null,"partOfSpeech":"verb","meaningZh":"放松；解开","exampleEn":null,"exampleZh":null}}}
```

Example result:

```json
{"success":true,"item":{"id":1,"term":"unwind","normalizedTerm":"unwind","termType":"WORD","queryCount":1,"created":true}}
```
