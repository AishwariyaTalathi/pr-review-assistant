# Personal Finance Intelligence

A personal spending dashboard: Spring Boot REST API, Kafka-driven Java
budget/anomaly rules engine, Node.js CSV import service, React dashboard,
GenAI auto-categorization + natural-language Q&A, and a Databricks
forecasting layer. See `personal-finance-intelligence-plan.md` for the full
build plan.

Uses real personal transaction data exported as CSV — no live bank linking.
Transaction CSVs are never committed to this repo (see `.gitignore`).

## Apps

### api (Spring Boot)
The core REST API — Account/Transaction/Budget/Alert domain model and endpoints.

- Prereqs: Java 25, Maven
- Run: `cd api && mvn spring-boot:run`
- Runs on http://localhost:8080

### webhook-service (Node/Express)
CSV import service — parses uploaded bank/credit-card statement CSVs,
normalizes varying formats, and forwards transactions to `api`.

- Prereqs: Node 18+
- Run: `cd webhook-service && npm install && npm run dev`
- Runs on http://localhost:3001

### dashboard (React/Vite)
The spending dashboard UI — transactions, budgets, alerts.

- Prereqs: Node 18+
- Run: `cd dashboard && npm install && npm run dev`
- Runs on http://localhost:5173

## Docs
- `docs/` — OpenAPI spec for the `api` service (added in Phase 1)
