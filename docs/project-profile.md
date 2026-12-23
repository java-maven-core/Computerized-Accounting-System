# CAS Project Profile

This is the project profile required by COMMON_STANDARDS v1.1.0 §1 and §31.1. It maps the CAS skills framework (v2.93, delivered as the `.claude/skills/cas-*` skills) onto the baseline as this project's **application/software extension** (§19, §36).

> **Status: ADOPTED-CONDITIONAL** (APR-0001, 2026-11-16; see `docs/proposals/PROP-0001-adoption-and-gaps.md`). The project owner confirmed P1–P3: role holders by position, conditional adoption, and phase-1 scope. **Conditions:** Tier 4 work is BLOCKED until the external CPA is named, and **role holders' names are still pending**. Under §29, Claude does not fill in names or approvals.
>
> **Decision state (2026-11-20):**
> - **Decided:** P1–P7 (APR-0001…0004); G1 (APR-0005: ADR-0002, client + server); the repo map (APR-0006).
> - **Open:** P8 (on hold); P9 (partly done through the trigger evals); G2–G12.
> - The full list with dates is in `docs/proposals/PROP-0001-adoption-and-gaps.md`.

---

## 0. Adoption record (§35, §37)

| Field | Value |
|---|---|
| project_id | `CAS` |
| standard_version / standard_hash | 1.1.0 / `66a7e8bdf3c1b0cd4ec337a432c0de34cc8734856dc9bf5acc308960850f81aa` |
| extensions | `cas-skills-framework` v2.93 / `9b44e8bd4869b1909167a50b02bb8701fe2be3f7822b62b2ed2fb5e2351a46a6` (source `Skills for Developing a Computerized Accounting System.md`), rendered as 14 skills in `.claude/skills/` |
| extension compatibility | written for the baseline v1.1.0; the framework predates the baseline and does not cite it. The crosswalk in §8 is the reconciliation |
| adoption_status | `ADOPTED-CONDITIONAL`. Condition: Tier 4 work BLOCKED until the external CPA is named |
| adopted_by / adopted_at / approval_id | Marlon Sayson (project owner) / 2026-11-16T11:48:06+08:00 / APR-0001 (PROP-0001 P2) |
| risk_tier (project) | **TIER 4 — CRITICAL** (regulated financial books of accounts under BIR accreditation; see §6) |
| conformance result | NOT_RUN. No conformance suite exists yet (§22) |
| next review date | 2027-02-14 (90 days; PROP-0001 P2) |

**Authority of the skills (§34.1).** Under APR-0001 the `cas-*` skills are **approved project-specific standards (level 5)**. The adoption is conditional, so skill rules that govern Tier 4 work can't be acted on until the CPA is named. Their `references/` text has authority only for the craft rules. Statements of Philippine law or tax in them are *secondary* sources and always yield to the current primary BIR or agency publication (level 2).

---

## 1. Identity (§1 items 1–3)

| Field | Value |
|---|---|
| Name | Computerized Accounting System (CAS) |
| Purpose | One BIR-accreditable CAS serving a multi-line Philippine enterprise: motorcycles, mobile phones and appliances retail; logistics and distribution; marketing; a hotel and restaurant; a central commissary |
| Defining constraint | No in-house accountant. The system implements PH accounting and tax rules from government sources, and an external CPA validates them (skills: cas-posting-engine-accounting, 5.12) |
| Project types | Software (primary); workflow/operations (branch, cashier and close procedures); data (reporting/BI) |
| Phase-1 scope (PROP-0001 P3, confirmed) | Walking skeleton, audit-trail writer, access control, chart of accounts, effective-dated rule tables, journal entry and posting engine, period open/soft-close/lock, trial balance |
| Exclusions (PROP-0001 P3, confirmed) | For now: live e-invoice transmission to BIR (design stays ready for it); BI/Power BI; the seven business-line modules (phase 2 onward). These are recorded deferrals, not dropped scope |
| Intended users | Cashiers, branch managers, accounting/finance staff, HR/payroll, the owner, the external CPA, auditors, BIR examiners (role matrix: cas-project-governance, section 7) |
| Accountable decision-maker | Marlon Sayson, project owner (PROP-0001 P1) |

---

## 2. Authority map (§3)

