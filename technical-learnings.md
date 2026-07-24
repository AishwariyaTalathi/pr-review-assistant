# Technical Learning Notes

A running glossary of concepts encountered while building this project — short,
interview-ready explanations, organized by phase. Updated as we go; see
`personal-finance-intelligence-plan.md` for the phase these were introduced in.

---

## Phase 1 — API contract first

### OpenAPI / contract-first design

- **Contract-first vs. code-first** — Design the API's request/response shapes
  (OpenAPI YAML) before writing any implementation, so shapes and edge cases
  (error responses, required fields) get chosen deliberately instead of
  emerging by accident from whatever the code happens to do.
  *Example: we wrote `docs/finance-api.yaml`, including the `Error` schema,
  before a single Java class existed.*

- **`allOf` schema composition** — Lets one schema be built from others
  instead of repeating fields.
  ```yaml
  Transaction:
    allOf:
      - type: object
        properties: { id: { type: integer } }
      - $ref: '#/components/schemas/TransactionRequest'
  ```
  Same idea as "extends," but declarative — used so `Transaction` didn't have
  to retype every field `TransactionRequest` already has.

- **Request DTO vs. response DTO split** — The request shape excludes
  server-generated fields, so a client can't dictate them itself.
  *Example: `TransactionRequest` has no `id`; `Transaction` (the response)
  does.*

- **`in: path` vs. `in: query` parameters** — `in: path` values are embedded
  in the URL itself and always required; `in: query` values are optional
  filters after `?`.
  *Example: `/transactions/{id}` (path) vs. `/transactions?category=Coffee`
  (query).*

- **Collection endpoint vs. member endpoint** — `/transactions` represents
  the whole collection (`POST` to create, `GET` to list, can return `[]`,
  never 404s); `/transactions/{id}` represents one specific item (can 404).
  Standard REST resource modeling.

- **springdoc-openapi is code-first, not spec-first** — It generates Swagger
  UI by scanning your *running Java controllers*, never by reading the
  hand-written YAML.
  *Example: our Swagger UI stayed empty even after `docs/finance-api.yaml`
  was fully written, because no controllers existed yet — the two are
  separate artifacts that can drift out of sync.*

