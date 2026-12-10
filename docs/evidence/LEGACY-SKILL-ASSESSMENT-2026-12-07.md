# Legacy repos against the CAS skills: gap assessment

| Field | Value |
|---|---|
| Date | 2026-12-07 |
| Requested by | Project owner (chat: "option #2", full multi-agent check of all `legacy/` repos) |
| Work item | None. Owner-requested assessment outside the work-item map; see "Next actions" |
| Scope | 19 repos under `legacy/` × 14 skills under `.claude/skills/cas-*` (skills framework v2.93, hash verified) |
| Access mode | READ_ONLY on `legacy/`; nothing there was modified, built or run |
| Status | Lifecycle: DONE (draft). Verification: AI agents plus spot checks, not human-reviewed. Approval: none |
| Raw data | `LEGACY-SKILL-ASSESSMENT-2026-12-07.json` (per-repo, per-skill verdict, reason, file:line evidence, top gaps) |

## 1. Bottom line

**No legacy repo passes any skill.** Out of 266 repo × skill cells:

| Verdict | Count |
|---|---|
| PASS | 0 |
| PARTIAL | 38 |
| FAIL | 184 |
| BLOCKED (Tier 4, pending the external CPA) | 5 |
| NOT_APPLICABLE | 39 |

This is mostly expected. The skills describe the target system in ADR-0002 (desktop screens + central Quarkus server, no SQL or DB credentials in the client). The legacy code is a fat-client design where each module opens MySQL directly and runs business rules on the desktop, so every repo fails `cas-backend-architecture` by design. The more important result is the **defects the check surfaced that would matter even under the old design** (section 3).

## 2. Matrix

Legend: PART = PARTIAL, BLKD = BLOCKED, N/A = NOT_APPLICABLE. Verdicts include the cross-check corrections (section 5).

| Repo | audit-iam | backend | bus-analysis | database | industry | javafx-ui | plugins | offline-pos | ph-tax-bir | posting | governance | release-cicd | security-obs | testing |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| appdriver-base | PART | FAIL | FAIL | FAIL | N/A | N/A | PART | FAIL | FAIL | N/A | FAIL | FAIL | FAIL | FAIL |
| appdriver-agent | FAIL | FAIL | FAIL | FAIL | PART | FAIL | FAIL | N/A | FAIL | FAIL | FAIL | FAIL | FAIL | PART |
| appdriver-constant | FAIL | FAIL | PART | FAIL | PART | N/A | FAIL | N/A | BLKD | N/A | FAIL | FAIL | FAIL | FAIL |
| appdriver-iface | FAIL | FAIL | PART | FAIL | N/A | N/A | PART | N/A | BLKD | FAIL | FAIL | FAIL | FAIL | FAIL |
| cas-core | PART | FAIL | FAIL | FAIL | N/A | N/A | PART | N/A | FAIL | FAIL | FAIL | FAIL | FAIL | FAIL |
| cas-app | FAIL | FAIL | FAIL | FAIL | N/A | PART | PART | N/A | FAIL | FAIL | FAIL | FAIL | FAIL | PART |
| login | FAIL | FAIL | FAIL | FAIL | N/A | PART | N/A | N/A | N/A | N/A | FAIL | FAIL | FAIL | FAIL |
| cas-sysmonitor | FAIL | FAIL | FAIL | FAIL | N/A | FAIL | FAIL | N/A | N/A | N/A | FAIL | FAIL | FAIL | FAIL |
| cas-param | FAIL | FAIL | PART | FAIL | PART | PART | FAIL | N/A | FAIL | FAIL | FAIL | FAIL | FAIL | PART |
| cas-security | FAIL | FAIL | PART | FAIL | N/A | FAIL | FAIL | N/A | FAIL | N/A | FAIL | FAIL | FAIL | PART |
| cas-po | FAIL | FAIL | FAIL | FAIL | PART | FAIL | FAIL | N/A | N/A | PART | FAIL | PART | FAIL | PART |
| cas-poqt | FAIL | FAIL | FAIL | FAIL | PART | FAIL | FAIL | N/A | FAIL | FAIL | FAIL | PART | FAIL | PART |
| cas-porc | FAIL | FAIL | FAIL | FAIL | PART | FAIL | FAIL | N/A | FAIL | FAIL | FAIL | FAIL | FAIL | FAIL |
| cas-invx | FAIL | FAIL | FAIL | FAIL | PART | FAIL | FAIL | N/A | N/A | FAIL | FAIL | FAIL | FAIL | PART |
| cas-invx-whse | FAIL | FAIL | PART | FAIL | PART | FAIL | FAIL | N/A | BLKD | FAIL | FAIL | FAIL | FAIL | FAIL |
| cas-sls | FAIL | FAIL | FAIL | FAIL | PART | FAIL | FAIL | N/A | BLKD | FAIL | FAIL | FAIL | FAIL | FAIL |
| cas-clt | FAIL | FAIL | FAIL | FAIL | PART | FAIL | PART | N/A | BLKD | FAIL | FAIL | FAIL | FAIL | FAIL |
| cas-disb | FAIL | FAIL | PART | FAIL | PART | FAIL | FAIL | N/A | FAIL | FAIL | FAIL | FAIL | FAIL | FAIL |
| cas-fund | FAIL | FAIL | FAIL | FAIL | FAIL | FAIL | PART | N/A | FAIL | FAIL | FAIL | FAIL | FAIL | FAIL |

