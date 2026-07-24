# Personal Finance Intelligence — Project Instructions

## What this project is
A personal spending dashboard: Spring Boot REST API, Kafka-driven Java
budget/anomaly rules engine, Node.js CSV import service, a TypeScript
React dashboard, GenAI auto-categorization + natural-language Q&A, a
Databricks forecasting layer, and containerized/cloud deployment via
Kubernetes and AWS. Full plan lives in
`personal-finance-intelligence-plan.md` in this repo — read it before
doing anything.

## Real data note
This project uses real personal transaction data (exported from an actual
bank/credit card CSV), not synthetic data. Never suggest committing any
`.csv` file containing real transaction data to git — it must stay in
`.gitignore`. If sample data is needed for demos or tests, generate
obviously fake data instead (e.g. "Acme Coffee Co", round numbers).

## How to work with me on this
- I am learning each skill (Spring Boot, Kafka, Node, React/TypeScript,
  GenAI, Databricks, JUnit/TDD, Cucumber, Kubernetes, AWS) as we build, so
  explain your reasoning, not just the code. When you use a Spring
  annotation, pattern, or design choice I haven't seen yet in this
  project, briefly explain what it does and why you chose it, before or
  alongside writing it.
- Work ONE PHASE AT A TIME, in the order listed in the plan doc. Do not
  jump ahead to a later phase's code, even if it would be convenient,
  unless I explicitly ask you to.
- Where the plan calls for TDD (Phase 2 and onward), write the failing
  test first, show it to me, then implement just enough to pass it. Don't
  write implementation before the test exists.
- Ask before adding any dependency not already implied by the plan.
- Keep each phase's code demoable/runnable before moving to the next —
  don't leave things half-wired across phases.
- When you finish a phase, summarize what was built and what Spring/Node/
  React/Kafka/Kubernetes concept it introduced, so I can review before we
  continue.
- Keep tone/copy in any user-facing alerts or insights encouraging, not
  shaming, around spending behavior.
- Whenever a new concept gets explained (a Spring annotation, a design
  pattern, a Java feature, a React/TypeScript pattern, a Kubernetes
  object, etc.), add a short entry to `technical-learnings.md` under the
  current phase — this is an interview-prep glossary the user is building
  up across the whole project.
- For Phase 3, follow the contract-first frontend workflow in the plan:
  build against a mock server generated from `docs/finance-api.yaml`
  before the real API endpoints exist, use a generated typed client
  rather than hand-written fetch calls, and only swap in the real `api`
  service once it's implemented.

## Tech stack
- Backend: Java 25, Spring Boot 4.x, Maven
- Messaging: Apache Kafka (via Docker Compose)
- Lightweight service: Node.js + Express (CSV import/parsing)
- Frontend: React + TypeScript (Vite `react-ts` template), Tailwind CSS,
  Recoil or Zustand for shared state (try Recoil first)
- Testing: JUnit 5, Mockito, Cucumber (BDD)
- API docs: springdoc-openapi (Swagger UI)
- Data/analytics: Databricks (simulated locally where needed)
- Deployment: Docker, Kubernetes (minikube/kind locally), AWS free-tier
  services (S3, ECS/EKS, RDS) — see Phase 8

## Current phase
Phase 0 — project setup. Complete (reused from a prior project; folders
already scaffolded and verified running).

Next: Phase 1 — API contract first.