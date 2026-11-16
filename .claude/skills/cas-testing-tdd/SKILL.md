---
name: cas-testing-tdd
description: Testing and test-driven development for this Computerized Accounting System (CAS) project - JUnit 5, AssertJ, H2 in-memory integration tests, QuarkusTest + REST Assured, TestFX layer placement, JaCoCo coverage gates, CSV seed packs, fluent builders, and test scenario design. Use whenever writing or reviewing any test, starting a new service or rule class test-first (red-green-refactor, test list), testing PostingService, VAT/withholding computation, rounding, gap-free numbering or idempotent offline posting, asserting BigDecimal money values, tagging pending-cpa rules, building seed CSVs or the seed-loader extension, configuring surefire/JaCoCo thresholds, deciding what to mock, or deriving scenarios with equivalence partitions, boundary values, decision tables, state-transition coverage, failure modes, pairwise reduction and the scenario register.
---

# Testing & TDD for the CAS

This skill covers how the CAS proves its money rules: the test pyramid, TDD as a discipline, the infrastructure that keeps the red-green loop fast, and how scenarios are derived. The stance: the company has no in-house accountant, so a failing test is a rule proposed from its cited source, the green test is the rule made executable, and the external CPA confirms interpretations by reading the tests. Real SQL over mocks, computed expectations over copied output, and green is not the goal; confirmed is.

## Core rules

**Pyramid and tools** (3.8)
| Layer | Tool | Tests what |
|---|---|---|
| Unit | JUnit 5 + AssertJ (Mockito only at boundaries) | Posting rules, BigDecimal rounding, VAT/withholding, amortization |
| Integration (real DB) | JUnit 5 + H2 in-memory | Repositories/SQL, transactions, constraints, Flyway migrations |
| Instrumented API | `@QuarkusTest` + REST Assured | HTTP stack, auth/roles (403s), idempotent posting |
| UI | TestFX | Form validation, table updates, button states |

