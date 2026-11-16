---
name: cas-backend-architecture
description: Backend architecture and Java/Quarkus craft for this Computerized Accounting System (CAS) project. Use it when designing or writing server-side Java 21 / Quarkus code, REST endpoints and OpenAPI contracts, service/domain/repository layers, @Transactional posting services, idempotency keys and optimistic locking, module boundaries, aggregates and invariants, architecture declarations, ADRs, C4 diagrams, repo/package structure and ArchUnit-style checks, module contracts and versioning, config-driven business parameters (ParametersService, fail-closed rule tables), performance profiling (N+1, EXPLAIN ANALYZE, JFR, performance budgets), refactoring, legacy-code analysis and strangler-fig migration, or code review of backend changes. Also use for questions like where a class belongs, whether a value should be configurable, or how to start a module walking skeleton.
---

# CAS Backend Architecture

This skill covers how the CAS server side is shaped and built: a JavaFX client talking HTTPS/JSON to one Quarkus API (a modular monolith) over one relational database, with modules per business line around a shared core. Its stance is that ACID posting is the system's whole point, so every architectural choice (monolith, one transaction per invariant, fail-closed configuration, contracts generated from code, structure enforced by CI) exists to protect the books. Decisions are made deliberately, written down as ADRs and declarations, and enforced mechanically rather than by goodwill.

## Core rules

