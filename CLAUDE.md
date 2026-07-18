# PR Review Assistant — Project Instructions

## What this project is
A developer PR review platform: Spring Boot REST API, Kafka-driven Java rules
engine, Node.js webhook intake service, React dashboard, GenAI enrichment,
and a Databricks analytics layer. Full plan lives in
`pr-review-assistant-plan.md` in this repo — read it before doing anything.

## How to work with me on this
- I am learning each skill (Spring Boot, Kafka, Node, React, GenAI,
  Databricks, JUnit/TDD, Cucumber) as we build, so explain your reasoning,
  not just the code. When you use a Spring annotation, pattern, or design
  choice I haven't seen yet in this project, briefly explain what it does
  and why you chose it, before or alongside writing it.
- Work ONE PHASE AT A TIME, in the order listed in the plan doc. Do not
  jump ahead to a later phase's code, even if it would be convenient, unless
  I explicitly ask you to.
- Where the plan calls for TDD (Phase 2 and onward), write the failing test
  first, show it to me, then implement just enough to pass it. Don't write
  implementation before the test exists.
- Ask before adding any dependency not already implied by the plan.
- Keep each phase's code demoable/runnable before moving to the next —
  don't leave things half-wired across phases.
- When you finish a phase, summarize what was built and what Spring/Node/
  React/Kafka concept it introduced, so I can review before we continue.

## Tech stack
- Backend: Java 21, Spring Boot 3.x, Maven
- Messaging: Apache Kafka (via Docker Compose)
- Lightweight service: Node.js + Express
- Frontend: React (Vite)
- Testing: JUnit 5, Mockito, Cucumber (BDD)
- API docs: springdoc-openapi (Swagger UI)
- Data/analytics: Databricks (simulated locally where needed)

## Current phase
Phase 0 — project setup. Not yet started.
