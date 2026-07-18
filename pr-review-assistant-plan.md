# PR Review Assistant — Full Project Plan

A developer-tooling platform that ingests pull requests, routes them to the right reviewer, flags risky changes, and surfaces team review-health insights. Built step by step to cover every skill on your list. Each phase produces something demoable.

Legend: 🟢 you already have solid experience here (light touch, refine into a strong story) · 🔵 full depth needed (likely a gap)

---

## The domain

**Core entities:**
- `Repository` — id, name, default reviewers/team
- `Reviewer` — id, name, expertise tags, current review load
- `PullRequest` — id, repo, author, title, diff stats (files/lines changed), status, riskScore, createdAt
- `PrStatus` enum: `OPEN → IN_REVIEW → CHANGES_REQUESTED/APPROVED → MERGED` (plus `STALE`)

**Core Spring Boot endpoints (Phase 1):**
- `POST /api/v1/pull-requests` — register a new PR
- `GET /api/v1/pull-requests/{id}` — fetch one
- `GET /api/v1/pull-requests?status=&repo=&reviewer=` — list/filter
- `PATCH /api/v1/pull-requests/{id}/status` — transition status
- `GET /api/v1/reviewers/{id}` — reviewer info + current load

---

## Phase 0 — Project setup
1. Scaffold Maven Spring Boot project
2. Scaffold Node.js project (for Phase 4)
3. Scaffold React app (for Phase 3)
4. README with run instructions for all three
5. `docs/` folder for the OpenAPI spec

**Done when:** all three apps boot empty/blank successfully.

---

## Phase 1 — API contract first 🔵
**Skills:** Spring Boot, Spring MVC, RESTful API design, JSON, OpenAPI/Swagger

1. Define `Repository`, `PullRequest`, `Reviewer`, `PrStatus` on paper
2. Hand-write the OpenAPI 3.0 spec (`docs/pr-api.yaml`) before any Java — schemas, status codes, error shape
3. Wire up `springdoc-openapi` for live Swagger UI
4. Implement controllers/DTOs/service stubs (in-memory repo) matching the spec exactly
5. Global exception handling with consistent JSON error responses
6. Request validation (`@Valid`)

**Done when:** Swagger UI matches the hand-written spec; all endpoints return correct status codes for happy path + validation errors.

**Interview angle:** contract-first vs. code-first, API versioning/backward compatibility, designing an error schema consumers can rely on.

---

## Phase 2 — TDD + JUnit 🔵
**Skills:** JUnit, TDD

