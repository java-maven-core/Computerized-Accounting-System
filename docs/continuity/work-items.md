# CAS Work Items

This is the work-item register (COMMON_STANDARDS §7, §31.1). It serves until the GitHub Issues tracker exists (PROP-0001 P4); each item then moves there with its ID unchanged.

| Field | Value |
|---|---|
| Status of this register | WI-0001 and WI-0002 record work already done. **WI-0003 to WI-0019 are the approved work-item map** (APR-0008, project owner, 2026-11-20): their scope, dependencies, order and acceptance criteria are confirmed. Approving the map doesn't approve Tier 4 content (rates, the chart of accounts, posting rules, the SoD matrix, numbering): those still need the external CPA or the named approvers inside each item, and stay BLOCKED until then |
| Sources | Phase-1 scope (PROP-0001 P3, APR-0001); ADR-0001 (core build order); ADR-0002 (client + server); `REPO-MAP.md` (APR-0006); requirements in `docs/requirements/SRS-phase1.md` |
| Status dimensions | Kept separate (§5): **lifecycle** (NOT_STARTED, READY, IN_PROGRESS, BLOCKED, DONE, DEFERRED, CANCELLED) and **approval** (NOT_REQUIRED, PENDING, APPROVED, REJECTED) are different fields. DONE needs current evidence for every acceptance criterion (§23) |
| Risk tiers | From `docs/project-profile.md` §6. Tier 4 items are **BLOCKED** until the external CPA is named (APR-0001 condition) |

## Summary

| ID | Title | Tier | Depends on | Lifecycle | Approval |
|---|---|---|---|---|---|
| WI-0001 | Governance foundation: adopt the standards, record the decisions | 1 | — | IN_PROGRESS | partly APPROVED (APR-0001…0006) |
| WI-0002 | Close documentation gaps, groups A and B | 1 | WI-0001 | IN_PROGRESS | PENDING (owner review of the drafts) |
| WI-0003 | Move `cas-desktop/` into the `REPO-MAP.md` layout (ISS-012) | 2 | WI-0001 | READY | APPROVED (APR-0008); the detailed migration plan is confirmed before files move |
| WI-0010 | Walking skeleton: client → server → database, end to end | 3 | WI-0003, G6 for hosting only | NOT_STARTED | APPROVED (APR-0008) |
| WI-0011 | Audit-trail writer (EATM core) | 3 | WI-0010 | NOT_STARTED | APPROVED (APR-0008) |
| WI-0012 | Access control (IAM permission engine) | 4 (permission model, SoD) | WI-0011 | BLOCKED (CPA, role names) | APPROVED (APR-0008) |
| WI-0013 | Effective-dated rule tables | 3 (mechanism); 4 (any rate content) | WI-0011 | NOT_STARTED | APPROVED (APR-0008) |
| WI-0014 | Chart of accounts | 4 | WI-0012, WI-0013 | BLOCKED (CPA; G4 legal/tax profile) | APPROVED (APR-0008) |
| WI-0015 | Document numbering service | 4 | WI-0011 | BLOCKED (G2; CPA) | APPROVED (APR-0008) |
| WI-0016 | Journal entry and posting engine | 4 | WI-0012, WI-0014, WI-0015 | BLOCKED (CPA) | APPROVED (APR-0008) |
| WI-0017 | Accounting periods: open → soft-closed → locked | 4 | WI-0016 | BLOCKED (CPA) | APPROVED (APR-0008) |
| WI-0018 | Trial balance | 3 | WI-0016 | NOT_STARTED | APPROVED (APR-0008) |
| WI-0019 | Module loader (plug contract) | 3 | WI-0011, WI-0012, plug-contract ADR | NOT_STARTED | APPROVED (APR-0008) |

The ordering follows ADR-0001: skeleton → audit trail → access control → GL/journal → module loader. Rule tables, numbering and periods sit inside the GL step.

---

## WI-0001: Governance foundation