- **Do not mock the database for repository logic**; test against H2 built by the same Flyway migrations as production. Pure domain logic needs no mocks. Mocks only for true external boundaries (payment gateway, SMS/email, e-invoice gateway), and mocked stubs are generated from contracts, not hand-written. Why: a rule tested against fake persistence is tested against an assumption. (3.8 #3, #4; 3.34 #8)
- **H2 is not production.** Keep Testcontainers or staging as the final parity check; final acceptance runs on the production engine. (3.8 #4, warning)
- **TDD is the house discipline at service and repository layers** (posting, tax, costing, numbering, state transitions, validations). It is not forced onto FXML views; UI gets TestFX smoke and screenshot regression; workflows get Given/When/Then scenarios from the state machine's transition table. (3.33 #5)
- **Red, green, refactor, every time.** Watch the test fail with the expected message; write the minimum code; refactor only while green. Green is a commit point; red never merges. (3.33 #1)
- **Test list first.** Enumerate every example before implementing money logic; every item becomes a test or is consciously merged. (3.33 #2)
- **Tests cite their rule source** (rule-table row, obligations-register row, RR or PFRS paragraph) in name or comment. Unconfirmed interpretations carry `@Tag("pending-cpa")`; the tag is removed only in a PR that adds the CPA confirmation row (confirmer + date). Module DoD requires the pending-cpa count at zero, enforced by CI. (3.33 #3, 3.34 #6)
- **Expected values are computed from the cited rule, never copied from program output** (test-observer bias). (3.34 #4)
- **Money assertions use `isEqualByComparingTo`**, never `equals`, never `double` intermediates. Exception paths via `assertThatThrownBy(...).hasMessageContaining(...)`. Negative tests get the same rigor as happy paths. (3.34 #4)
- **Deterministic data.** No random values or real clocks in money tests; data comes from builders and seed packs, never inline SQL. A test that arranges its own schema is a second schema. (3.8 #8, 3.34 #5)
- **One dialect.** `<Class>Test`, methods `behavior_underCondition_expectedResult` in the glossary's language (posting, void, reversal; never handleX/processData), `@Nested` per rule family, AAA, one behavior per test, no branching, no shared mutable state, no order dependence, no sleeps, no network. (3.8 #1, 3.33 #4, 3.34 #5)
- **Test tree mirrors source tree** package-for-package; resources under `src/test/resources/`. (3.34 #1)
- **Coverage with judgment.** JaCoCo gate fails the build below threshold (e.g. 80% lines on service packages); exclude DTOs/generated code; chase branch coverage on the posting engine; assert outcomes, not execution. Priority packages: `PostingService`, `VatService`, `PayrollService`. (3.8 #6, #7)
- **Fast loop:** inner cycle on H2, one package, target under ~30 seconds; full `mvn verify` (seed render, schema diff, JaCoCo, Spotless) at commit and in CI. Maven Wrapper committed; `mvnw test` green out of the box. (3.34 #7)
- **Money-rule refactors** get golden tests and CPA eyes in the same PR; a tidy-up that changes rounding order is a compliance defect. (3.33 #7)
- **Legacy code:** find the seam, pin behavior with characterization tests, then TDD. (3.33 #8)
- **Test infrastructure is production code:** builders, loader, base class versioned, reviewed like rule changes, grown by rule of three, dead ones pruned. A loader bug proves rules against wrong data and reports green, so its structure-diff check is a compliance test. (3.34 #9, warning)

**Seed packs** (3.8 #10)
- Two files per table: `<table>.structure.csv` (entity, column, type, precision, nullable, default, fk_to, pk; generated from the data dictionary CSVs and Flyway, never hand-typed) and `<table>.data.csv` (realistic rows).
- The loader recreates H2 from structure CSVs, then populates from data CSVs, inside the same `mvn verify` JaCoCo measures. CI compares the CSV-rendered DDL against the Flyway-migrated schema and fails naming the drifted table.
- Data is deterministic, constraint-valid, and branch-complete: zero, negative, boundary-date, expired-rule and rounding-drift rows exist as data.
- CSV hygiene: UTF-8 no BOM, LF, RFC quoting, parsed by a real library.
- Central pack at `/test/seeds/central/` (COA, journal entries, rule tables); module packs at `<module>/src/main/resources/seeds/<module>/`, discovered via the module registry.
- Seed rows ship in the same PR as the migration that adds the column.

**Scenario design** (3.36)
- Every scenario traces to a source artifact (traces, transition tables, CRUDE matrices, rule tables, obligations register, control register, contracts, impact matrix); two-way gap analysis: a scenario with no source is noise, a source row with no scenario is an unproven behavior.
- Partitions are named from the rule source, not the UI dropdown (VAT: vatable / exempt / zero-rated).
- Boundaries get scenarios on both sides and on the line: zero and 0.01, HALF_UP centavo flip, effective-date day before/on/after, period open/soft-closed/locked, credit limit at/below/above, statutory thresholds (the reference cites the ₱90,000 13th-month exemption line and the ₱3M VAT registration threshold; verify currency), zero/negative/fractional quantities where the unit forbids them.
- Decision tables for rule combinations (senior-citizen discount x promo x VAT exemption; withholding type x VAT status x customer type; payment method x offline mode x idempotency); keep only columns where the outcome differs.
- State machines: every state visited, every legal transition exercised, every illegal one attempted and refused, every guard tested both ways.
- Failure modes: brownout mid-post, network drop during sync, duplicate submission, conflicting offline sales on one series, backdated entry past the lock, edited master referenced by history, expired rule row (fail closed).
- Pairwise for combinatorial explosion; full coverage only where risk ranks high; record the cut in an ADR.
- Scenario register: ID, source citation, technique, risk rank (money exposure x custody x compliance), target layer, status. Co-signed by the process owner before UAT.

## How to apply

### TDD a new rule-bearing class
1. Write the test list from the rule's declared invariants and source (in the story or module health page).
2. Create the mirror test file, e.g. `cas-desktop/src/test/java/com/cas/service/PostingServiceTest.java`.
3. Cycle one item at a time; fake then triangulate (a second generalizing example forces the real implementation; money rounding triangulates fast).
4. Commit each green with the rule citation in the message.
5. Refactor when a third test forces the shape; route cohesion smells, promotion candidates and debt to their registers.

**Worked sequence for the skeleton's `PostingService.post(...)`** (3.34 #3):
- red 1 `postingBalancedEntry_persistsHeaderAndLinesInOneTransaction` -> green: minimal class persisting via the repository
- red 2 `postingUnbalancedEntry_isRejected_namingBothTotals` -> green: the balance guard, nothing more
- red 3 `postingReservesGapFreeNumber_withinTheSameTransaction`
- red 4 `postingWritesAuditRow_withActorAndTimestamp`
- refactor: extract `NumberSequencer` and `AuditRecorder`

The full posting test list (3.33 #2): balanced entry posts; unbalanced rejected naming both totals; a line with both debit and credit rejected at capture; zero-amount entry rejected; negative amounts rejected or signed by convention (decide from the rule source); rounding drift beyond policy rejected; gap-free number reserved; audit row written in the same transaction.

```java
class PostingServiceTest {
    @Nested class Balance {
        @Test void postingUnbalancedEntry_isRejected_namingBothTotals() {
            var entry = EntryBuilder.balanced().onDate(LocalDate.of(2026, 1, 31))
                .withLines(debit("1010", "1000.00"), credit("4010", "999.99")).build();
            assertThatThrownBy(() -> service.post(entry))
                .hasMessageContaining("debits").hasMessageContaining("credits");
        }
    }
    @Nested class Vat {
        @Tag("pending-cpa") // rule row VAT-OUT-01; cite RR source; awaiting CPA confirmation
        @Test void vatInclusiveSale_outputVat_isComputedFromRuleRow() {
            // expected value computed from the cited rule, not from program output
            assertThat(vat.outputVat(new BigDecimal("1120.00")))
                .isEqualByComparingTo("120.00");
        }
    }
}
```

### Starter kit (3.34 #2) - build before the first rule
- Seed-loader JUnit extension/base class (recreate H2 from structure CSVs, load named packs, exposed as one annotation).
- Fluent builders (`EntryBuilder.balanced().onDate(...).withLines(...)`).
- Conventions sheet (AssertJ, `@Nested` per rule group, one behavior per test).
- Pending-cpa CI report: surefire runs tagged tests but reports them separately; CI prints the count and names.

Current state of `cas-desktop/pom.xml`: JUnit Jupiter, H2 and JaCoCo (prepare-agent, report, check) are present; AssertJ and `testfx-junit5` are not yet declared, and there is no `src/test` tree. Add these when writing the first tests rather than working around them.

### Integration and API tests
- Repository tests: H2 with the Flyway migrations (or seed-recreated schema verified against them), compatibility mode for the target engine; exotic SQL also checked on Testcontainers/staging.
- `@QuarkusTest`: each role's access including 403s; offline-sync idempotency, the same payload posted twice produces one entry (dedicated regression test).

### UI tests
Keep them thin: they assert the screen displays what the service computed and sends what the user typed, never the money math. Details in `cas-javafx-ui-reports`.

### Golden tests vs unit TDD (3.33)
Golden fixtures (a known month producing expected reports, dealer statements, conformance fixtures) are the outer loop; unit TDD drives the inner rules. Golden red with units green means a tie-out bug; units red with goldens green means a fixture lie.

### Designing scenarios for a module
1. Pull candidate scenarios from each source artifact; flag source rows with none.
2. Per parameter, name partitions from the rule source; pick one representative each.
3. List boundaries from the catalog above; three scenarios per boundary.
4. Build decision tables for interacting rules; drop columns with identical outcomes.
5. Derive state coverage mechanically from the transition table.
6. Add the failure-mode inventory relevant to the module.
7. Write one day-in-the-life E2E per business line from the traces (reused for UAT, seed data, training).
8. Apply pairwise where combinations explode; record the cut.
9. Enter everything in the scenario register with risk rank and target layer; ensure each boundary/partition has seed rows; get the owner's co-sign.

### Test review checklist (3.27 TDD line, 3.33 #9)
- Was the test written first (tests and implementation interleaved in commit order)?
- Does each money-rule test cite its source? Any pending-cpa tag still open?
- Expected values computed from the rule? `isEqualByComparingTo` used?
- Negative tests for the controls present?
- No DB mocks, no randomness, no sleeps, no inline SQL arrange?
- Branch coverage on the posting engine maintained; JaCoCo gate green?

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier inherited from the code under test.
- **Baseline rules that bite hardest here:** §11 (meaningful assertions, deterministic fixtures, negative controls), §10 (gates), §32.3 (evidence levels), AI-CODE-004 (no empty tests), AI-CODE-013 (say what actually ran).
- **Note:** A green run is E2 evidence only when tied to a source revision; until VCS exists (ISS-006), report test results as NOT_RUN or E1.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.08-testing-and-code-quality-skills.md` | Test pyramid, unit discipline, golden accounting cases, mocking judgment, H2, QuarkusTest, JaCoCo, builders, CI, CSV seed packs in full detail | Setting up test layers, coverage, seed packs, or deciding DB vs mock |
| `references/3.33-test-driven-development-skills.md` | Red-green-refactor, test lists, rule-source citations, pending-cpa, naming, where TDD applies, triangulation, refactor step, legacy seams, DoD gates | Starting any rule-bearing class or reviewing test-first practice |
| `references/3.34-tdd-implementation-and-test-infrastructure-skills.md` | Mirror test tree, starter kit, PostingService worked example, money assertions, conventions, pending-cpa mechanics, fast loop, test doubles, infrastructure evolution | Writing the actual test code, builders, loader, or CI test jobs |
| `references/3.36-test-scenario-identification-and-design-skills.md` | Source-derived inventory, partitions, boundaries, decision tables, state coverage, failure modes, E2E, pairwise, scenario register | Deciding which tests should exist for a module or rule |

## Related skills

- `cas-javafx-ui-reports` - TestFX recipe, headless CI, screenshot regression, report render fixtures.
- `cas-posting-engine-accounting` - the posting rules and rule tables under test.
- `cas-ph-tax-bir-compliance` - VAT/withholding/statutory rules and the CPA confirmation loop the tests cite.
- `cas-database-data` - data dictionary CSVs, Flyway, dual-engine DDL the seed packs derive from.
- `cas-business-analysis` - traces, transition tables, CRUDE matrices that generate scenarios.
- `cas-offline-sync-pos` - idempotency, conflicting offline sales, gap-free numbering scenarios.
- `cas-backend-architecture` - Quarkus, contracts, legacy-code seams.
- `cas-release-cicd` - CI gates, `mvn verify`, Maven Wrapper.
- `cas-module-plugins-variants` - module DoD and in-module seed pack discovery.

## Regulatory note

Rates, thresholds and rules used in tests (e.g. VAT at 12%, the 13th-month exemption line, the VAT registration threshold, senior-citizen/PWD discount stacking) must be verified against the current BIR/DTI/agency publication and carried as effective-dated, source-cited rule-table data; tests reference the rule row and stay tagged `pending-cpa` until the CPA confirms. (3.33 #3, 3.36 warnings)
