# Testing

Backend unit/controller/repository tests run with `cd backend; ./mvnw test`; Testcontainers validates Flyway and PostgreSQL. `backend/scripts/mcp-smoke.mjs` is the real stdio MCP-to-PostgreSQL-to-REST smoke test.

Frontend Vitest + RTL tests use MSW to isolate the real REST contract. Run `cd frontend; npm test`. Playwright tests use a unique timestamp suffix, connect to real Vite, Spring Boot and PostgreSQL, and delete the created data before completing. Run `npm run e2e` after starting those services.

CI has separate backend, frontend and E2E jobs. The E2E job uses a disposable PostgreSQL service and uploads the Playwright report when a run fails.
