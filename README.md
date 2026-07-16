# Vocabulary Assistant

A personal English vocabulary system with a React/TypeScript web client and a Spring Boot/PostgreSQL backend. It is a local, single-user development mode in this version: every request is scoped to fixed `userId = 1`. It does **not** provide multi-user authentication.

## Prerequisites

Java 21, Docker, and Node.js 24+ are required. Copy `.env.example` to `.env` and choose a local PostgreSQL password.

## Run locally

```powershell
docker compose up -d postgres
cd backend
.\mvnw.cmd spring-boot:run
cd ..\frontend
npm.cmd ci
npm.cmd run dev
```

The backend listens on `127.0.0.1:8080`; health is at `http://127.0.0.1:8080/actuator/health`. Vite proxies `/api` to the backend during development.

## Web vocabulary manager

The React application provides `/` (dashboard), `/vocabulary` (searchable, pageable list), `/vocabulary/new`, `/vocabulary/:id`, and `/vocabulary/:id/edit`, plus a 404 page. It reads `VITE_API_BASE_URL`; leave it unset for the development proxy, or copy `frontend/.env.example` and set a full `/api` URL for a separately hosted frontend.

The create form intentionally calls the real POST upsert endpoint: submitting an existing term increases `queryCount`. Editing uses PATCH and does not change the count. Deletion requires an in-app confirmation dialog.

```powershell
cd frontend
npm.cmd ci
npm.cmd run lint
npm.cmd run typecheck
npm.cmd test
npm.cmd run build
```

`npm.cmd audit` currently reports 4 dependency advisories (3 high, 1 critical) in React Router, Vite, and Vitest. The offered remediations require force upgrades outside the pinned versions, so no audit fix was applied.

## MCP stdio server

Phase 4 exposes a real Spring AI 1.1.8 MCP server over stdio. Keep PostgreSQL running, then build the backend:

```powershell
docker compose --env-file .env.example up -d postgres
cd backend
.\mvnw.cmd package
```

Configure an MCP client to run the built JAR with its working directory set to `backend`. Replace the placeholders with your checkout path.

```json
{
  "command": "java",
  "args": ["-jar", "<absolute-path-to-repo>\\backend\\target\\vocabulary-assistant-0.0.1-SNAPSHOT.jar"],
  "cwd": "<absolute-path-to-repo>\\backend",
  "env": {
    "SPRING_DATASOURCE_URL": "jdbc:postgresql://localhost:5432/vocabulary",
    "SPRING_DATASOURCE_USERNAME": "vocabulary",
    "SPRING_DATASOURCE_PASSWORD": "change-me"
  }
}
```

The five discovered tools are `upsert_vocabulary_item`, `get_vocabulary_item`, `search_vocabulary_items`, `list_recent_vocabulary_items`, and `delete_vocabulary_item`. stdout is reserved for MCP protocol messages; application logs go to stderr. Run the real stdio smoke client with `node backend\\scripts\\mcp-smoke.mjs` from the repository root.

## Verification

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd package
cd ..\frontend
npm.cmd ci
npm.cmd run lint
npm.cmd run typecheck
npm.cmd test
npm.cmd run build
```

Phases 1–5 provide the project skeleton, Flyway migration, vocabulary domain, REST API, MCP stdio tools, and a real React vocabulary manager.