## 3. Findings that matter regardless of architecture

These are defects, not just "different design". Items marked **verified** were re-checked by hand after the agent run; the rest rest on agent evidence in the JSON.

1. **Committed secrets (verified, values not reproduced).** `appdriver-base` holds a hardcoded JWT/API bearer token (`token/RequestAccess.java:31`) and a hardcoded symmetric key constant (`base/GRiderCAS.java:178`, repeated in `GRider.java`, `ReadMail.java`, `SendMail.java`) that encrypts DB credentials and user passwords. 29 sensitive locations were recorded across 7 repos (appdriver-base 12, cas-core 5, appdriver-agent 4, login 4, cas-security 2, cas-app 1, cas-param 1). Anyone with repo access can decrypt stored credentials. **The token and key should be treated as exposed and rotated.**
2. **GL posting that does not post (verified).** `cas-core` `GLAccountTransaction.java:291-321` builds the `INSERT INTO Account_Ledger` and `UPDATE Account_Master` statements, prints them, overwrites them and never executes them, then returns `"Success"` (line 399). `BankAccountTrans.java` has the same shape. Line 307 also tests `contains("A")` twice, so the non-asset branch logic is wrong. If any live path calls these, ledger entries are silently lost.
3. **Money as `double` (verified sample).** `public static final double default_value_double` in `cas-disb` status classes; agents report double arithmetic in posting, VAT, balances and test asserts across cas-core, cas-po, cas-app, cas-disb. Rounding errors in accounting totals are likely.
4. **Non-gap-free numbering.** Document, ledger-entry and ID numbers are allocated with `MAX()+1` or read-then-increment without `SELECT … FOR UPDATE` (cas-core, cas-po, cas-disb, cas-security). Concurrent users can get duplicate or skipped numbers; this conflicts with BIR registered-document rules.
5. **Fail-open authorization.** `cas-security` allows menus/actions with no rule row (tests pin `actionWithoutRowIsAllowed` as expected); cas-poqt tests pin "unrestricted" as expected. Authorization is client-side only.
6. **SQL built by string concatenation** across nearly all repos (escaped with `SQLUtil.toSQL`, not bound), plus `System.out.println` of full SQL with amounts.
7. **Uncited hard-coded tax rates** (VAT/WHT) in cas-porc and cas-disb, and hard DELETE of ledger rows in cas-disb. Both are Tier 4 matters for the CPA.
8. **Tests mostly absent or inert.** cas-core tests are all commented out; elsewhere JUnit 4 with a mocked DB, no coverage gate except narrow JaCoCo checks in cas-po and cas-poqt. No tests were run in this assessment (NOT_RUN).

## 4. Patterns per skill