| Field | Value |
|---|---|
| Outcome | The project runs under COMMON_STANDARDS v1.1.0 with the CAS framework as a conditional extension, with its decisions, roles, tools and continuity recorded |
| Scope in | Project profile; CLAUDE.md; the 14 skills; PROP-0001 decisions; git, Maven Wrapper, JDK 21; ADRs 0001–0003; REPO-MAP; developer setup guide; skill trigger evals |
| Scope out | Any product code; Tier 4 rules |
| Owner / approver | Claude Code (author) / Marlon Sayson, project owner |
| Acceptance criteria | 1. Profile adopted (APR-0001): **PASS**. 2. P1–P7 decided: **PASS**. 3. G1 decided (APR-0005): **PASS**. 4. Repo map approved (APR-0006): **PASS**. 5. Remaining §5 role names supplied: **BLOCKED** (owner). 6. P8, P9 and G2–G12 decided: **BLOCKED** (owner) |
| Evidence | `docs/proposals/PROP-0001-adoption-and-gaps.md` (APR records); commits `ebbd708`…`544fe83`; `docs/continuity/checkpoints.jsonl` CP-0001…CP-0016 |
| Blockers | Role names; open decisions G2–G12 |
| Created / updated | 2026-11-16 / 2026-11-20 (record written retroactively; the ID was used from CP-0001) |

## WI-0002: Close documentation gaps, groups A and B

| Field | Value |
|---|---|
| Outcome | Stale statements corrected (group A), and the records COMMON_STANDARDS requires before substantial building exist as drafts (group B) |
| Scope in | A: profile status banner, template build section, this register, developer-setup server note. B: requirements (BRD, SRS), work items, risk register, deviation register, data classification, operating procedures, conformance suite |
| Scope out | Group C of the gap analysis (README, module map, ADRs, glossary, threat model, doc-pack register, templates, `tools/skills/`) |
| Owner / approver | Claude Code (author) / Marlon Sayson (requested "fix Groups A and B", 2026-11-20) |
| Acceptance criteria | 1. No document states P4–P7 or G1 as undecided. 2. Every record path in profile §10 exists. 3. Each new record states its status (DRAFT/PROPOSED) and its approver. 4. No business rule, rate, name or approval is invented (§29, AI-CODE-002). 5. Conformance fixtures parse as JSON. 6. Checkpoint appended |
| Evidence | Commit for WI-0002; CP-0017 |
| Blockers | None for the drafting; owner review for approval |

## WI-0003: Move `cas-desktop/` into the repo-map layout

