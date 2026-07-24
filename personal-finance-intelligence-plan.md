# Personal Finance Intelligence — Full Project Plan

A personal spending dashboard that categorizes transactions, flags budget overspend in real time, answers plain-English questions about your spending, and forecasts future spend. Built step by step to cover every skill on your list. Each phase produces something demoable.

Note: no live bank linking (avoids Plaid/banking compliance overhead for a learning project) — transactions come in via manual entry or CSV import, which is realistic and still exercises every skill fully.

Legend: 🟢 you already have solid experience here (light touch, refine into a strong story) · 🔵 full depth needed (likely a gap)

---

## The domain

**Core entities:**
- `Account` — id, name, type (CHECKING, SAVINGS, CREDIT_CARD)
- `Transaction` — id, accountId, amount, merchant, category, date, description
- `Budget` — id, category, monthlyLimit
- `Alert` — id, type (OVERSPEND, ANOMALY), message, transactionId, createdAt

**Core Spring Boot endpoints (Phase 1):**
- `POST /api/v1/transactions` — add a transaction
- `GET /api/v1/transactions?category=&accountId=&from=&to=` — list/filter
- `GET /api/v1/transactions/{id}` — fetch one
- `POST /api/v1/budgets` — set a monthly budget for a category
- `GET /api/v1/budgets` — list budgets with current spend vs. limit
- `GET /api/v1/accounts/{id}` — account details

---

## Phase 0 — Project setup
1. Scaffold Maven Spring Boot project
2. Scaffold Node.js project (for Phase 4)
3. Scaffold React app (for Phase 3)
4. README with run instructions for all three
5. `docs/` folder for the OpenAPI spec