**Stack and shape**
- Java 21 + Quarkus (pinned LTS version, documented for the BIR accreditation copy); JavaFX client -> HTTPS/REST (JSON) -> Quarkus API -> relational DB, hosted centrally, thin branch clients. One language across client and server. (3.3, 3.7)
- The CAS is a **modular monolith**, not microservices: one deployable API, one database, because distributed transactions would put ACID posting at risk. (3.14 #1)
- **Event sourcing is deliberately not used**: store query-friendly ledger tables plus an immutable audit trail, because BIR books must be plain ledgers and PFRS reports need point-in-time balances. Record this before anyone "modernizes" it. (3.14 #1)
- Modules are DDD bounded contexts per business line around a shared core (masters, GL, documents); no "utils"/"misc" dumping ground. The posted journal entry is an aggregate whose invariant (debits = credits) the posting engine enforces inside the transaction; cross-module reactions travel as domain events, not direct table writes. (3.14 #5, 3.28 #2)

**Money and Java discipline**
- Money is `BigDecimal` with explicit scale and `HALF_UP` rounding, compared with `compareTo`, never `double`. (3.7)
- Custom domain exceptions, global handlers, no swallowed exceptions; `Optional` for absent values; records/sealed types/switch expressions where they fit. (3.7)
- Every UI validation is repeated server-side (Bean Validation plus custom constraints such as debits = credits); the UI is never trusted. A shared DTO/validation module keeps client and server rules identical. (3.7)
- DRY for accounting rules: one posting engine, one tax engine, every document type calls the same one; a VAT computation duplicated in UI and service will diverge. (3.16 #1)

**Transactions and integration**
- `@Transactional` service methods; one transaction per aggregate invariant (journal entry: debits = credits, gap-free number, audit row, all in one transaction). The aggregate is the unit of transaction, locking and test; cross-aggregate references go by ID. (3.7, 3.39 #3, 3.40 #3)
- **No external HTTP call ever runs inside a database transaction.** Every third-party integration sits behind an adapter / anti-corruption layer with explicit timeouts, retries with backoff (idempotent calls only), circuit breakers, and graceful degradation: an integration outage degrades a feature, never the books. (3.14 #7)
- Offline POS sync uses a transactional outbox: the sale commits locally with its queued payload in the same local transaction; sync delivers idempotently. (3.10 #3)

**REST / OpenAPI**
- Everything under `/api/v1`; resources are nouns; meaningful status codes (200/201/400/401/403/404/409/422). (3.10 #1, #5)
- **No DELETE on posted accounting documents**: reversals are a POST, e.g. `POST /journal-entries/{id}/reversals`. (3.10 #1)
- Posting endpoints take an `Idempotency-Key` header; optimistic locking via version fields / `If-Match`, 409 on conflict. (3.10 #3)
- Every list endpoint paginates (`?page`, `?size`) and filters by date/branch server-side; full-table reads are impossible by design. (3.10 #2, 3.13)
- Structured JSON errors (code, message, field errors), never stack traces; DTOs only, never entities, documented field by field. (3.10 #4, #7)
- SmallRye OpenAPI generated from annotations (`@Operation`, `@APIResponse`, `@Schema`), JWT bearer `securitySchemes` declared, Swagger UI in dev profile only; client DTOs generated with openapi-generator. Code-first for internal APIs, contract-first for third parties. (3.10 #6-#10)
- JWT at login, `@RolesAllowed` mapping to CAS roles (clerk is not approver is not auditor). (3.7)

**Configuration**
- Three tiers: **code** for what defines the system (debits = credits, never configurable); **configuration tables** for business values (rates, thresholds, limits, flags, formats); **environment config/profiles** for deployment facts and secrets. Wrong tier = architecture defect. (3.23 #1)
- No magic numbers: a literal amount or percentage in business logic is a review/static-analysis finding. (3.23 #3)
- **Fail closed**: missing, expired or invalid money-relevant configuration means refuse (e.g. refuse to post with an unknown VAT rate), never guess. (3.23 #4)
- One `ParametersService` with declared per-parameter cache behavior; parameter rows carry key, typed value, scope, description, who may change it, and for money effective dates + source citation. Edits are audited (who/when/before/after); money-critical ones need dual approval. (3.23 #2, #5, #6)
- Cache only slow-changing data (chart of accounts, exchange rates, product catalog); never balances, stock levels or credit limits. (3.13 #8)

**Structure and modules**
- One repo map is the source of truth for where every artifact lives; package structure mirrors the module map; `src/test` mirrors `src/main`; ADRs in `/docs/adr/`. Violations (wrong package, controller importing a repository, module importing another's internals) fail CI. (3.14, 3.28 #1-#3)
- Moves/renames happen via IDE refactor in a deliberate PR that updates the map; the planned growth is the `cas-client` / `cas-server` / `cas-shared` split, done as a mapped migration with CI rules updated in the same PR. (3.28 #5, #8)
- Each module has a one-sentence responsibility statement; every class, screen and rule must serve it. Cohesion is checked with the vocabulary, change-reason and name tests. (3.31 #1, #3)
- Each module/submodule has an **architecture declaration** (layers, aggregates + invariants, state machines, owned entities, screen/report inventories, config footprint, events, extension points and what is deliberately not variable), each element citing its analysis source, signed (invariants CPA-confirmed) before build. (3.39)
- House layers per module: **API** (thin REST) / **application** (orchestration, posting entry points) / **domain** (state machines, rules, invariants; pure, headlessly testable) / **infrastructure** (repositories, Flyway, seed packs, adapters, outbox). (3.39 #4)
- Each module publishes a contract in the house format: operations, events, exposed read models, semantics, version, owner; standard error envelope, money fields (amount + currency + rule-table citation), audit metadata, idempotency, state vocabulary, ISO 8601 dates. Generated from code, pinned by contract tests, SemVer with a deprecation window for MAJOR changes. (3.32)
- Implement only what the declaration declares (YAGNI at architecture scale); change the declaration first via ADR, then build. (3.40 warning)

**Craft**
- Google Java Style via `google-java-format` + Spotless, Checkstyle for structure, Javadoc on public APIs; standard Java naming. (3.16 #12)
- Definition of Done: code + tests passing + JaCoCo gate + docs updated + reviewed; accounting features also need accountant UAT sign-off; money-rule changes need an accountant's eyes. (3.16 #5, #9)
- Measure before optimizing; performance budget: POS checkout < 1 s, journal posting < 500 ms, trial balance < 3 s at year-end volume. (3.13 #1, budget)
- Legacy code: characterization tests before change; strangler-fig per module with parallel-run tie-outs, never big-bang; license review before borrowing from reference systems. (3.20)
- Moving money-rule code (posting, tax, costing) is never housekeeping: CPA review and golden tests re-run in the same PR, since a changed rounding order is a compliance defect. (3.31 warning)

## How to apply

### Writing a new backend feature or endpoint
1. Find the module's architecture declaration and responsibility statement; confirm the feature belongs there (vocabulary/change-reason/name tests). If it isn't declared, update the declaration (ADR if non-obvious) before coding.
2. Place code by layer: resource in API, orchestration in application, rules/invariants in domain, persistence/adapters in infrastructure. Controllers (JavaFX) and resources stay thin.
3. Put the invariant check in exactly one place (the domain/aggregate), enforced inside one `@Transactional` service method. Do not repeat it "as well" in the application layer.
4. Read any rate, threshold, limit or format through `ParametersService`; throw a domain exception when it is missing or expired.
5. Design the endpoint: noun resource under `/api/v1`, DTO in/out, Bean Validation, `@RolesAllowed`, pagination + date/branch filters on lists, `Idempotency-Key` on posting, version field for optimistic locking, reversal as POST.
6. Annotate for OpenAPI; add REST Assured / `@QuarkusTest` tests for the documented responses and error codes (see cas-testing-tdd).
7. Keep external calls outside the transaction: commit, then call the adapter (or write to the outbox inside the transaction and deliver afterwards).

Sketch of the house shape:

```java
@Path("/api/v1/journal-entries")
@RolesAllowed("clerk")
public class JournalEntryResource {
    @Inject JournalPostingService posting;

    @POST
    public Response post(@HeaderParam("Idempotency-Key") @NotNull String key,
                         @Valid JournalEntryRequest req) {
        JournalEntryDto posted = posting.post(key, req);   // one transaction inside
        return Response.status(Response.Status.CREATED).entity(posted).build();
    }

    @POST @Path("/{id}/reversals")        // never DELETE a posted entry
    @RolesAllowed("approver")
    public Response reverse(@PathParam("id") long id, @Valid ReversalRequest req) { ... }
}

@ApplicationScoped
public class JournalPostingService {
    @Transactional   // balance check, gap-free number, audit row: same transaction
    public JournalEntryDto post(String idempotencyKey, JournalEntryRequest req) { ... }
}
```

Money comparisons: `debitTotal.compareTo(creditTotal) == 0`, never `equals` (scale-sensitive) and never `double`.

### Starting a new module (walking skeleton)
Build order from the declaration, bottom-up: Flyway migrations -> domain (state machines from the declared transition tables as data, failing closed on undefined transitions, with a negative test per guard) -> application -> API -> screens/reports. Increment zero is one vertical slice: one screen -> one resource -> one aggregate -> one transition -> one migration -> one seed pack, with real DI, Flyway and rule-table loading. The journal-entry slice (JournalEntryView.fxml -> REST resource -> posted-entry aggregate -> transition table -> migration -> seed pack) is the reference implementation. (3.40 #1, #2, #4)

Wiring checklist (3.40 #5): CDI bindings for every declared service; Flyway set matching declared entities; seed packs for declared rule tables; fail-closed rule-table loading at startup (missing config = refuse to start); outbox for every declared published event; adapter seams only at declared extension points.

Keep a declaration-to-code traceability map updated in the same PR (aggregate -> root class + migrations; state machine -> table + loader; rule table -> seed rows; screen -> FXML + controller; report -> JRXML + catalogue row; event -> outbox type + consumer). Module DoD: zero traceability gaps, zero structure violations, wiring complete, screen/report inventories cross-checked both ways. (3.40 #8, #9)

### Deciding where something goes
- Package: per the repo map; module code in its module package, shared core in its own layer; tests mirror source. In cas-desktop today, keep the `com.cas.model` / `.controller` / `.view` pattern the skeleton seeds, with FXML/CSS in their conventioned resource paths (`src/main/resources/com/cas/view`, `.../css`).
- Shared between modules? Do not create a "common" package inside a module; follow promotion rules (see cas-module-plugins-variants). Relocating or promoting is an ADR.
- Value configurable? Apply the three-tier test (3.23 #1).

### Writing an ADR
Short file in `/docs/adr/` (MADR template): decision, context, alternatives, consequences. Write one for any choice a reasonable person could dispute (aggregate boundaries, layer placement, engine choice, cohesion refactors, structure changes). Link ADRs from the module declaration. (3.14 #4, 3.39 #8)

### Performance work
Baseline first (timings, memory, query counts) -> change one thing -> re-measure. Look at the database first: `EXPLAIN ANALYZE`, missing indexes on hot paths (journal lines by date/branch/account), N+1 queries (batch-fetch), SQL pagination, pool sizing. Use JFR + Mission Control / VisualVM for CPU, allocation and GC; JMH with realistic volume (a year of transactions); JMeter/Gatling with concurrent posters. JavaFX leaks are usually listeners/bindings never removed. (3.13)

### Legacy or reference code
Trace one real transaction end to end; map callers with IDE navigation; `git log`/`blame` for why; reverse-engineer ERD and DFD; classify change risk (safe / risky / danger zone); write characterization tests (pin current rounding/VAT behavior exactly) before surgery. (3.20)

### Reviewing a backend PR
Check: right module and layer; serves the responsibility statement; no second vocabulary; invariants in one place in one transaction; no HTTP inside a transaction; no magic numbers; fail-closed config; DTOs not entities; pagination/filters on lists; idempotency and versioning on posting; OpenAPI annotations current; contract version bumped correctly; structure checks green; formatter applied; money-rule changes flagged for accountant/CPA review.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 2–3; Tier 3+ for contracts, transactions and money services.
- **Baseline rules that bite hardest here:** §8 (ADRs as decision records), §9 (contracts), AI-CODE-001/003/005/006/007/008/009/010/016, §16 (performance from evidence).
- **Note:** Contract or schema changes need a change request (§8) and an impact analysis (AI-CODE-007).
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.00-technical-and-development-skills.md` | Section 3 heading only | Rarely; orientation |
| `references/3.01-systems-analysis-and-design.md` | SDLC models, design documents, normalization | Choosing process model, writing design docs |
| `references/3.03-programming-skills.md` | Language/UI/report tool choices | Questioning the stack choice |
| `references/3.07-core-java-and-quarkus-backend-skills.md` | Java and Quarkus checklists, CAS client-server design | Writing any Java/Quarkus code, config profiles, security, scheduling |
| `references/3.10-api-design-and-documentation.md` | REST, idempotency, outbox, errors, versioning, OpenAPI | Designing endpoints, DTOs, OpenAPI, client generation |
| `references/3.13-performance-optimization-and-profiling-skills.md` | Profiling, DB performance, caching, performance budget | Something is slow, setting budgets, load tests |
| `references/3.14-software-architecture-and-design-skills.md` | Modular monolith, no event sourcing, C4, ADRs, DDD, integration resilience, STRIDE | Architecture decisions, integrations, diagrams |
| `references/3.16-software-engineering-practices-and-craftsmanship.md` | SOLID/DRY, patterns, debt, DoD, style guide | Code style, patterns, DoD, refactoring |
| `references/3.20-legacy-code-and-program-analysis-skills.md` | Characterization tests, strangler fig, reverse engineering | Inherited systems, migrations, reference systems |
| `references/3.23-configuration-driven-design-and-business-parameters.md` | Three-tier decision, settings tables, fail-closed, ParametersService | Adding any rate/threshold/flag or parameter screen |
| `references/3.28-repository-and-project-structure-governance-skills.md` | Repo map, package rules, CI structure checks | Placing files, restructuring, multi-module split |
| `references/3.31-module-cohesion-analysis-skills.md` | Responsibility statements, cohesion smells/tests/metrics | Module boundary questions, cohesion reviews |
| `references/3.32-module-contract-design-skills.md` | Module contract format, consistency rules, registry, SemVer | Publishing/changing a module interface or events |
| `references/3.39-module-and-submodule-architecture-identification-skills.md` | Architecture declaration, aggregates by invariant, layers | Designing a new module/submodule before build |
| `references/3.40-module-and-submodule-architecture-implementation-skills.md` | Build order, walking skeleton, wiring checklist, traceability | Implementing a declared module |

## Related skills
- cas-posting-engine-accounting: posting rules, COA, close, rule-table content, PFRS.
- cas-database-data: DDL, Flyway layout, connection/transaction policy, engine adapters, data dictionary.
- cas-testing-tdd: JUnit/QuarkusTest/REST Assured, characterization and contract tests, coverage gates.
- cas-module-plugins-variants: module delivery, variants, shared-code promotion, plug-ins.
- cas-offline-sync-pos: outbox sync, idempotent posting from terminals, gap-free numbering.
- cas-audit-trail-iam: audit event writer, permissions, SoD, JWT role mapping depth.
- cas-security-observability: security standards, logging, debugging.
- cas-release-cicd: CI gates, Maven builds, dependency updates, Quarkus LTS pinning.
- cas-javafx-ui-reports: client screens, JasperReports, TestFX.
- cas-business-analysis: the analysis artifacts (traces, transition tables, CRUDE) a declaration derives from.
- cas-project-governance: code review program, workflow, router for other questions.

Regulatory facts that surface here (BIR accreditation documentation, rule-table rates) are not owned by this skill: carry them as effective-dated, source-cited configuration data and verify against the current BIR publication via cas-ph-tax-bir-compliance. Pin the Quarkus LTS version after checking quarkus.io.