| Field | Value |
|---|---|
| Outcome | Today's skeleton lives where `REPO-MAP.md` §7 says: shell in `platform/cas-core-client`, launcher in `apps/cas-client-app`, `Account` DTO in `cas-core-contract`; root aggregator pom |
| Scope in | Moving files (IDE refactor, 3.28 #5), the multi-module Maven build, fixing ISS-013 (GridPane import) and formatting the moved files (ISS-005), so the QUICK CHECK passes |
| Scope out | Any server code (WI-0010); new screens |
| Owner / approver | Developer / project owner |
| Acceptance criteria | 1. `./mvnw spotless:check compile` PASS from the repo root. 2. `javafx:run` shows the Journal Entry screen (observed, with a screenshot as evidence). 3. No file left in the old layout. 4. `DEVELOPER-SETUP.md` and `CLAUDE.md` build lines updated in the same change |
| Blockers | None for starting. Before any file moves, Claude presents the step-by-step migration plan for the owner's confirmation (3.28 #5) |

## WI-0010: Walking skeleton

| Field | Value |
|---|---|
| Outcome | The thinnest end-to-end path through the approved architecture: a desktop client calls the Quarkus server, which reads from and writes to the database through Flyway-managed schema (3.40 increment zero) |
| Requirements | REQ-SKL-001…004 |
| Scope out | Business features; production hosting (G6) |
| Acceptance criteria | 1. Server health endpoint answers over the API. 2. The client shows a server-provided value. 3. The client holds no SQL and no DB credentials (checked by a structure test). 4. One Flyway migration applies on an empty H2 database in a test. 5. The QUICK CHECK and WORK-ITEM gates PASS with real tests |
| Blockers | Stack versions (Quarkus, PostgreSQL) to be fixed in the compatibility matrix (3.92) as part of this item |

## WI-0011: Audit-trail writer

| Field | Value |
|---|---|
| Outcome | `AuditEventWriter`, the only path for writing audit events, with an append-only audit store (3.55–3.57) |
| Requirements | REQ-AUD-001…004 |
| Acceptance criteria | 1. Append-only: UPDATE and DELETE on the audit table are refused (test). 2. Every event carries actor, time, correlation ID and event type from a register. 3. A raw insert outside the writer fails a structure check. 4. JaCoCo ≥ 80% on the service package (NT-03) |

## WI-0012: Access control

| Field | Value |
|---|---|
| Outcome | The permission engine, the only authorization check, enforced on the server (3.59–3.61) |
| Requirements | REQ-IAM-001…004 |
| Acceptance criteria | 1. Every server endpoint denies by default without a granted permission (test). 2. Permission changes write audit events through WI-0011. 3. SoD conflicts from the matrix are refused. 4. The SoD matrix and role model are approved by the named approvers |
| Blockers | Tier 4 (permission model, SoD matrix): approvers not named |

## WI-0013: Effective-dated rule tables

| Field | Value |
|---|---|
| Outcome | The rule-table mechanism: rule type, value, `effective_from` / `effective_to`, source citation; lookups by transaction date; fail-closed when no row applies (3.23, 5.12 #3) |
| Requirements | REQ-CFG-001…003 |
| Acceptance criteria | 1. A lookup for a date with no effective row refuses with a reason (test). 2. Overlapping effective periods for the same rule are rejected. 3. Every row requires a source citation. 4. **No real rate is loaded** under this item: content is Tier 4 and needs the CPA |

## WI-0014: Chart of accounts

| Field | Value |
|---|---|
| Outcome | The account hierarchy, served by the server and shown in the client's tree screen |
| Requirements | REQ-GL-001, REQ-GL-002 |
| Blockers | The COA content is Tier 4 and needs the CPA (5.12 #2, #7). Its structure depends on G4 (one company or several; VAT status) |

## WI-0015: Document numbering service

| Field | Value |
|---|---|
| Outcome | Gap-free, non-reusable document numbers allocated by the server (3.63; profile §13 non-waivable) |
| Requirements | REQ-NUM-001…003 |
| Blockers | G2 (allocation method) undecided; reserve size NT-06 not baselined; Tier 4 |

## WI-0016: Journal entry and posting engine

| Field | Value |
|---|---|
| Outcome | `PostingService` on the server: validate balance, save the entry and lines in one transaction, write the audit event, allocate the number. Posted entries are immutable; corrections are reversals |
| Requirements | REQ-GL-003…007 |
| Blockers | Tier 4: CPA |

## WI-0017: Accounting periods

| Field | Value |
|---|---|
| Outcome | The period state machine open → soft-closed → locked, governing posting rights (1.17) |
| Requirements | REQ-GL-008, REQ-GL-009 |
| Blockers | Tier 4: CPA; the lock date is a dual-approval parameter (1.17), so its approvers must be named |

## WI-0018: Trial balance

| Field | Value |
|---|---|
| Outcome | A read-only trial balance per period from posted entries, through the read-only reporting route |
| Requirements | REQ-GL-010 |
| Acceptance criteria | 1. Total debits equal total credits for any period (test over seeded data). 2. Reads use the read-only route. 3. The figures tie to the posted journal lines |

## WI-0019: Module loader

| Field | Value |
|---|---|
| Outcome | The loader that discovers modules from manifests, orders them by dependency, and runs the staged, fail-closed load (3.69–3.72; `REPO-MAP.md` §3) |
| Requirements | REQ-PLG-001…003 |
| Blockers | The plug-contract ADR (manifest schema v1, `ModulePlug` shape; 3.69 #9) must be accepted first |
