# PR Review Assistant

A developer PR review platform: Spring Boot REST API, Kafka-driven Java rules engine,
Node.js webhook intake service, React dashboard, GenAI enrichment, and a Databricks
analytics layer. See `pr-review-assistant-plan.md` for the full build plan.

## Apps

### api (Spring Boot)
The core REST API — PR/reviewer domain model and endpoints.

- Prereqs: Java 25, Maven
- Run: `cd api && mvn spring-boot:run`
- Runs on http://localhost:8080

### webhook-service (Node/Express)
Receives GitHub/GitLab webhook events and forwards them to `api`.

- Prereqs: Node 18+
- Run: `cd webhook-service && npm install && npm run dev`
- Runs on http://localhost:3001

### dashboard (React/Vite)
The PR review dashboard UI.

- Prereqs: Node 18+
- Run: `cd dashboard && npm install && npm run dev`
- Runs on http://localhost:5173

## Docs
- `docs/` — OpenAPI spec for the `api` service (added in Phase 1)
