# PROP-0001: Profile adoption, environment, and gap closure

| Field | Value |
|---|---|
| Proposal ID | PROP-0001 |
| Status | **PARTIALLY DECIDED**: P1–P3 CONFIRMED 2026-11-16 (APR-0001; P1 role holders confirmed by position; project-owner roles named Marlon Sayson; **other names pending**). P5–P7 CONFIRMED 2026-11-16 (APR-0002) and **executed** (ADR-0001, profile §11, framework v2.93). P4 CONFIRMED with one change (APR-0003) and **executed** (commits `ebbd708`, `c1cb900`); JDK amended to system-wide (APR-0004). P8, P9 and G2–G12 PENDING. G1 CONFIRMED as option A (APR-0005, ADR-0002); option C recorded in ADR-0003 |
| Proposed by | Claude Code (claude-opus-5-5), 2026-11-16 |
| Decision owner | Project owner (P1 proposes you) |
| Governs | `docs/project-profile.md` §0, §5, §11, §12 |
| Evidence level | E0, asserted, except where a source is cited (§32.3) |

**How to decide.** For each item, fill in the **Decision** column with one of:
- `CONFIRMED`
- `CHANGED: <what>`
- `REJECTED`
- `DEFERRED: <until>`

Also add your name and the date at the bottom.

Nothing here takes effect until it's marked CONFIRMED. A model recommendation is not approval (§2 level 6, §8).

---

## Part A: Proposals P1–P9

### P1. Role holders (profile §5)
Roles are proposed by **position**. Write the person's name in the last column.

