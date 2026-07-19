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

## Domain model

```mermaid
erDiagram
    ACCOUNT ||--o{ TRANSACTION : "has"
    TRANSACTION |o--o{ ALERT : "may trigger"
    BUDGET ||--o{ TRANSACTION : "categorizes (shared category string, not an FK)"

    ACCOUNT {
        Long id
        String name
        AccountType type "CHECKING | SAVINGS | CREDIT_CARD"
    }
    TRANSACTION {
        Long id
        Long accountId FK
        BigDecimal amount "positive, spend-only"
        String merchant
        String category "validated against known list"
        LocalDate date
        String description "optional"
    }
    BUDGET {
        Long id
        String category
        BigDecimal monthlyLimit
    }
    ALERT {
        Long id
        AlertType type "OVERSPEND | ANOMALY"
        String message
        Long transactionId FK "nullable — OVERSPEND alerts aren't tied to one transaction"
        Instant createdAt
    }
```

Notes that shape the OpenAPI schemas:
- `Account 1—N Transaction` is a real foreign key (`accountId`).
- `Transaction 0..1—N Alert` is a real foreign key (`transactionId`), but it's **nullable** — `ANOMALY` alerts point at the one outlier transaction; `OVERSPEND` alerts are about a category crossing its monthly limit across many transactions, so they have no single transaction to point at.
- `Budget—Transaction` is **not** a database relationship — there's no `budgetId` on `Transaction`. They're linked only by matching `category` strings, resolved at the service layer (e.g. `GET /api/v1/budgets` sums matching transactions to compute spend-so-far). This keeps `Transaction` from needing to know about budgets at all.
- `category` is a validated `String`, not a hard enum — keeps room for Phase 6's GenAI auto-categorization to introduce categories without a code change.

## Docs
- `docs/` — OpenAPI spec for the `api` service (added in Phase 1)