1. Test-first the PR status state machine (e.g. can't go `MERGED → OPEN`)
2. Failing JUnit tests for: valid PR registration, missing fields, invalid status transition, unknown reviewer
3. Implement just enough to pass (red-green-refactor)
4. Add Mockito for service-layer unit tests
5. Add JaCoCo coverage baseline

**Done when:** git history shows test-first commits; coverage report exists.

**Interview angle:** how TDD shapes design, mocking strategy, test pyramid trade-offs.

---

## Phase 3 — React frontend 🟢 (light touch, deepen the architecture story)
**Skills:** React

**Decision:** scaffolded in plain JavaScript (Vite `react` template) to focus on learning
React itself first. Plan to migrate to TypeScript later once comfortable — rename `.jsx` →
`.tsx`, add `typescript`/`@types/react`, add `tsconfig.json`, fix resulting type errors.
Cheapest to do this early, before much component code exists.

1. Reusable component library first: `Button`, `StatusBadge`, `PrCard`, `ReviewerAvatar` — clear props API, one styling convention
2. PR dashboard: list view with status/repo filters
3. PR detail view with status transition action
4. Reviewer workload view
5. Graceful handling of the OpenAPI error shape in the UI

**Done when:** you can register/view/transition a PR fully through the UI against the live Spring Boot API.

**Interview angle:** component composition and props API design, scaling a shared component library across teams.

---

## Phase 4 — Node.js lightweight service 🔵
**Skills:** Node.js, RESTful API integration

1. Build a **GitHub/GitLab webhook intake service** in Express — receives PR opened/updated/closed events
2. Normalizes the payload and forwards to the Spring Boot API
3. Add a lightweight "PR summary" aggregation endpoint the React dashboard calls (combines PR + reviewer data in one round trip)
4. Basic caching for the aggregation endpoint

**Done when:** a simulated webhook payload flows through Node → Spring Boot → shows up in the React dashboard.

**Interview angle:** why Node for I/O-bound webhook intake vs. Java for the rules engine, BFF pattern, polyglot service boundaries.

---

## Phase 5 — Kafka + Java rules engine 🔵
**Skills:** Kafka, Java heavy business logic, exception handling, multithreading

1. Add Kafka (Docker Compose), topic `pr-events`
2. Spring Boot publishes an event on PR create/update instead of processing routing inline
3. Build a separate **reviewer-routing rules engine** consumer: matches PR to reviewer by expertise tags + current load, flags "risky" PRs (large diff, touches critical paths, no tests changed)
4. Real multithreading: process PR events concurrently with a bounded thread pool; handle backpressure under burst load
5. Resilience: retries, dead-letter topic for failed routing decisions, idempotent processing (no duplicate reviewer assignment)
6. Structured exception handling (recoverable vs. fatal failures)

**Done when:** opening a PR results in an async routing decision (assigned reviewer + risk flag) appearing in the dashboard; consumer can restart without losing/duplicating events.

**Interview angle:** event-driven architecture, delivery guarantees, thread pool tuning, a real concurrency bug you diagnosed during this build.

---

## Phase 6 — GenAI + Databricks 🔵
**Skills:** Prompt Engineering, Generative AI, Databricks

1. GenAI service: summarizes a PR diff in plain English, drafts a first-pass review comment, flags potentially risky patterns (e.g. missing error handling, no tests)
2. Iterate prompts: zero-shot → few-shot → structured JSON output; validate the model's JSON before trusting it
3. Guardrails: handle hallucinated/malformed output — retry, fallback to "needs human review"
4. Simulate a Databricks layer: notebook/PySpark job computing team review-health metrics (avg time-to-first-review, reviewer load balance, PR size trends over time)
5. Feed a Databricks-computed "reviewer load score" into the Phase 5 rules engine as a routing signal

**Done when:** a submitted PR gets an auto-summary + draft comment, and routing decisions factor in a Databricks-computed load score.

**Interview angle:** prompt versioning/testing as a practice, guardrails for LLM output feeding a decisioning pipeline, data lineage from Databricks into runtime decisions.

---

## Woven throughout — Cucumber (BDD) 🔵
**Skills:** Cucumber, BDD

1. Feature files in business language, e.g.:
   ```
   Given a PR that changes more than 500 lines
   And touches a file in /payments
   When it is opened
   Then it is flagged as high risk
   And routed to a senior reviewer
   ```
2. Step definitions calling the real API/consumer end-to-end
3. Cover: normal routing, risk flagging, stale PR detection, invalid status transitions

**Done when:** a non-technical reader could understand your routing/risk rules from the `.feature` files alone.

**Interview angle:** BDD as a bridge between engineering and business/product stakeholders.

---

## Suggested build order
Phase 0 → 1 → 2 → 3 → 4 → 5 → 6 → BDD (introduced once 1–5 exist, revisited after 6)

Get this core loop fully working end to end before adding anything below. The core proves every skill on your list; everything past this point is a bounded, optional increment you layer on once it's solid.

---

## Phase 7 — Stretch features (build only after the core is solid)

Each of these is a self-contained increment — pick and choose, and each one is small enough to be its own demo/story.

**Routing & workload**
- CODEOWNERS-style auto-assignment using git blame/file ownership history
- Reviewer fairness rotation (balance load over time, not just best-fit)
- Escalation on staleness (auto-reassign or ping a lead past a threshold)

**Risk & quality signals**
- PR size / "should this be split" suggestion
- Test coverage delta relative to code changed
- Dependency/security scan hook on PR open
- Post-merge feedback loop: correlate merged PRs with later production incidents, feed back into the risk model (strong Databricks story — closes the loop from outcome data back into scoring)

**Communication & review culture**
- Review tone/sentiment flag — keep this team-level/advisory framing, not individual-level, to avoid it reading as surveillance
- GenAI-drafted PR descriptions for authors who under-describe changes
- Auto-linked ticket check (flag PRs missing a Jira/ticket reference)

**Analytics & insights**
- Reviewer response-time trends — frame as team/process health, not an individual leaderboard
- Bottleneck detection per repo/team
- GenAI-generated changelog/release notes from merged PRs

**A note on judgment:** a couple of these (individual response-time leaderboards, tone-flagging) can read as performance surveillance rather than process improvement if framed at the individual level. Keeping them team-level is both the safer engineering choice and a good talking point in an interview about product judgment.