| Claim | Authoritative source | Notes |
|---|---|---|
| PH tax and accounting law, rates, forms, deadlines | Current BIR RR/RMC/RMO, SEC/FRSC, SSS/PhilHealth/Pag-IBIG, NPC publications | Framework sections 5.x are secondary and contain known errors (§12) |
| Accounting policies | Accounting policies memo, signed by the external CPA | Does not exist yet (5.12 #7, #10) |
| Process standard for AI-assisted work | `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` | Pinned in §0 |
| Domain, stack and module design rules | `.claude/skills/cas-*` (framework v2.93) | Level 5 (APR-0001; conditional) |
| Legacy jdk21 module standards | `.claude/skills/cas-ui-and-coding-standards/` (unpacked from `cas-ui-and-coding-standards.skill`, sha256 `103e511d85ec71338c8d663736027bc59def80593e1992b5cd47896d62e1d03c`; the zip was deleted on request after unpacking, 2026-12-07) | **Scoped to the legacy jdk21 repos only** (appdriver-*, login, cas-app and the cas-* modules listed in the skill); no authority over the new build, where the framework skills govern. Scoping chosen in session 2026-12-07; **owner approval pending** (no APR yet). Conflicts with the framework skills are intentional and listed in the skill's scope note |
| Implementation | Source tree (`cas-desktop/`, future modules) under git, branch `main` | Local repository only (not pushed). `legacy/` is excluded: 19 separate repositories (reference snapshots of the jdk21 modules; assessed in `docs/evidence/LEGACY-SKILL-ASSESSMENT-2026-12-07.md`). **Exception:** `legacy/cas-po` is writable for WI-0020, allowed by the project owner 2026-12-08 (APR-0009); `legacy/cas-security` and `legacy/cas-app` too for WI-0020's User Manager work (APR-0010, 2026-12-08); legacy/appdriver-base only for the Tab-key loop fix in CommonUtils.traverseFocus (APR-0011, owner in chat 2026-12-08: "Yes, fix them", then chose the appdriver-base fix over editing ~60 handlers in six modules); `legacy/cas-porc` for WI-0021 industry Purchase Receiving (APR-0013, owner in chat 2026-12-14: "Yes, allow cas-porc"); `legacy/cas-poqt` for WI-0022 Internal Request (APR-0014, owner in chat 2026-12-22: "Yes, approve cas-poqt"); `legacy/cas-poqt` (quotation part) and `legacy/cas-po` (quotation lookup and order limit) for WI-0023 Supplier Quotation (APR-0016, owner in chat 2026-12-22: "Yes, approve both"); `legacy/cas-po` for WI-0024 PO Cancellation (APR-0017, owner in chat 2026-12-22: "Use your recommendations"); the user commits there, Claude does not |
| Requirements, contracts, decisions | BRD/SRS (2.16), module contracts (3.32), ADRs (3.14) in `docs/adr/` | ADR-0001 (core bootstrap order) and ADR-0002 (client + server architecture) accepted; ADR-0003 (per-branch DB) a documented alternative; phase-1 BRD/SRS **drafted** (`docs/requirements/`, WI-0002, unsigned); no module contracts yet |
| Verification | Build/test output with evidence records (§7) | Runnable via the Maven Wrapper since commit `c1cb900` |
| Continuity | `docs/continuity/` (§10) | Defined by this profile |

---

## 3. Technology stack (§1 item 4, §36.1)

Versions marked **pom** were read from `cas-desktop/pom.xml` on 2026-11-16. Versions marked **framework** are the framework's chosen stack and have not yet been verified as installed. The stack compatibility matrix (cas-release-cicd, 3.92) will own them.

| Component | Version | Source |
|---|---|---|
| Java (target) | 21 (`maven.compiler.release`) | pom |
| JavaFX / AtlantaFX / ControlsFX | 21.0.4 / 2.1.0 / 11.2.1 | pom |
| JUnit Jupiter / H2 | 5.10.2 / 2.2.224 | pom |
| Surefire / JaCoCo / Spotless | 3.2.5 / 0.8.12 / 2.43.0 | pom |
| Quarkus backend, PostgreSQL (production), MySQL (alternative), SQLite (offline terminals), Flyway, JasperReports, TestFX, AssertJ | UNKNOWN | framework (3.7, 3.15, 3.67, 3.30, 3.35); not in pom |
| JDK used by the build | **Temurin 21.0.13+9, system-wide** at `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot` (MSI, `ADDLOCAL=FeatureMain`: no PATH entry, no machine `JAVA_HOME`). Selected by **user `JAVA_HOME`**, which Maven runs on, and by `~/.m2/toolchains.xml`, which compiles and tests on it (APR-0004). The portable copy used under APR-0003 was removed | observed |
| Local default JDK (`java` on PATH) | 25.0.1 (unchanged by owner decision) | observed |
| Python (tooling only, not part of the product) | 3.12.10 (`C:\Users\User\AppData\Local\Programs\Python\Python312`) + PyYAML 6.0.3 (user scope); used for the skill-creator tools | observed |
| Maven | **3.9.16** via the Maven Wrapper 3.3.4 (`cas-desktop/mvnw`, only-script, distribution SHA-256 pinned) | wrapper properties |
| maven-toolchains-plugin | 3.2.0 | pom |

---

## 4. Selected extensions and applicability (§19, §27, §36)

| §36 profile | Selected | Covered by |
|---|---|---|
| 36.1 Application/software | Yes | all `cas-*` skills |
| 36.5 Workflow/operations | Yes | cas-industry-domains (branch/cashier ops), cas-posting-engine-accounting (close), cas-business-analysis (state machines) |
| 36.2 Data/ML | Partial: data only, no ML | cas-database-data (4.1 BI, 4.2 MDM, 4.3 KPI) |
| 36.3 Infrastructure/DevOps | Yes | cas-release-cicd, cas-offline-sync-pos (networking) |
| 36.4 Research/content | Yes, for regulatory research | cas-business-analysis (2.4, 2.5), cas-ph-tax-bir-compliance (5.13) |

The **§27 engineering areas** are all applicable to this project. The table below gives each area's controls; the owner of every area is UNKNOWN until §5 is filled in.

| §27 area | Controls |
|---|---|
| 1. Requirements | cas-business-analysis |
| 2. Architecture | cas-backend-architecture |
| 3. Interfaces | cas-backend-architecture (3.10, 3.32) |
| 4. Code quality | cas-release-cicd (3.9), cas-project-governance (3.27) |
| 5. Tests | cas-testing-tdd, cas-javafx-ui-reports (3.35) |
| 6. Security | cas-security-observability, cas-audit-trail-iam |
| 7. Data correctness | cas-posting-engine-accounting, cas-database-data, cas-offline-sync-pos |
| 8. Reliability | cas-database-data (3.63–3.66), cas-offline-sync-pos |
| 9. Observability | cas-security-observability (3.85) |
| 10. Performance | cas-backend-architecture (3.13) |
| 11. Accessibility/usability | cas-javafx-ui-reports |
| 12. Operations | cas-release-cicd (3.86–3.90) |
| 13. Documentation | cas-project-governance (3.41, 3.42), cas-database-data (4.4) |
| 14. Build/supply chain | cas-release-cicd (3.92) |

---

## 5. Decision rights (§29)

Holders below were confirmed **by position** under APR-0001 (PROP-0001 P1). The **Name** column stays `PENDING` until the project owner supplies names, and a role's approvals aren't valid until its holder is named (§29).

| Role | Holder (position, confirmed) | Name | Notes |
|---|---|---|---|
| Accountable project/product owner | Project owner | Marlon Sayson | |
| Technical/architecture owner | Project owner, until a second developer joins | Marlon Sayson | Single-developer adaptation (3.27 #7) |
| Security owner | Project owner, plus an **external pentest before BIR accreditation** | Marlon Sayson | Pentest vendor and budget pending (G12) |
| Privacy/data-protection owner (DPO, RA 10173) | A company officer **outside IT** (e.g. HR or compliance head) | Michael Cuison | Named by the project owner 2026-11-20. Registration of the DPO with the NPC (Circular 2022-04) not yet confirmed |
| Data owner and migration approver | Company finance head | Rex Adversalo | Named by the project owner 2026-11-20 |
| **Accounting-rule approver (external CPA)** | External CPA, **to be engaged** | PENDING | Domain veto on money rules (5.12 #7). **Until named, all Tier 4 work is BLOCKED** |
| Test/quality approver | External CPA for money rules; project owner for everything else | CPA: PENDING; everything else: Marlon Sayson | |
| Release/deployment authority | Company management (owner or general manager), not the developer | PENDING | Also owns the accredited-version tag (5.1, 3.86) |
| Emergency-change authority | Release authority, with the project owner carrying the change out | Authority: PENDING (release authority); carried out by Marlon Sayson | |
| Risk-tier classifier and dispute resolver (§28) | Project owner classifies; disputes go to the accountable owner | Marlon Sayson | |
| Module process owners / SMEs | Operations head of each business line | PENDING | One per module (6.5) |
| Escalation and tie-break path | UNKNOWN: not part of P1 | — | Needs its own decision |

**Separation of duties:** the person who authors a money rule or migration must not be its only approver. The framework's SoD conflict matrix (3.59) governs application users; this rule governs project roles.

---

## 6. CAS risk tiers (§28)

The higher tier wins. The classifier in §5 may raise a tier, and any lowering needs a recorded rationale.

| Tier | CAS work that falls here |
|---|---|
| **4 — CRITICAL** | Tax and statutory computation rules (VAT, withholding, SSS/PhilHealth/Pag-IBIG); posting rules and the chart-of-accounts mapping; period lock/close; BIR books of accounts and report formats; gap-free invoice/OR numbering; accreditation artifacts and the accredited release tag; production migrations of ledger data; IAM permission model and SoD matrix |
| **3 — HIGH** | Any code that posts to the GL or computes money; authentication and authorization; audit trail; schema migrations; offline sync and conflict resolution; personal data (customers, employees); releases to branches; external integrations (banks, e-wallets, BIR e-invoicing) |
| **2 — MODERATE** | Non-money screens and reports, navigation, master-data maintenance screens, internal tooling, help content |
| **1 — LOW** | Docs-only changes, isolated refactors with no behaviour change, local developer tooling |

The minimum controls are those in §28. At Tier 4, AI-generated work needs qualified domain review (CPA for money rules) and independent verification, and **AI never provides final approval**.

---

## 7. Gates and verification commands (§10)

Run every command from `cas-desktop/` (`./mvnw` in Git Bash, `.\mvnw.cmd` in PowerShell). **Maven itself must run on JDK 21.** Since APR-0004 that's the default, because user `JAVA_HOME` points to the system Temurin 21. Terminals opened **before** `JAVA_HOME` was set must be restarted. Toolchains compile and test on 21 regardless, but Spotless runs inside Maven's own JVM and still crashes if Maven is run on JDK 25 (ISS-009).

| Gate | Checks | Command | Last result (2026-11-16, Windows 11, Maven 3.9.16, system Temurin 21.0.13 via user `JAVA_HOME`; same results at `c1cb900` and after APR-0004) |
|---|---|---|---|
| QUICK CHECK | Format plus compile | `./mvnw spotless:check compile` | **FAIL**: compile PASS (4 files, release 21, toolchain JDK 21); `spotless:check` FAIL, 4 starter files not formatted (ISS-005) |
| WORK-ITEM GATE | Focused tests and acceptance criteria | `./mvnw test` | **NOT_RUN**: "No tests to run". Not a PASS (AI-CODE-004) |
| INTEGRATION GATE | Integration tests, coverage | `./mvnw verify` | **NOT_RUN**: JaCoCo report and check skipped for lack of execution data. The pom's check is a 50% bundle-wide line minimum, which doesn't yet match NT-03 (80% on service packages); aligning it is P8 |
| RELEASE GATE | §33 go/no-go plus the framework's rollout gate (3.89) | UNKNOWN: no pipeline yet | NOT_RUN |

Each gate result is recorded with the revision, environment, command and outcome. These results are E2: they're tied to commit `c1cb900`, but nobody has re-run them independently.

---

## 8. Rule-ID crosswalk: COMMON_STANDARDS ↔ CAS framework

Framework rules are cited as `section #item` (for example `3.52 #4`). Project-level requirements use `REQ-<module>-nnn` (2.16) and security requirements use `SEC-` (3.91). Baseline rules keep their own IDs. A project rule that **strengthens** a baseline rule is listed beside it here. None weaken one.

| Baseline rule | CAS implementation (skill — sections) |
|---|---|
| §1 Project profile | this file; framework 0 (purpose), 7 (roles), 8 (roadmap) |
| §2 Precedence | CLAUDE.md layer table; law outranks the framework's 5.x text |
| §3 Evidence, STALE | evidence packs: cas-audit-trail-iam 3.58/3.62, cas-offline-sync-pos 3.83, cas-release-cicd 3.90 |
| §4 Continuity | §10 of this file; framework registers mapped there |
| §5 / §32.2 Status | §9 of this file |
| §7 Work breakdown | cas-business-analysis 2.16 (`REQ-` IDs), cas-project-governance 3.37/3.38 (story state machine) |
| §8 Change control, decisions | ADRs (cas-backend-architecture 3.14); change through the door (2.16) |
| §9 Contracts | cas-backend-architecture 3.10, 3.32; adapters at boundaries 3.68 |
| §11 Testing | cas-testing-tdd 3.8, 3.33, 3.34, 3.36; government worked examples as tests (5.12 #6) |
| §12 Security, privacy, integrity | cas-security-observability 3.91 (ASVS L1/L2); cas-audit-trail-iam; cas-ph-tax-bir-compliance 5.6 |
| §13 Migrations | cas-database-data 3.52–3.54; cas-release-cicd 3.87/3.89 (pipeline-only, forward-fix) |
| §14 Queues, retries, idempotency | cas-offline-sync-pos 3.79–3.83 (outbox, unique-constraint dedup); cas-database-data 3.63 (idempotent-only retry) |
| §15 Dependencies, reproducibility | cas-release-cicd 3.92 (compatibility matrix, Enforcer), 3.11 |
| §16 Performance | cas-backend-architecture 3.13; numeric targets recorded as decisions (§11 of this file) |
| §17 Documentation, glossary | cas-project-governance 3.41/3.42; cas-business-analysis 2.6 (word register); cas-database-data 4.4 |
| §18 Usability | cas-javafx-ui-reports 3.17, 3.29, 6.9 |
| §20 Stop conditions | strengthened: an unknown rate or rule causes fail-closed refusal (5.12 #3, 3.23) |
| §22 Conformance suite | NOT YET BUILT (§12 of this file) |
| §23 Definition of Done | strengthened by module DoD lines: EATM, IAM, plug-in, navigation, sync, release (3.56, 3.61, 3.72, 3.77, 3.82, 3.89) |
| §26 AI-CODE-001 inspect before editing | cas-project-governance 3.44/3.45 (cross-producer cohesion: reuse existing engines and vocabulary) |
| §26 AI-CODE-002 no invented behaviour | 5.12 #1/#3 (rules from regulations, as effective-dated data); `pending-cpa` test tag (3.33) |
| §26 AI-CODE-004 no fake completion | 3.22 (plug in only when complete); 3.75 (no hard-coded zeros); 3.33 (rule-cited failing tests) |
| §26 AI-CODE-006 proportionality | 3.14, 3.16 |
| §26 AI-CODE-010 concurrency | 3.63 (isolation per operation class, gap-free number locking), 3.82 |
| §26 AI-CODE-011 security by design | 3.91 (security lints fail the build; threat models as abuse cases) |
| §26 AI-CODE-017 dependency discipline | 3.92 |
| §28 Risk tiers | §6 of this file |
| §29 Decision rights | §5 of this file; CPA lane (cas-project-governance 3.27) |
| §30 Exceptions/waivers | framework deviation register (2.3, 3.43) **must carry the §30 fields**: rule IDs, expiry, compensating controls, approver |
| §33 Release gate | cas-release-cicd 3.86–3.90; the BIR accredited-tag rule (5.1) is an added Tier 4 item |
| §34.3 Multi-agent concurrency | cas-project-governance 6.6 (multi-team), 3.44/3.45 (provenance of LLM-produced code) |

---

## 9. Status mapping (§5, §32.2)

The framework's states are kept as **domain states**. They map onto the baseline's dimensions and never replace them.

| Framework term | Baseline dimension | Maps to |
|---|---|---|
| Coverage verdict `conforms` | Gate result | PASS |
| `conforms-with-registered-deviations` | Gate result | PASS, with exception IDs listed (each exception must be valid under §30) |
| `non-conforming` | Gate result | FAIL (blocks flag-on) |
| `planned` | Gate result | NOT_RUN |
| Variant verdict `diverged` (3.51) | Gate result | FAIL |
| "assumed-conforming" | none | forbidden by both documents |
| Plug state `excluded` / `loaded-disabled` / `loaded-enabled` (3.69) | Runtime configuration | not a work status. Recorded in evidence, never as DONE |
| Release `built → staged → soaking → rolling → verified → closed` (3.88) | Release/deployment state | built/staged = NOT_READY → READY_FOR_APPROVAL; approval is a **separate** APPROVED record; rolling = EXECUTED; failed rollout = ROLLED_BACK; `verified` additionally needs post-release checks PASS (§33) |
| Module lifecycle in the module registry (2.10) | Work lifecycle | registry state must not claim DONE without §23 evidence |
| Accounting period `open → soft-closed → locked` | Domain data state | not a work status |
| Journal `draft / posted / reversed` | Domain data state | not a work status |

---

## 10. Continuity system (§4)

There is no prior system, so this defines a minimal one (§4.1). The framework's registers are **parts of this one system**, not parallel ledgers.

| Record (§31.1) | Location |
|---|---|
| Checkpoint (current), append-only | `docs/continuity/checkpoints.jsonl`. One JSON record per line, and the last line is current. `parent_checkpoint_id` links the chain |
| Session history | the same file (append-only) |
| Work items | `docs/continuity/work-items.md`, until the issue tracker (GitHub Issues, PROP-0001 P4) exists |
| Requirements | `docs/requirements/BRD-phase1.md` (business needs) and `docs/requirements/SRS-phase1.md` (`REQ-` IDs) (2.16) |
| Decisions/ADRs | `docs/adr/` (3.14) |
| Risk register | `docs/registers/risk-register.md` (2.15) |
| Exceptions/deviations | `docs/registers/deviation-register.md` (2.3 / 3.43, with §30 fields) |
| Data classification | `docs/registers/data-classification.md` (§1 item 5, §12, §13) |
| Operating procedures | `docs/operations/procedures.md` (§24: migration, retry/replay, backup, recovery, release) |
| Conformance suite | `docs/conformance/` (§22) |
| Evidence | `docs/evidence/` (reports referenced by `evidence_refs`) |

Records must not contain secrets, tokens or unnecessary personal data (§34.2). All the paths above exist since 2026-11-20 (WI-0002). The records in them are drafts unless their own status line says otherwise.

---

## 11. Numeric targets (§16): decided under APR-0002 (PROP-0001 P6)

These framework numbers are **project choices, not universal truths**. Decided 2026-11-16 by Marlon Sayson:

| ID | Target | Source | Decision | Enforcement |
|---|---|---|---|---|
| NT-01 | Navigation depth: every screen ≤ 2 clicks from home, money screens ≤ 1 | 3.74 | **Hard gate** | Navigation reachability test (3.77). FAIL blocks merge |
| NT-02 | Controller size about 150 lines → extract a ViewModel | 3.6, 3.35 | **Review trigger, not a hard fail** | Flagged in review (3.27); a deviation needs a one-line rationale |
| NT-03 | JaCoCo line coverage **≥ 80% on service packages** | 3.34 | **Hard gate** on service packages only | `mvn verify` JaCoCo check (after P4). Coverage alone doesn't prove correctness (§11) |
| NT-04 | Connection-pool sizes and timeouts | 3.63 | **NOT YET BASELINED.** Set from the first measured transaction budgets | none until measured |
| NT-05 | Performance budgets | 3.13 | **NOT YET BASELINED** | none until measured |
| NT-06 | Offline numbering reserve size | 3.79/3.80 (no size fixed) | **NOT YET BASELINED.** Set from measured per-terminal volume; Tier 4 | none until measured |

A NOT YET BASELINED target is not a gate, and must not be presented as verified performance (§16).

---

## 12. Known issues, open decisions, blockers

| ID | Item | Impact | Status |
|---|---|---|---|
| ISS-001 | Framework 5.2 and 5.12 name **2551Q** as the VAT return. 2551Q is the percentage-tax return; the quarterly VAT return is believed to be **2550Q**. Verify against bir.gov.ph | Tier 4 report mapping would be wrong | **RESOLVED** in framework v2.93 (APR-0002): corrected in 2.3, 5.2, 5.12, 5.13. Primary BIR text (RMC 68-2024) still to be confirmed before rule-table encoding |
| ISS-002 | Bootstrap order of EATM vs IAM is inconsistent across 3.57, 3.60 and 3.70 | Build order of the core components | **RESOLVED** by ADR-0001 (audit trail before access control). Framework 3.70 text still shows the old order; follow-up erratum pending |
| ISS-003 | Cross-reference errors in the source: 4.4→3.15 #6 (should be #2); release sections→3.10 (should be 3.9); 3.37/3.38→3.27 #6 (should be #7); 2.15→6.5 #3 (should be #8); 3.90→3.80 #2 (should be 3.80 #6 / 3.83 #7) | Misleading citations | **RESOLVED** in v2.93. Actual locations turned out to be 3.86/3.87 (not 3.87/3.89) and also 2.10 and 2.15 for 6.5 #8, plus 2.15 cutover→1.16 / 6.5 #6. 2.9's "6.5 #3" was correct and was kept |
| ISS-004 | Module documentation pack counted as both 10 and 11 artifacts (3.41/3.42); typos "audit-trial" (3.58) and "BurP" (3.19) | Minor | **RESOLVED** in v2.93 |
| ISS-005 | `cas-desktop` gaps: hard-coded FXML labels (3.29), a 260-line controller (3.6), no AssertJ/TestFX, no `src/test`; **all 4 Java files fail `spotless:check`**; the JaCoCo check (50% bundle) doesn't match NT-03 | Doesn't meet the UI, testing and format rules; the QUICK CHECK fails | OPEN: fix in P8 |
| ISS-006 | No version control; Maven and `mvnw` absent; local JDK 25 vs target 21 | No gate could run | **RESOLVED** by P4 (APR-0003): git at `ebbd708`/`c1cb900`, Maven Wrapper 3.9.16, Temurin JDK 21 via toolchains |
| ISS-009 | Spotless 2.43.0 / google-java-format 1.19.2 crashes (`NoSuchMethodError` in `javac` internals) when Maven runs on JDK 25. Toolchains don't cover plugins that run in Maven's JVM | A developer whose Maven runs on JDK 25 gets a misleading crash instead of a format result | **MITIGATED** (APR-0004): user `JAVA_HOME` = system JDK 21 makes Maven run on 21 by default. Still open for CI and other machines, and for anyone overriding `JAVA_HOME`. Proposed permanent fix: Maven Enforcer `requireJavaVersion [21,22)` for a clear failure (3.92), or upgrade google-java-format through a dependency decision |
| ISS-010 | The first winget attempt (12:00 PM) left an admin prompt "Eclipse Foundation, Inc. is requesting your permission" (`consent.exe`, PID 21296). It blocked the second install with MSI error 1618 | Answering **"Yes"** on it could re-run the old default-feature install, which adds Temurin to the system PATH, against the owner's "PATH stays JDK 25" decision | **OPEN**: the prompt is still alive after the successful system install (checked 2026-11-16). Owner to click **"No"**, or run `Stop-Process -Id 21296 -Force` in an admin PowerShell |
| ISS-007 | Python absent, so the skill-creator evals and description optimisation can't run | The skills' triggering is unverified (E0) | **PARTLY RESOLVED** 2026-11-16: the owner installed Python 3.12.10, and PyYAML 6.0.3 was added (user scope). The skill-creator's `quick_validate` passes **all 14 skills** (run with `PYTHONUTF8=1`; without it, Windows' cp1252 default misreads UTF-8 files). Trigger evals (P9, owner-requested, measurement only, 2026-11-16 to 2026-11-20):
- **20/20:** posting engine, JavaFX UI, audit/IAM, database.
- **19/20:** tax/BIR and testing. For testing, the miss is a debatable UAT prompt.
- The other 8 skills haven't been evaluated.

Usage limits and low system memory (7.8 GB machine) interrupted the runs repeatedly. Details and the patched Windows-safe eval script are in `docs/evidence/skill-trigger-evals/` |
| ISS-008 | No conformance suite (§22) | The baseline can't be shown to be followed | **PARTLY ADDRESSED** 2026-11-20 (WI-0002): 14 fixtures + 1 negative control drafted in `docs/conformance/`; no evaluator, so still NOT_RUN |
| DEC-PENDING | §5 names still missing (DPO and finance head named 2026-11-20): external CPA, release authority (management), module process owners; escalation path; GitHub repo creation and push; Python (P9); starter-code fixes (P8) | Approvals by named roles; Tier 4 work | P1–P3 CONFIRMED (APR-0001); P5–P7 (APR-0002); P4 (APR-0003, executed). P8 and P9 PENDING in `docs/proposals/PROP-0001-adoption-and-gaps.md` |
| ISS-011 | Target repo structure: `REPO-MAP.md` written (2026-11-16). Shared core under `platform/`; one folder per module under `modules/`, each split into `-contract` / `-server` / `-client` (owner decision); modules plugged into `apps/` after their DoD | Governs where every future file goes (3.28) | **RESOLVED** 2026-11-20 (APR-0006): map approved by the owner. G1 already resolved (ADR-0002, option A) |
| ISS-012 | `cas-desktop/` doesn't follow `REPO-MAP.md` yet (single app, `com.cas.model` / `.controller` / `.view`) | Code drifts further from the map with every change made in the old layout | OPEN: map approved (APR-0006); the migration is a separate mapped change still to be planned and confirmed (3.28 #5). P8 is on hold |
| ISS-013 | `JournalEntryView.fxml` uses `<GridPane>` (line 44) but has no `<?import javafx.scene.layout.GridPane?>`. FXMLLoader rejects unknown element types | The Journal Entry screen most likely fails to load, so `javafx:run` would fail at startup. **NOT VERIFIED**: the app has never been launched | OPEN: one-line fix; belongs with the starter-code work (P8, on hold) or the cas-desktop migration (ISS-012) |
| ISS-015 | Framework 5.7 (and the CAS docs derived from it) says books are kept **10 years**. RA 11976 (EOPT) Sec. 33 cut the NIRC Sec. 235 period to **5 years**; 10 years is now a policy choice, not the law. RR 9-2009 also requires records and off-site backups to be kept in the Philippines | Retention and hosting (G6) designs would cite outdated law | OPEN: CAS docs corrected 2026-11-20 (`docs/registers/data-classification.md` v0.2 §4); the framework text needs an erratum; RR 7-2024 text still to be read (CPA) |
| ISS-014 | `cas-desktop/mvnw` was committed without its executable bit (mode 100644), so `./mvnw` fails on Linux/CI | Ubuntu developers and Linux CI couldn't build | **RESOLVED** 2026-11-16: `git update-index --chmod=+x` (mode 100755) |
| GAP-G1 | Architecture conflict between the template and the framework | Shapes every module and the deployment | **RESOLVED** 2026-11-20 (APR-0005): option A, desktop clients + central Quarkus server (**ADR-0002**); template corrected. Option C kept as a documented, non-adopted alternative (**ADR-0003**) |
| GAP-G2…G12 | DB-sequence numbering not gap-free; invoice/OR rules possibly outdated (RA 11976 / RR 7-2024, unverified); legal/tax profile; legacy migration; hosting/retention; no work items; unenforced rules; non-reproducible skill build; 13 skills unreviewed; no conformance suite; budget | Several block phase-1 design | PENDING OWNER: see PROP-0001 Part B. **G7**: work items CONFIRMED (APR-0008), BRD/SRS still DRAFT. **G11** (conformance fixtures) drafted under WI-0002, awaiting owner confirmation |

---

## 13. Non-waivable controls (§30)

No exception may waive these:
- applicable law and BIR accreditation conditions;
- truthful evidence and reporting (§3, AI-CODE-013, 018);
- balanced-entry enforcement and no hard delete of posted data (5.12 #4, 1.17);
- gap-free, non-reusable registered document numbering (5.1);
- the immutable audit trail (3.55);
- authorization checks on the server side (3.61);
- secrets kept out of source, logs and prompts (§12);
- CPA approval of Tier 4 money rules (5.12 #7);
- no production action without the release authority's approval (§33).