**Done when:** all three apps boot empty/blank successfully.
*(Already done if you're reusing your existing Phase 0 setup — this stays valid regardless of domain.)*

---

## Phase 1 — API contract first 🔵
**Skills:** Spring Boot, Spring MVC, RESTful API design, JSON, OpenAPI/Swagger

1. Define `Account`, `Transaction`, `Budget`, `Alert` on paper
2. Hand-write the OpenAPI 3.0 spec (`docs/finance-api.yaml`) before any Java — schemas, status codes, error shape
3. Wire up `springdoc-openapi` for live Swagger UI
4. Implement controllers/DTOs/service stubs (in-memory repo) matching the spec exactly
5. Global exception handling with consistent JSON error responses
6. Request validation (`@Valid`) — e.g. amount must be non-zero, category required

**Done when:** Swagger UI matches the hand-written spec; all endpoints return correct status codes for happy path + validation errors.

**Interview angle:** contract-first vs. code-first, API versioning/backward compatibility, designing a consistent error schema.

---

## Phase 2 — TDD + JUnit 🔵
**Skills:** JUnit, TDD

1. Test-first the budget calculation logic (spend-so-far vs. limit, percentage used)
2. Failing JUnit tests for: valid transaction creation, missing fields, budget threshold crossed, negative amounts
3. Implement just enough to pass (red-green-refactor)
4. Mockito for service-layer unit tests
5. JaCoCo coverage baseline

**Done when:** git history shows test-first commits; coverage report exists.

**Interview angle:** how TDD shapes design, mocking strategy, test pyramid trade-offs.

---

## Phase 3 — React frontend 🟢 (light touch on React itself, 🔵 full depth on the rest)
**Skills:** React, TypeScript, state management (Recoil/Zustand), HTML5/CSS3, Tailwind CSS, contract-first frontend workflow (mocking + codegen + contract testing)

0. **Start UI work decoupled from the real backend, the way a frontend team would in practice:**
   - Stand up a mock server directly from `docs/finance-api.yaml` (e.g. Prism: `npx @stoplight/prism mock docs/finance-api.yaml`) and point the dashboard at it instead of `localhost:8080` — build against the contract, not against whether the Spring API happens to be running/finished that day
   - Generate a typed API client/interfaces from the same spec (e.g. `openapi-typescript`) instead of hand-writing `fetch` calls and guessing field names — the generated types come straight from the schemas hand-written in Phase 1
   - Add a contract-test CI step that diffs the *live* springdoc-generated OpenAPI doc (from the running `api` service) against the checked-in `docs/finance-api.yaml`, and fails the build if they've drifted — this automates what Phase 1's "Swagger UI matches the hand-written spec" done-condition currently checks by hand
1. Scaffold with the **TypeScript** Vite template (`--template react-ts`), not plain JS — type your props, API response shapes, and component state from the start (this pairs naturally with the generated client from step 0)
2. Install and configure **Tailwind CSS** for styling — use it for every component instead of hand-written CSS
3. Reusable component library first: `Button`, `CategoryTag`, `TransactionRow`, `BudgetProgressBar` — clear typed props API, styled with Tailwind utility classes
4. Introduce a **state management library** once state needs to be shared across components (e.g. the current month's transactions/budgets used by both the dashboard and the budget view) — either **Recoil** or **Zustand** (more modern/common industry default). Worth trying Recoil first since it's explicitly named on the job posting this project is targeting, but know Zustand exists and be ready to explain the trade-off
5. Transaction entry form (manual add) — typed form state
6. Spending dashboard: transactions list, filter by category/date, budget progress bars — reading from shared state, not prop-drilled
7. Budget management view (set/edit monthly limits per category)
8. Graceful handling of the OpenAPI error shape in the UI (typed error responses)
9. Swap the mock server for the real `api` service once endpoints are implemented, and confirm nothing needed to change on the UI side — that's the actual payoff of contract-first

**Done when:** you can add a transaction, set a budget, and see live progress bars reflecting spend — all through a typed, Tailwind-styled UI with shared state, against the live Spring Boot API. Bonus: you can point to a moment where the UI was built and demoed *before* the matching backend endpoint existed, using only the mock server.

**Interview angle:** component composition and typed props API design, why/when to introduce a state library instead of prop-drilling or Context, Recoil vs. Zustand vs. Context trade-offs, utility-first CSS (Tailwind) vs. hand-written CSS or CSS-in-JS, how contract-first decouples frontend/backend timelines in a real org (mock servers, generated clients, contract testing in CI vs. manual spec/code drift checks).

---

## Phase 4 — Node.js lightweight service 🔵
**Skills:** Node.js, RESTful API integration

1. Build a **CSV import service** in Express — accepts an uploaded bank statement CSV, parses rows into transactions
2. Normalizes different bank CSV formats (varying column names/date formats) into a consistent shape
3. Forwards parsed transactions to the Spring Boot API in bulk
4. Add a lightweight "spending summary" aggregation endpoint the React dashboard calls (combines transactions + budgets in one round trip)

**Done when:** you can upload a sample CSV and see all its transactions appear in the dashboard.

**Interview angle:** why Node for I/O-bound file parsing/ingestion vs. Java for the rules engine, BFF pattern, handling messy/inconsistent input data.

---

## Phase 5 — Kafka + Java rules engine 🔵
**Skills:** Kafka, Java heavy business logic, exception handling, multithreading

1. Add Kafka (Docker Compose), topic `transaction-created`
2. Spring Boot publishes an event on transaction creation instead of processing budget checks inline
3. Build a separate **budget & anomaly rules engine** consumer: checks spend against budget limits (real-time overspend alerts), flags anomalies (unusually large transaction for a merchant/category compared to history)
4. Real multithreading: process transaction events concurrently with a bounded thread pool; handle backpressure under bulk CSV-import bursts (this connects directly to Phase 4 — a big CSV upload creates a burst of events)
5. Resilience: retries, dead-letter topic for failed rule evaluations, idempotent processing (no duplicate alerts for the same transaction)
6. Structured exception handling (recoverable vs. fatal failures)

**Done when:** adding a transaction (or bulk-importing a CSV) results in async alerts appearing in the dashboard moments later; consumer can restart without losing/duplicating events.

**Interview angle:** event-driven architecture, delivery guarantees, thread pool tuning under bursty load, a real concurrency bug you diagnosed during this build.

---

## Phase 6 — GenAI + Databricks 🔵
**Skills:** Prompt Engineering, Generative AI, Databricks

1. GenAI service: auto-categorizes transactions from raw merchant descriptions (e.g. "SQ *BLUE BOTTLE COFFEE" → category `Coffee`)
2. Iterate prompts: zero-shot → few-shot → structured JSON output; validate the model's category against your known category list before trusting it
3. Natural-language Q&A over spending: "why was March higher than usual?" — GenAI queries your transaction data and answers in plain English
4. Guardrails: handle hallucinated categories/malformed output — fallback to "uncategorized" for human review rather than trusting a bad guess
5. Simulate a Databricks layer: notebook/PySpark job computing spend forecasts and trend metrics (month-over-month by category, predicted next-month spend)
6. Feed the Databricks-computed forecast into the Phase 5 rules engine as a proactive signal ("you're on pace to exceed your dining budget by day 20")

**Done when:** a new transaction gets auto-categorized, you can ask a plain-English question about your spending and get a real answer, and the dashboard shows a Databricks-computed forecast.

**Interview angle:** prompt versioning/testing as a practice, guardrails for LLM output feeding a decisioning pipeline, data lineage from Databricks into runtime alerts.

---

## Woven throughout — Cucumber (BDD) 🔵
**Skills:** Cucumber, BDD

1. Feature files in business language, e.g.:
   ```
   Given a monthly dining budget of $300
   And $280 already spent this month
   When a new $50 dining transaction is added
   Then an overspend alert is triggered
   ```
2. Step definitions calling the real API/consumer end-to-end
3. Cover: normal transaction flow, budget threshold crossing, anomaly detection, CSV import edge cases (malformed rows, duplicate transactions)

**Done when:** a non-technical reader could understand your budgeting/alert rules from the `.feature` files alone.

**Interview angle:** BDD as a bridge between engineering and business/product stakeholders.

---

## Phase 8 — Containerization & cloud deployment 🔵
**Skills:** Kubernetes, core AWS services

1. Write a `Dockerfile` for each service: `api` (Spring Boot), `webhook-service`/CSV import (Node), `dashboard` (React, served via nginx), and the Phase 5 rules engine consumer
2. Run all four together locally with Docker Compose first (you already have Kafka in Compose from Phase 5 — extend that same file)
3. Write Kubernetes manifests for each service: `Deployment`, `Service`, and a `ConfigMap` for environment-specific config (API URLs, Kafka broker address)
4. Run the full manifest set locally on **minikube** or **kind** (both free) — confirm all services come up, talk to each other, and the dashboard is reachable
5. Deploy at least one real piece to AWS free-tier services:
   - Host the built React app as a static site on **S3** (+ optionally CloudFront)
   - Run the Spring Boot API on **ECS** (simpler than EKS for a first AWS deployment) or, if you want the full Kubernetes-on-AWS story, **EKS**
   - If you want a real (non-in-memory) database, add **RDS** (free-tier Postgres) and migrate off the in-memory repo from Phase 1

**Done when:** the full stack runs locally under Kubernetes (minikube/kind), and at least the frontend (and ideally the API) is reachable on real AWS infrastructure.

**Interview angle:** why containerize each service independently, Deployment vs. Service vs. ConfigMap roles, the trade-off between ECS (simpler, AWS-native) and EKS (portable, more complex) for running containers, and how you'd talk about a real (even small-scale) AWS deployment rather than only local development.

---

## Suggested build order
Phase 0 → 1 → 2 → 3 → 4 → 5 → 6 → BDD → 8 (introduced once 1–5 exist, revisited after 6)

Get this core loop fully working end to end before adding anything below.

---

## Phase 7 — Stretch features (build only after the core is solid)

- **Recurring subscription detection** — identify repeating charges automatically (ties nicely back to the earlier "subscription tracker" idea as an add-on)
- **Savings goal tracking** — set a goal, track progress, forecast when you'll hit it
- **Multi-account net worth view** — aggregate across accounts over time
- **Bill due-date reminders** — proactive notifications before a due date
- **Shared/family budget view** — multiple users on one household budget
- **Spending "streaks"/gamification** — lightweight positive reinforcement for staying under budget

**A note on scope:** keep any gamification or notification features encouraging, not shaming — a finance app that makes people feel bad about spending tends to get uninstalled, and it's worth being deliberate about that tone if you ever show this off.