| Role | Proposed holder | Rationale | Decision / Name |
|---|---|---|---|
| Accountable project/product owner | You | You direct the project | CONFIRMED (2026-11-16): Marlon Sayson |
| Technical/architecture owner | You, until a second developer joins | Single-developer adaptation (framework 3.27 #7) | CONFIRMED (2026-11-16): Marlon Sayson |
| Security owner | You, plus an **external pentest before BIR accreditation** | Independent check for Tier 3–4 work (§28) | CONFIRMED (2026-11-16): Marlon Sayson |
| Privacy/data-protection officer (RA 10173) | A company officer **outside IT** (for example the HR or compliance head) | NPC expects a designated DPO; avoids the developer checking their own work | CONFIRMED (2026-11-16) |
| Data owner and migration approver | The company's **finance head** | Owns the accounting data | CONFIRMED (2026-11-16) |
| External CPA (accounting-rule approver) | **To be engaged.** Until then, all Tier 4 money rules stay **BLOCKED** | Framework 5.12 #7; AI can't approve Tier 4 work (§28) | CONFIRMED (2026-11-16) |
| Test/quality approver | The CPA for money rules; you for everything else | The author of a money rule isn't its only approver | CONFIRMED (2026-11-16): non-money items Marlon Sayson; CPA pending |
| Release/deployment authority | **Company management** (owner or general manager), not the developer | Separates building from releasing; also owns the BIR-accredited version tag | CONFIRMED (2026-11-16) |
| Emergency-change authority | The release authority, with you carrying the change out | §30 | CONFIRMED (2026-11-16): carried out by Marlon Sayson; authority pending |
| Risk-tier classifier | You; disputes go to the project owner | §28 | CONFIRMED (2026-11-16): Marlon Sayson |
| Module process owners / SMEs | The **operations head of each business line** | Framework 6.5 | CONFIRMED (2026-11-16) |

### P2. Adopt the project profile (profile §0)

| Item | Proposal | Decision |
|---|---|---|
| Adoption status | **ADOPTED-CONDITIONAL**. The `cas-*` skills become approved project standards (§2 level 5). Tier 4 work stays BLOCKED until the CPA is named | CONFIRMED (2026-11-16) |
| Next review | 90 days: **2027-02-14** | CONFIRMED (2026-11-16) |

### P3. Phase-1 scope (profile §1 exclusions)

| Item | Proposal | Decision |
|---|---|---|
| Phase 1 in scope (walking skeleton) | Skeleton, audit-trail writer, access control, chart of accounts, effective-dated rule tables, journal entry and posting engine, period open/soft-close/lock, trial balance | CONFIRMED (2026-11-16) |
| Excluded for now (recorded, not dropped) | Live e-invoice transmission to BIR (the design stays ready for it); BI/Power BI; the seven business-line modules (phase 2 onward) | CONFIRMED (2026-11-16) |

### P4. Build environment (resolves ISS-006, the blocker)

| Item | Proposal | Decision |
|---|---|---|
| Version control | `git init` locally, with a `.gitignore`; first commit of the current files. **Nothing is pushed** | CONFIRMED (APR-0003): executed, baseline `ebbd708`; `legacy/` excluded per owner instruction |
| Tracker | GitHub Issues in a **private** repo (fits framework 3.37/3.38). Creating the repo and pushing need a separate confirmation | CONFIRMED as the choice (APR-0003). Repo creation and push NOT done; needs a separate confirmation |
| JDK | Stay on **Java 21** (matches the pom, Quarkus and the framework). Install JDK 21 alongside JDK 25 and select it through Maven toolchains. Moving to 25 would need its own ADR | CHANGED (APR-0003): **portable** Temurin 21.0.13+9 in `C:\Users\User\.jdks\` instead of winget (the admin prompt never got through; owner chose "portable"); toolchains as proposed. **AMENDED (APR-0004):** system-wide Temurin 21.0.13+9 with user `JAVA_HOME` = 21; PATH `java` stays 25; portable copy removed |
| Maven | Add the **Maven Wrapper**, pinned to Maven 3.9.x | CONFIRMED (APR-0003): Maven Wrapper 3.3.4 pinned to Maven 3.9.16 with SHA-256; commit `c1cb900` |

### P5. Bootstrap order (resolves ISS-002)

| Item | Proposal | Decision |
|---|---|---|
| Core build order | **Skeleton → audit-trail writer → access control → journal module → module loader.** Follows 3.57/3.60 and overrides 3.70: access control records its own permission changes in the audit trail (3.61), so the audit trail must exist first. Recorded as ADR-0001 | CONFIRMED (2026-11-16, APR-0002) |

### P6. Numeric targets (profile §11)

| Target | Proposal | Decision |
|---|---|---|
| Navigation: any screen within 2 clicks, money screens within 1 (3.74) | Adopt as a hard check | CONFIRMED (2026-11-16, APR-0002) |
| Controller about 150 lines (3.6, 3.35) | Review trigger, not a hard fail | CONFIRMED (2026-11-16, APR-0002) |
| JaCoCo coverage (3.34) | **80% of lines on service packages** (the framework's own figure) as the check | CONFIRMED (2026-11-16, APR-0002) |
| Pool sizes, timeouts, performance budgets, offline numbering reserve | Record as **"not yet measured"**; set them from the first measurements (§16) | CONFIRMED (2026-11-16, APR-0002) |

### P7. Fix the source framework (resolves ISS-001, ISS-003, ISS-004)

| Item | Proposal | Decision |
|---|---|---|
| VAT form | Correct 2551Q → **2550Q** in 5.2 and 5.12, citing RMC 68-2024. Verified 2026-11-16 against secondary sources (see Sources); the primary BIR text still to be confirmed | CONFIRMED (2026-11-16, APR-0002) |
| Cross-references and typos | Fix the 5 wrong cross-references (ISS-003) and 2 typos; set the documentation-pack count to 11 | CONFIRMED (2026-11-16, APR-0002) |
| Versioning | Bump the framework to **v2.93** with a changelog row; refresh the skills' references; update the pinned hash in `CLAUDE.md` and profile §0 | CONFIRMED (2026-11-16, APR-0002) |

### P8. Fix the starter code (resolves ISS-005), after P4

| Item | Proposal | Decision |
|---|---|---|
| UI text | Move hard-coded FXML labels into resource bundles (3.29) | |
| Controller | Move logic from `JournalEntryController` (about 260 lines) into `JournalEntryViewModel` (3.6, 3.35) | |
| Tests | Add AssertJ and TestFX, a `src/test` tree, and a test written first: the `PostingService` balance check (3.33/3.34) | |

### P9. Python (resolves ISS-007), optional

| Item | Proposal | Decision |
|---|---|---|
| Python 3.12 | Install it to turn on the skill-creator's test runs and description tuning. **Defer**; lower priority | |

---

## Part B: Gaps G1–G12

### Architecture and design conflicts

| ID | Gap | Proposal | Decision |
|---|---|---|---|
| G1 | **Basic architecture undecided, and the documents conflict.** `JavaFX Project Structure Template.md` designs a standalone desktop app with JDBC talking straight to the database (`repository/`). The framework designs desktop clients calling a **central Quarkus server**, with SQLite offline copies on terminals (3.7, 3.18, 3.67). This affects security, offline sync, deployment and per-branch BIR approval | Adopt **client → Quarkus server**; branch PCs never hold database passwords. Record as **ADR-0002** and revise the template | **CONFIRMED (APR-0005, 2026-11-20): option A** → ADR-0002. Template corrected. Option C documented as a non-adopted alternative in ADR-0003 (owner request) |
| G2 | **The template breaks the BIR no-gap requirement.** Its §7 step 5 says "generate the next entry number from the database sequence". PostgreSQL sequences skip numbers on rollback. Its file tree also shows a `src/test` and `PostingServiceTest.java` that don't exist. The template isn't in the profile's authority map | Fix step 5 to use the **locked counter row** (3.63); mark the test tree as *planned*; add the template to the authority map, **ranked below the skills** | |
| G3 | **The invoice/receipt rules may be out of date.** Claude's understanding, **not yet verified**: under RA 11976 and RR 7-2024, the **invoice replaced the official receipt** as the main document from April 2024. The framework repeatedly says "invoice/OR numbering". Section 5.15 also flags its own accreditation details as unverified (RR 10-2006 lineage, local BIR-office procedure, machine classes), and RR 17-2008 needs re-checking | A **Tier 4 regulatory research work item** verifies both against current BIR issuances **before** any document or numbering design. Run it together with P7 | |

### Company facts not yet recorded

| ID | Gap | Proposal | Decision |
|---|---|---|---|
| G4 | **Legal and tax profile unknown.** One corporation with branches, or several corporations? This decides the chart of accounts, consolidation, number of TINs, and BIR registration and approval per entity and branch. Also unknown: VAT status per business, the RDO, and PFRS for SMEs vs full PFRS (5.5 says confirm before designing the financial statements) | Claude drafts an **intake questionnaire** for you and the CPA | |
| G5 | **Current system and migration unknown.** What's used today (manual books, spreadsheets, another system)? Where do opening balances and master data come from? Blocks cutover planning (1.16, 3.20) | Add to the G4 questionnaire | |
| G6 | **Hosting and 10-year retention undecided.** On-premises or cloud; backup and disaster recovery; keeping records retrievable for 10 years (RMO 22-2015, 5.7). Depends on G1 | Decide in an ADR **after G1** | |

### Delivery mechanics

| ID | Gap | Proposal | Decision |
|---|---|---|---|
| G7 | **No requirements or work items.** No BRD/SRS and no phase-1 work-item list with acceptance criteria. Standard §1 and §7 require these before substantial implementation | Claude drafts phase-1 work items (from P3) with `REQ-` IDs and acceptance criteria | **Work items CONFIRMED** (APR-0008, 2026-11-20). BRD/SRS still DRAFT, awaiting sign-off |
| G8 | **`CLAUDE.md` rules aren't enforced automatically** | Add Claude Code hooks that (a) block edits to `.claude/skills/*/references/` and the two pinned source documents, and (b) remind Claude to append a checkpoint at session end. CI checks follow P4 | |
| G9 | **The skills can't be rebuilt reliably.** The section-split script and section-to-skill mapping exist only in a temporary folder that a reboot can wipe. P7 depends on them | Save **`tools/skills/`** in the project: split script, `mapping.txt`, checksum check | |
| G10 | **Only 1 of 14 skills independently reviewed.** The other 13 haven't been checked by anyone but their authoring agent. Some examples use made-up class names without an "illustrative" label, so Claude could treat them as rules | Review pass over the 13: label every example *illustrative*; check the rules against their source sections | |
| G11 | **No conformance suite (§22)** | Start with about 10 fixtures: fake completion, missing approval, stale evidence, unknown tax rate, and other high-risk cases | **DRAFTED** 2026-11-20 (WI-0002): 14 fixtures + negative control in `docs/conformance/`; evaluator not built |
| G12 | **Proposals that cost money.** P1 assumes paying for the external CPA, the pre-accreditation pentest, and a private GitHub repo | List them in the profile as **pending budget decisions** for management | |

---

## Part C: Proposed execution order

1. P2 and the G4/G5 questionnaire
2. P4 → G9 → G8
3. G1 → G2
4. G3 together with P7
5. P5 → G7 → P8
6. G10, G11 and G12 in parallel

P1 only needs names. P3 and P6 are recorded decisions with no work attached. P9 is deferred.

---

## Approval record (§29)

| Field | Value |
|---|---|
| approval_id | APR-0001 |
| Approver name / role | Marlon Sayson, project owner (P1) |
| Items confirmed | P1 (by position), P2, P3 |
| Items changed / rejected / deferred | None. P4–P9 and G1–G12 not yet decided |
| Date and time (ISO 8601 with offset) | 2026-11-16T11:48:06+08:00 |
| Conditions | Given in a Claude Code chat message ("confirm P1 to P3"); evidence E1. Tier 4 work stays BLOCKED until the external CPA is named (P2). Role assignments take effect per person once names are recorded |

### APR-0002

| Field | Value |
|---|---|
| approval_id | APR-0002 |
| Approver name / role | Marlon Sayson, project owner and technical/architecture owner (P1) |
| Items confirmed | P5 (bootstrap order → ADR-0001), P6 (numeric targets → profile §11 NT-01…NT-06), P7 (framework errata → v2.93) |
| Items changed / rejected / deferred | None. P4 was not part of this confirmation and stays PENDING |
| Date and time (ISO 8601 with offset) | 2026-11-16 (chat message "confirm P5 to P7") |
| Conditions | Evidence E1 (chat). P7's VAT-form correction rests on secondary sources; the primary BIR text (RMC 68-2024) must be confirmed before encoding it in a rule table. The P6 coverage gate (NT-03) can't run until P4 provides a build |

**Execution evidence (APR-0002), 2026-11-16. Level E1:** the artifacts exist, but there's no source revision to bind them to yet.
- Framework v2.93: 19 line-anchored edits applied (19 of 19); changelog row added; new sha256 `9b44e8bd4869b1909167a50b02bb8701fe2be3f7822b62b2ed2fb5e2351a46a6` pinned in `CLAUDE.md` and profile §0. Pre-edit copy kept in the session scratchpad (temporary).
- Skills refresh: re-split found exactly 16 changed sections; the 16 reference files were updated; a checksum comparison shows **all 166 reference files match the v2.93 source**.
- SKILL.md updates: `cas-ph-tax-bir-compliance` (description and 2 notes) and `cas-business-analysis` (1 line) now say 2550Q for VAT.
- There's no source revision (no VCS, ISS-006), so this evidence can't yet be tied to a commit. *(Later: the v2.93 state was committed in baseline `ebbd708` under APR-0003.)*

### APR-0003

| Field | Value |
|---|---|
| approval_id | APR-0003 |
| Approver name / role | Marlon Sayson, project owner and technical/architecture owner (P1) |
| Items confirmed | P4: version control, tracker choice, Maven Wrapper. Owner instructions: "ignore legacy folder for now. just focus on P4" |
| Items changed | P4 JDK method: winget → **portable** zip (owner reply "portable", after the system install's admin prompt never got through; ISS-010) |
| Items deferred | GitHub repo creation and push (needs its own confirmation) |
| Date and time (ISO 8601 with offset) | 2026-11-16 (chat messages) |
| Conditions | Evidence E1 (chat). Nothing pushed or published |

**Execution evidence (APR-0003), 2026-11-16. Level E2:** results are tied to commits.
- `ebbd708`: baseline of 197 files. The pinned documents and all 166 reference files are stored byte-exact (`-text`). The stored blobs match the sha256 pins, and 0 of 166 references differ.
- `c1cb900`: Maven Wrapper 3.3.4, only-script, pinned to Maven 3.9.16. Distribution SHA-512 verified at download, SHA-256 pinned in the properties. Also `maven-toolchains-plugin` 3.2.0 requiring JDK 21.
- JDK: Temurin 21.0.13+9 zip, SHA-256 `a4dbaa05…04f9`, verified against the Adoptium API; `~/.m2/toolchains.xml` was written outside the repo.
- Gate results at `c1cb900` (Maven on JDK 21):
  - compile PASS: 4 files, release 21, toolchain JDK 21;
  - `spotless:check` FAIL: 4 files unformatted, ISS-005;
  - test NOT_RUN: no tests;
  - JaCoCo check NOT_RUN: no execution data.
- On default JDK 25, Spotless crashes with `NoSuchMethodError` (ISS-009).

### APR-0004: amendment to P4 (JDK)

| Field | Value |
|---|---|
| approval_id | APR-0004 |
| Approver name / role | Marlon Sayson, project owner and technical/architecture owner (P1) |
| Items changed | P4 JDK: portable → **system-wide** Temurin 21, with **user `JAVA_HOME` = 21**; `java` on PATH **stays 25**; toolchains repointed; **portable copy deleted** |
| Basis | Owner request "issue systemwide jdk 21"; owner answers to two questions (default JDK, fate of the portable copy); plan approved in plan mode |
| Date and time (ISO 8601 with offset) | 2026-11-16 |
| Conditions | Evidence E1 (chat). The owner ran the elevated install personally |

**Execution evidence (APR-0004), 2026-11-16. Level E2:** checks run on the working tree at `e713062`; only records changed after that.
- The install was run by the owner in an admin PowerShell: `winget install --id EclipseAdoptium.Temurin.21.JDK -e --override "/quiet ADDLOCAL=FeatureMain"` → "Successfully verified installer hash … Successfully installed". An earlier attempt failed with 1618 while the old prompt held the MSI slot.
- Checks after install:
  - `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.9-hotspot\bin\java -version` → Temurin 21.0.13+9.
  - `java -version` → 25.0.1; `where java` → only Oracle paths.
  - Adoptium entries in machine/user PATH: 0. Machine `JAVA_HOME` unset.
- User `JAVA_HOME` set and read back from the registry. `~/.m2/toolchains.xml` JDK 21 → system dir.
- Build, with `JAVA_HOME` loaded from the user profile and no manual path, via `mvnw.cmd`:
  - `-v` → Maven 3.9.16 on Java 21.0.13 (Eclipse Adoptium);
  - `clean compile` → **PASS**: 4 files, release 21, toolchain = system dir;
  - `spotless:check` → **FAIL** with format violations and **no crash** (ISS-005 stands; ISS-009 mitigated);
  - `test` → **NOT_RUN** (no tests).
- Portable JDK: no remaining references (toolchains, settings, pom, user PATH: 0). Deleted `C:\Users\User\.jdks\`, then re-ran `clean compile` → **PASS** on the system JDK.
- **Not achieved:** the leftover admin prompt (`consent.exe` PID 21296) is still alive (ISS-010 stays OPEN).
- **Correction:** commit `e713062` had garbled text in profile §3 and P4's JDK row: a `\U` sequence in a Perl replacement upper-cased the rest of each line. Both are fixed in this change, and a scan of all repo documents found no other occurrence.

### APR-0005: G1, the system architecture

| Field | Value |
|---|---|
| approval_id | APR-0005 |
| Approver name / role | Marlon Sayson, project owner and technical/architecture owner (P1) |
| Items confirmed | **G1 = option A**: desktop clients + central Quarkus server; offline POS terminals on SQLite with an outbox |
| Additional instruction | "create another for C": option C (per-branch database + consolidation) is recorded in full as a **documented, non-adopted alternative** (ADR-0003, status PROPOSED) |
| Date and time (ISO 8601 with offset) | 2026-11-20 (chat message "confirm A. however, create another for C") |
| Conditions | Evidence E1 (chat). Adopting C later needs a new ADR superseding ADR-0002 |

**Execution:**
- ADR-0002 written (ACCEPTED).
- ADR-0003 written (PROPOSED alternative).
- `JavaFX Project Structure Template.md` corrected: the client holds screens only; services, repositories, migrations and DB drivers are server-side. Its numbering step now points to G2 instead of "database sequence".
- `REPO-MAP.md`: G1 dependency marked resolved.
- **Unchanged:** G2 (numbering method) and G6 (hosting and retention) are still open.

### APR-0006: the repository map

| Field | Value |
|---|---|
| approval_id | APR-0006 |
| Approver name / role | Marlon Sayson, project owner and technical/architecture owner (P1) |
| Items confirmed | `REPO-MAP.md` as the target repository structure: `platform/` shared core, `modules/<m>/` split into `-contract` / `-server` / `-client`, plugging in through `apps/`, the plug pack and the module lifecycle |
| Date and time (ISO 8601 with offset) | 2026-11-20 (chat message "confirm REPO-MAP.md") |
| Conditions | Evidence E1 (chat). Approval covers the **map**, not the move: migrating `cas-desktop/` (ISS-012) is a separate change to be planned and confirmed. Illustrative sketches in the map (manifest fields, `ModulePlug` shape) still need their own ADRs (3.69 #9) |

**Execution:** `REPO-MAP.md` status set to ACCEPTED; ISS-011 resolved in the profile; `CLAUDE.md` updated. No code moved.

### APR-0007: data classification, structure only

| Field | Value |
|---|---|
| approval_id | APR-0007 |
| Approver name / role | Marlon Sayson, project owner (P1) |
| Items confirmed | `docs/registers/data-classification.md` v0.2 §1.1–§1.3, §2, §3: tiers, combination rules, field tags, RESTRICTED and PROHIBITED lists, handling rules |
| Not covered | §4 retention and §1.4 integrity/availability ratings (Tier 4: external CPA); DPO and data-owner sign-off |
| Date and time (ISO 8601 with offset) | 2026-11-20 (answer to the approval question: "Owner approval, §1–3 only") |
| Conditions | Evidence E1 (chat). Conditional on DPO and data-owner sign-off once named (profile §5, §29). Basis: research report `reports/PH CAS data classification standards.md` |

### APR-0008: phase-1 work-item map

| Field | Value |
|---|---|
| approval_id | APR-0008 |
| Approver name / role | Marlon Sayson, project owner (P1) |
| Items confirmed | WI-0003 to WI-0019 in `docs/continuity/work-items.md`: scope, dependencies, ADR-0001 order, acceptance criteria |
| Not covered | Tier 4 content inside the items (CPA / named approvers); the detailed WI-0003 migration plan (confirmed separately before files move); the BRD/SRS sign-offs |
| Date and time (ISO 8601 with offset) | 2026-11-20 (chat message "confirm WI-0003 to WI-0019") |
| Conditions | Evidence E1 (chat). Partly resolves G7 (work items); the requirements documents remain DRAFT |

## Sources (for P7 and G3)
- Forvis Mazars, BIR RMC 68-2024 (revised Quarterly VAT Return 2550Q): https://forvismazars.com/ph/en/insights/tax-alerts/bir-rmc-68-2024
- KPMG PH, *Road to perfection* (2550M/2550Q): https://kpmg.com/ph/en/home/insights/2023/06/road-to-perfection.html
- PwC, RMC 26-2018 Annex A (2551Q): https://www.pwc.com/ph/en/tax-alerts/assets/2018/RMC%2026-2018%20Annex%20A.pdf
- juan.tax, Form 2550Q: https://juan.tax/form-2550q/

These are secondary sources (E1). Confirm against the primary BIR issuance before encoding anything in a rule table.