| Skill | Typical gap |
|---|---|
| audit-trail-iam | Audit rows store raw SQL, not actor/verb/before-after/correlation ID; unaudited write helpers bypass the audited path; reversible password encryption; no permission engine or SoD matrix |
| backend-architecture | SQL, transactions and business rules in the desktop client (ADR-0002); no REST/OpenAPI, idempotency or optimistic locking; utility dumping-ground classes; swallowed exceptions |
| business-analysis | No REQ IDs, rules catalog or traceability; transition tables in code; messages hard-coded instead of resource bundles |
| database-data | No Flyway; SQLyog dumps, latin1, nullable money columns, no comments; MAX+1 numbering |
| industry-domains | Partial domain coverage (serials, freight, transfers) but missing states (partial receipt, back-order), 3-way match gate unverified |
| javafx-ui-reports | Very large controllers with SQL and auth logic; inline styles and per-module CSS; DB on the FX thread; no TestFX; absolute report paths |
| module-plugins-variants | Hard compile-time coupling between modules (cas-app compiles in 10 modules; cas-po depends on 6); ServiceLoader self-registration; no flags or manifests; duplicated posting classes |
| offline-sync-pos | Not applicable to every repo except appdriver-base (has SQLite mode without outbox/idempotency) |
| ph-tax-bir-compliance | Hard-coded uncited rates, mutable posted rows, no period lock; 5 cells BLOCKED pending the external CPA |
| posting-engine-accounting | `double` money, floating-point balance tolerance, non-executing ledger writes, no period state |
| project-governance | Empty READMEs, no ADRs, CODEOWNERS or CPA review lane |
| release-cicd | No mvnw, CI, Enforcer, formatter or static analysis; SNAPSHOT sibling dependencies |
| security-observability | Committed secrets, concatenated SQL, fail-open client-only auth, println logging |
| testing-tdd | Few real tests, JUnit 4, mocked DB, double asserts, no meaningful coverage gate |

## 5. Method and limitations

- **How it ran.** One Workflow (`wf_25005081-a71`), 9 agents: 8 assessors (repos grouped by dependency) each read all 14 `SKILL.md` files and sampled each repo's entry points, a typical transaction class, DB access, UI controllers and tests; 1 skeptic re-opened the evidence of all 47 PASS/PARTIAL claims and tried to refute them. Duration about 12 minutes, about 1.9M subagent tokens.
- **Cross-check.** 9 of 47 claims were changed (8 PARTIAL→FAIL, 1 PARTIAL→NOT_APPLICABLE for appdriver-iface/javafx): appdriver-base/bus-analysis, appdriver-constant/security, appdriver-iface/javafx and /security, cas-app/posting, cas-sysmonitor/javafx, cas-param/release, cas-po/plugins, cas-fund/industry. No assessor gave any PASS.
- **Hand spot checks (2026-12-07).** Findings 1, 2 and 3 above re-verified in source by reading the cited lines; secret values were redacted in the check output. The raw JSON was scanned for leaked token or key values (none found).
- **Sampling.** Agents sampled representative classes; they did not read every file. A FAIL is reliable where it cites a missing control; a PARTIAL may hide more gaps. FAIL and N/A verdicts were not independently re-checked.
- **Not done.** No builds or tests run; credential config files (`GhostRiderCAS.properties`, `*.gdf`) not opened; git state of `legacy/` not checked (git not on PATH in the shell used); Tier 4 cells cannot become PASS without the external CPA.
- **Profile discrepancy.** `docs/project-profile.md` and `CLAUDE.md` say `legacy/` holds four repositories; it holds 19.

## 6. Next actions (proposed, not approved)

1. **Owner/security:** rotate the API token and the encryption key in finding 1, and check whether `GhostRiderCAS.properties` is committed in the legacy repos' git history.
2. **Owner/legacy maintainers:** confirm whether `GLAccountTransaction` / `BankAccountTrans` are called on any live path (finding 2).
3. ~~**Project:** record findings 2–8 as inputs to the relevant work items as "do not port" patterns.~~ Done 2026-12-07 on owner approval ("Yes, add them"): a "Legacy: do not port" row was added to WI-0011 to WI-0016 in `docs/continuity/work-items.md`. These rows are inputs only and do not change the approved acceptance criteria (APR-0008).
4. **Project:** correct the legacy repo count in `docs/project-profile.md` §1 and `CLAUDE.md`.
