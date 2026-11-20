# SRS: Phase 1 (Core Books)

System requirements, framework 2.16. Every requirement traces to a business need in `BRD-phase1.md` (BN-nn) and to the framework section it comes from.

| Field | Value |
|---|---|
| Document ID / version | SRS-P1 / 0.1 |
| Status | **DRAFT** (WI-0002, 2026-11-20). Written by Claude Code. **None of these requirements is approved** |
| ID scheme | `REQ-<area>-nnn` (2.16 #3). Areas: SKL skeleton, AUD audit trail, IAM access control, CFG rule tables, NUM numbering, GL ledger, PLG module loader, NFR non-functional |
| Priority | MoSCoW. All phase-1 functional requirements are proposed as **Must**, because P3 fixed the scope |
| CPA status | Requirements marked **pending-cpa** are Tier 4 money rules; they're not final until the external CPA confirms them (5.12 #7) |
| Verification | Every requirement names how it's verified. A requirement with no scenario and no test is flagged (2.16 #7) |

## 1. Functional requirements

| ID | Requirement | Traces to | Source | Verify by | CPA |
|---|---|---|---|---|---|
| REQ-SKL-001 | The desktop client reaches the server only through its REST API | BN-09 | ADR-0002 | Structure test: no JDBC or SQL in client artifacts | — |
| REQ-SKL-002 | Database credentials exist only in server configuration, never in a client artifact or in source | BN-11 | ADR-0002; profile §13 | Structure test + secret scan | — |
| REQ-SKL-003 | Schema changes are applied only by Flyway migrations | BN-04 | 3.52, 3.53 | Empty-database rebuild test | — |
| REQ-SKL-004 | The server exposes a health check | BN-09 | 3.66 | API test | — |
| REQ-AUD-001 | Every state-changing action writes an audit event: actor, timestamp (with UTC offset), correlation ID, event type, before/after where applicable | BN-01 | 3.55–3.57 | Unit + integration tests per event type | — |
| REQ-AUD-002 | Audit events are append-only: the database refuses UPDATE and DELETE on them | BN-01, BN-04 | 3.55; profile §13 | Integration test against the grants | — |
| REQ-AUD-003 | Audit events are written only through `AuditEventWriter` | BN-01 | 3.56 | Structure check (no other writer) | — |
| REQ-AUD-004 | Event types come from a registered list; an unregistered type is refused | BN-01 | 3.55 | Unit test | — |
| REQ-IAM-001 | Authorization is checked on the server for every request; denied by default | BN-02 | 3.61; profile §13 | API tests per endpoint | — |
| REQ-IAM-002 | The permission engine is the only authorization check (no inline role checks) | BN-02 | 3.61 | Structure check | — |
| REQ-IAM-003 | Granting a permission that conflicts under the SoD matrix is refused | BN-02 | 3.59 | Unit tests from the matrix | pending-cpa (matrix content) |
| REQ-IAM-004 | Permission and role changes are audited | BN-01, BN-02 | 3.60, 3.61 | Integration test | — |
| REQ-CFG-001 | Rule values are stored with `effective_from`, `effective_to` and a source citation, and looked up by transaction date | BN-05 | 5.12 #3, 3.23 | Unit tests with dated cases | — |
| REQ-CFG-002 | When no rule row applies, the computation refuses with a reason (fail closed) | BN-05 | 3.23; 5.12 #3 | Negative test | — |
| REQ-CFG-003 | Overlapping effective periods for the same rule key are rejected | BN-05 | 3.23 | Unit test | — |
| REQ-NUM-001 | Registered document numbers are allocated by the server, gap-free and never reused | BN-06 | 3.63; 5.1 | Concurrency + rollback tests | pending-cpa |
| REQ-NUM-002 | A failed transaction doesn't consume a number | BN-06 | 3.63 | Rollback test | pending-cpa |
| REQ-NUM-003 | Offline terminals use number ranges reserved by the server | BN-06 | 3.79, 3.80; ADR-0002 | Sync tests | pending-cpa; **method is G2** |
| REQ-GL-001 | The chart of accounts is a hierarchy with posting and non-posting (header) accounts | BN-08 | 5.12 #2 | Unit tests | pending-cpa (content) |
| REQ-GL-002 | Journal lines post only to active posting accounts | BN-03 | 5.12 #2 | Negative test | pending-cpa |
| REQ-GL-003 | An entry whose debits don't equal its credits can't be saved | BN-03 | 5.12 #4 | Negative tests (BigDecimal) | pending-cpa |
| REQ-GL-004 | Money is held as `BigDecimal` / `DECIMAL(19,2)`; never floating point | BN-03 | template §3 rule 4; cas-database-data (`DECIMAL(19,2)`) | Structure check + DDL lint | — |
| REQ-GL-005 | The entry, its lines, its audit event and its number commit in one transaction, or none do | BN-01, BN-03, BN-06 | template §3 rule 2 | Failure-injection test | — |
| REQ-GL-006 | Posted entries can't be edited or deleted; a correction is a reversal entry linked to the original | BN-04 | profile §13; 1.17 | Negative test + reversal test | pending-cpa |
| REQ-GL-007 | Posting the same request twice (same idempotency key) produces one entry | BN-03 | 3.63; 3.79 | Retry test | — |
| REQ-GL-008 | Periods move open → soft-closed → locked; posting into a locked period is refused | BN-07 | 1.17 | State-transition tests | pending-cpa |
| REQ-GL-009 | Changing the lock date requires two approvals and is audited | BN-07 | 1.17 | Integration test | pending-cpa |
| REQ-GL-010 | The trial balance for a period lists every posting account with its balance, and total debits equal total credits | BN-08 | 1.17 | Seeded integration test | pending-cpa (presentation) |
| REQ-PLG-001 | Modules are discovered from manifests only, never by classpath scanning | BN-09 | 3.71 #1 | Loader tests | — |
| REQ-PLG-002 | A missing dependency or a cycle refuses startup, naming the module | BN-09 | 3.71 #2 | Negative loader tests | — |
| REQ-PLG-003 | A failing load stage leaves the module's money paths refused | BN-09 | 3.71 #5 | Negative loader tests | — |

## 2. Non-functional requirements (2.16 #4, #5)

| ID | Requirement | Class | Source | Verify by |
|---|---|---|---|---|
| REQ-NFR-001 | Every screen is ≤ 2 clicks from home; money screens ≤ 1 | Usability | NT-01 (APR-0002) | Reachability test (hard gate) |
| REQ-NFR-002 | Line coverage ≥ 80% on service packages | Maintainability | NT-03 (APR-0002) | JaCoCo check (hard gate) |
| REQ-NFR-003 | Performance budgets | Performance | NT-05 | **NOT YET BASELINED**: set from first measurements (§16) |
| REQ-NFR-004 | Pool sizes and timeouts | Reliability | NT-04 | **NOT YET BASELINED** |
| REQ-NFR-005 | POS selling continues during a server outage, with no numbering gaps on sync | Availability, offline | ADR-0002; 3.79 | Brownout tests (phase 2, POS) |
| REQ-NFR-006 | Books and audit records retrievable for the retention period in `docs/registers/data-classification.md` §4 (5-year floor; 10-year policy proposed), stored with off-site backups in the Philippines, exportable in a non-proprietary format | Compliance | RA 11976 Sec. 33; RR 9-2009 | Restore drill; **method depends on G6** |
| REQ-NFR-007 | Personal data handled per its classification | Security, privacy | RA 10173; `docs/registers/data-classification.md` | Review + tests per control |
| REQ-NFR-008 | Security verification at OWASP ASVS level chosen in 3.91 | Security | 3.91 | Security lints + pentest before accreditation |
| REQ-NFR-009 | Dates and money shown in en-PH format, Asia/Manila time zone | Usability | cas-javafx-ui-reports | UI tests |

**NFR coverage check (2.16 #5):** performance, security, availability/offline, usability, maintainability and compliance each have at least one row. Two are not yet baselined (REQ-NFR-003, -004), as §16 requires.

## 3. Open questions
- G2 decides the method behind REQ-NUM-001…003.
- G3 (invoice vs. official receipt) may change which documents REQ-NUM covers.
- G4 may add entity and branch dimensions to REQ-GL-001.
- The test scenarios for each requirement (3.36) are not written yet.