- **HTTP status codes** — grouped by first digit: `2xx` success, `4xx`
  client error (caller's fault — bad input, missing resource), `5xx` server
  error (server's fault even though the request was valid).
  *Used in this project: `200` (GET success), `201` (POST created a
  resource), `400` (validation failure), `404` (no resource at that ID).*
  Also worth knowing: `422 Unprocessable Entity` is a more precise
  alternative to `400` specifically for "well-formed but semantically
  invalid" (e.g. `amount: 0`) — some APIs split `400`/`422`, others (like
  ours) just use `400` for both. `409 Conflict` fits duplicate-resource
  situations (relevant later for Phase 5's idempotent alert processing).
  `500` is the generic fallback for unhandled exceptions — should still
  return the API's normal error JSON shape, never a raw stack trace.

- **Contract testing / decoupling frontend from backend** (full detail
  parked for Phase 3) — A mock server (e.g. Prism) can serve schema-valid
  fake responses generated directly from the OpenAPI YAML, so a UI team can
  build against the *contract* before the real backend exists. A generated
  client (e.g. `openapi-typescript`) gives typed models from the same spec.
  A CI step diffing the live springdoc doc against the checked-in YAML
  automates drift detection.

### Money and IDs

- **`BigDecimal`, not `double`/`float`, for money** — Binary floating-point
  can't exactly represent many decimal fractions, causing real rounding
  errors.
  *Classic example: `0.1 + 0.2 == 0.30000000000000004` in `double` math —
  unacceptable for currency.* `BigDecimal` does exact decimal arithmetic
  instead.

- **Boxed `Long`, not primitive `long`, for IDs** — A primitive `long`
  always has some value (defaults to `0`) and can never be `null`.
  *Example: a `Transaction` that hasn't been saved yet has no ID at all —
  `Long id = null` expresses that; `long id` cannot.* Same reason JPA
  entities always declare `Long id`, never `long id`.

- **`int64` (OpenAPI) → `Long` (Java)** — `format: int64` conventionally
  maps to `Long`; `int32` maps to `Integer`. 64-bit is the standard default
  for database IDs — a 32-bit `int` maxes out around 2.1 billion, easy to
  hit over years of writes.

### Spring Boot / Java

- **Spring MVC** — The web framework handling the request→response lifecycle.
  Every request passes through the `DispatcherServlet` (the "front
  controller"), which routes it to a matching `@RestController` method based
  on URL + HTTP method (`@GetMapping`/`@PostMapping`), binds pieces of the
  request into method arguments (`@PathVariable`, `@RequestParam`,
  `@RequestBody`), runs the method, then converts the return value into the
  HTTP response.
  *Example: `@PostMapping` on `TransactionController.create()` is what makes
  Spring send incoming `POST /api/v1/transactions` requests to that specific
  method.* Spring Boot auto-configures an embedded Tomcat server, so this all
  runs inside your own runnable JAR — no separate app server to install.

- **Jackson** — The library that converts Java objects ↔ JSON. Pulled in
  automatically by `spring-boot-starter-web` and wired up as the default
  converter for anything a `@RestController` touches — no manual mapping
  code needed.
  *Example: returning a `Transaction` record from a controller method gets
  serialized to `{"id": 1, "amount": 50.00, ...}` automatically, by Jackson
  reflecting over the record's generated accessor methods; `@RequestBody`
  works the same way in reverse, matching JSON field names to the record's
  constructor parameters.*

- **`@Repository`** — Marks a class as the data-access layer and makes it a
  Spring-managed singleton bean.
  *Example: `TransactionRepository` — the only class that touches the raw
  in-memory store.* Also enables Spring's exception translation for real
  databases (not yet exercised with an in-memory map).

- **`@Service`** — Marks a class as the business-logic layer, sitting
  between Controller (HTTP) and Repository (storage).
  *Example: `TransactionService` holds the query-filtering logic for
  `GET /transactions?category=...`, not the repository or controller.*

- **Constructor injection vs. field injection** — Constructor injection
  passes dependencies in through the constructor so they can be `final` and
  the object can never exist half-wired; it also makes testing trivial
  (`new TransactionService(mockRepo)`, no Spring needed).
  ```java
  // constructor injection (preferred)
  public TransactionService(TransactionRepository repo) { this.repo = repo; }

  // field injection (harder to test)
  @Autowired private TransactionRepository repo;
  ```
  Spring 4.3+ auto-detects a single constructor — no `@Autowired` needed.

- **Java `record`** — Compact syntax (Java 16+) that generates the
  constructor, accessors, `equals()`, `hashCode()`, and `toString()` from a
  field list.
  ```java
  public record Transaction(Long id, BigDecimal amount, String merchant) {}
  ```
  Good fit for DTOs with no behavior. Can't `extends` another class — so
  `TransactionRequest` and `Transaction` are two separate records with some
  field overlap, not a subclass relationship.

- **`ConcurrentHashMap`, not `HashMap`** — Spring beans are singletons, and
  a Spring Boot app handles concurrent requests on separate threads, so an
  in-memory `@Repository` store is genuinely accessed by multiple threads
  at once.
  *Example: two users adding transactions at the same moment means two
  threads calling `store.put()` on the same map.* Plain `HashMap` can
  corrupt under concurrent writes; `ConcurrentHashMap` handles it safely
  with better throughput than a single-lock alternative like
  `Collections.synchronizedMap`.

- **`AtomicLong`** — Thread-safe counter.
  *Example: `idSequence.incrementAndGet()` — a plain `id++` is really
  read-then-write as two separate steps, and two threads could generate the
  same ID; `incrementAndGet()` does it as one atomic step.*

- **`Optional<T>`** — Return type that makes "might not be present"
  explicit, forcing the caller to handle it instead of risking a
  `NullPointerException`.
  *Example: `TransactionRepository.findById()` returns
  `Optional<Transaction>`, which the controller maps directly to a `404`
  when it's empty.*

- **"Null type safety" IDE warning on unbound method references** — A
  yellow squiggle Eclipse JDT (VS Code's Java language server) shows on
  things like `.reduce(BigDecimal.ZERO, BigDecimal::add)`. `BigDecimal::add`
  is an *unbound* method reference — Java desugars it so the first argument
  becomes the implicit `this` receiver (`(a, b) -> a.add(b)`). Since nothing
  guarantees `a` is non-null (no `@NonNull` annotations anywhere), Eclipse's
  null analysis flags it defensively.
  *Not a real bug here* — confirmed by `mvn compile` producing zero
  warnings; this is purely an IDE-level opinion the actual compiler doesn't
  share. Safe to ignore when you can trace that the stream never actually
  produces `null` (as with our `spentSoFar` calculation).
