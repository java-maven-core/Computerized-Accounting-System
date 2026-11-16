---
name: cas-posting-engine-accounting
description: Accounting logic for this CAS project (Philippine multi-line enterprise, no in-house accountant) - the double-entry posting engine, chart of accounts and dimensional GL, journal entries, trial balance and financial statements, period-end close (soft close, hard lock, close console, recurring and reversing entries, accruals, sub-ledger tie-outs), treasury and cash (cashier sessions, cash in transit, e-wallet settlements, bank reconciliation, petty cash), fixed assets and depreciation, budgeting, consolidation and intercompany elimination, PFRS / PFRS for SMEs reporting, and effective-dated rule tables with source citations. Use whenever writing or reviewing code, DDL, tests or specs that post to the GL, compute money, lock periods, or encode a rate - e.g. JournalEntryController, posting a journal entry, a depreciation run, a close checklist, a rule_table migration.
---

# Posting Engine & Accounting Core

This skill covers what the CAS must compute: the double-entry engine, the chart of accounts, the accounting cycle through period-end close, and the treasury, fixed-asset and management-accounting modules that feed the general ledger. The company has no in-house accountant, so the stance is "the posting engine is the accountant": it implements recognition, computation and reporting rules from published standards and government issuances, and it provides the controls a human accountant would otherwise have applied by hand. Judgment calls are prepared by the system and approved by the external CPA.

## Core rules

1. **Every entry balances or it cannot be saved.** Debits equal credits, enforced as a service-layer invariant inside the posting transaction, not only in the UI. Double-entry is the core engine. (1.0, 5.12 #4)
2. **The workflow mirrors the accounting cycle**: transactions -> journal -> ledger -> trial balance -> adjustments -> financial statements. Income Statement, Balance Sheet, Cash Flow Statement and Trial Balance are generated from raw entries, never assembled by hand. (1.0)
3. **Every figure traces back to its source document**: who did what, when. The audit trail is immutable. (1.0, 5.5, 5.12 #4)
4. **No hard deletes of posted data.** After the hard lock nothing edits; corrections are reversals in a new period. Auditors under PSA expect immutable trails, regeneration of past reports, and proper period locking. (1.17, 5.5)
5. **Period state machine: open -> soft-closed -> locked**, governing posting rights. Soft close allows audited corrections; the lock date is a dual-approval parameter. (1.17)
6. **Sub-ledger to GL tie-outs block the lock.** AR aging vs. GL control, inventory value vs. GL, cash book vs. bank statement must agree before the close completes - stop the line on disagreement. (1.17, 5.12)
7. **Rules are effective-dated data, not code.** Rates, thresholds, brackets, de minimis limits, deadlines live in rule tables with `effective_from` / `effective_to` and a source citation; the engine applies the version in force on the transaction date. A rate change is a data update, back-dated entries still compute correctly, and a hard-coded rate is a defect. (5.12 #3)
8. **Accruals, prepayments and unearned revenue are computed from rule tables per PFRS for SMEs, never guessed.** (1.17)
9. **Recurring and reversing entries come from versioned, effective-dated templates** with automatic reversals; re-keying them monthly is a defect. (1.17)
10. **Adopt PFRS for SMEs as the house standard** (after confirming SME eligibility per current SEC/FRSC criteria); the team does not invent recognition or measurement rules. FS formats must support PFRS-compliant reporting - confirm which standard applies before designing them. (5.5, 5.12 #2)
11. **COA: no BIR-mandated private-sector chart exists.** Adopt a published standard COA template, map it to PFRS-for-SMEs presentation, adjust deliberately, and document every deviation and why. (5.12 #2)
12. **Dimensional GL: account x branch x department x business line**, so the seven businesses' P&Ls roll up cleanly and commissary transfer pricing / inter-branch / inter-company balances eliminate on consolidation. (1.15)
13. **Government worked examples are automated tests**, encoded verbatim; when the government changes an example, the test changes first, then the code. (5.12 #6)
14. **Every posting rule and tax computation carries its source citation** (standard + section, RR number), visible in in-app help and the accreditation pack. (5.12 #10)
15. **Compensating controls are primary defenses**: duplicate-invoice blocking, approval hierarchies, segregation of duties, automatic bank/cash/tax reconciliation reports. Where an accountant would say "no", the CAS says "no". (5.12 #4)
16. **Judgmental postings go to the CPA**: interest on installment sales, repossessions, lease classification, inventory costing, year-end accruals, provisions and true-ups. The system prepares them; the CPA approves before the lock. The CPA engagement is a standing DoD gate for money rules. (1.17, 5.12 #7)
17. **The close pack is generated**, never an assembled folder of screenshots: signed checklist, tie-out reports, adjustment listings with citations, exportable for the CPA and the external audit. (1.17)
18. **BIR reports and books come from the same posting engine** that runs the business, never re-keyed into spreadsheets. (5.12 #5)

## How to apply

### Writing posting / journal-entry code (cas-desktop and the backend)
- Money is `BigDecimal`, never `double` (already the rule in `com.cas.model.JournalEntryLine`). Compare with `compareTo`, not `equals`, to avoid scale mismatches.
- Put the balance check in the posting service, inside the DB transaction. The JavaFX `JournalEntryController` may show live totals and disable Post when unbalanced, but that is advisory feedback only.
- Before posting, resolve the period for the entry date and refuse if it is locked; in soft-closed state allow only with audit logging and the right permission.
- Resolve every rate/threshold through the rule table for the transaction date. If no row is in force, refuse the posting (fail closed) rather than defaulting.
- Corrections to posted entries create a reversing entry plus a new entry; never `UPDATE`/`DELETE` posted lines.
- Every entry stores its source document reference so any figure drills back to it.

```java
// Service-layer invariant (sketch)
BigDecimal dr = lines.stream().map(JournalEntryLine::getDebit).reduce(BigDecimal.ZERO, BigDecimal::add);
BigDecimal cr = lines.stream().map(JournalEntryLine::getCredit).reduce(BigDecimal.ZERO, BigDecimal::add);
if (dr.compareTo(cr) != 0) throw new UnbalancedEntryException(dr, cr);
if (periodService.stateFor(entryDate) == PeriodState.LOCKED) throw new PeriodLockedException(entryDate);
```

### Writing DDL / Flyway migrations
- Rule tables are core schema (PostgreSQL, versioned via Flyway). Minimum shape: rule type, value, effective dates, source citation.

```sql
CREATE TABLE rule_table (
  id              BIGSERIAL PRIMARY KEY,
  rule_type       VARCHAR(64)  NOT NULL,      -- e.g. VAT_RATE, DEPRECIATION_METHOD
  rule_key        VARCHAR(128) NOT NULL,
  value_numeric   NUMERIC(19,6),
  value_text      VARCHAR(255),
  effective_from  DATE NOT NULL,
  effective_to    DATE,                       -- NULL = open-ended
  source_citation VARCHAR(500) NOT NULL,      -- standard + section / RR number
  CHECK (effective_to IS NULL OR effective_to >= effective_from)
);
```
- Add a period table with its state (open / soft-closed / locked) and the dual-approved lock date.
- GL lines carry the dimensions (branch, department, business line) as FKs so roll-ups and eliminations are queries.
- Prefer DB constraints (NOT NULL, FK, CHECK) as the last-resort guarantee behind the service invariant; posted rows get no delete path.
- Recurring-entry templates are versioned and effective-dated like rule tables.

### Writing tests
- Negative tests attempt the forbidden thing: post unbalanced, post into a locked period, delete or edit a posted entry, post with no rule row in force.
- Back-dated test: an entry dated before a rate change computes with the old rate.
- Worked-example fixtures: encode government/PFRS illustrative entries verbatim as tests; cite the source in the test name or comment.
- Tie-out tests: a seeded sub-ledger that disagrees with the GL control account must block the lock.

### Module checklists
- **Period-end close**: close console per period showing checklist progress, blockers, and owners; steps (sub-ledger cut-offs, depreciation run, accruals, bank rec, VAT data, review, lock) have owner, order and dependencies; track days-to-close per period. (1.17)
- **Year-end**: PFRS-for-SMEs adjustments prepared for CPA approval, inventory count cut-off, retained-earnings roll, new-year opening balances generated from the audited closing trial balance. (1.17)
- **Treasury**: cashier session (float -> sales -> over/short -> remittance); "cash in transit" account cleared only on confirmation; settlement reconciliation for GCash/Maya/card acquirers arriving net of fees; multi-bank reconciliation workbench with statement import (CSV/MT940-style) where the system proposes matches by amount/reference/date and a human confirms; imprest petty cash with liquidation per branch/department; voucher approvals and signatories; weekly cash-flow forecast from installment dues, AP dues and payroll calendars. (1.9)
- **Fixed assets**: asset master with tag, location, custodian, serial (QR/barcode); capitalize-vs-expense threshold, component assets, CWIP; depreciation method per asset class (straight-line dominant) with a monthly run posting to the GL split by department; maintenance logs and reminders; disposal workflow posting gain/loss; annual physical verification. Depreciation policy follows the CPA under PFRS. (1.12)
- **Management accounting**: budgets per branch/department, seasonally phased, with revision history and post-close locking; actual vs. budget vs. forecast with price/volume/mix variance and drill-down to transactions; consolidation view with automatic inter-branch/inter-company elimination. (1.15)
- **Core modules** a CAS needs: AR/AP with aging and credit terms, inventory valuation (FIFO / weighted average etc.) and COGS, payroll, bank reconciliation. (1.0)

### Developer accounting literacy (5.12 #8)
Before touching money code, be fluent in debits/credits, accrual vs. cash, VAT-inclusive vs. VAT-exclusive pricing, withholding mechanics, and the closing cycle. This is mandatory for every developer on the project, not background reading. When unsure of a recognition rule, do not invent one: find the PFRS-for-SMEs or BIR source, cite it, and route judgmental items to the CPA.

### Regulatory change intake (5.12 #9)
Triage each new BIR/agency issuance: does it change a rule table, a report, or a deadline? Enter it in the backlog with its effective date; apply rule-table changes as Flyway data migrations with new effective-dated rows, never by editing old rows.

### Reviewing code or specs
Flag: a hard-coded rate or threshold; a balance or lock check only in the UI; any delete/update path on posted data; a money computation without a cited rule; an accrual or allocation computed without a rule table; a close step that is manual memory rather than a checklist row; a judgmental posting with no CPA approval step.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 4 for posting rules, COA mapping, period lock and rule-table values; Tier 3 for other money code.
- **Baseline rules that bite hardest here:** §11 (worked examples as tests), §12 (integrity), §13 (ledger data is a controlled contract), §20 (an unknown rate stops the work), AI-CODE-002 (no invented accounting rules), AI-CODE-004.
- **Note:** A money rule is DONE only with CPA approval recorded (§29). AI never approves it.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/1.00-accounting-and-domain-knowledge.md` | Core accounting skills: double entry, cycle, COA, FS, AR/AP, payroll, inventory costing, bank rec, internal controls, standards, tax, audit trail | Orienting on what the engine must compute; developer accounting literacy |
| `references/1.09-treasury-and-cash-management.md` | Cashier shifts, remittances, cash in transit, e-wallet/card settlements, bank rec auto-matching, petty cash, disbursement controls, cash forecast, treasury KPIs | Building cashier-session, bank-rec, settlement or petty-cash features |
| `references/1.12-fixed-asset-management.md` | Asset registry, capitalization, depreciation run, maintenance, disposal gain/loss, physical verification | Building the fixed-asset module or depreciation posting |
| `references/1.15-management-accounting-and-budgeting.md` | Dimensional COA/cost centers, budgeting, variance analysis, consolidation and intercompany, profitability | Designing GL dimensions, budgets, variance packs or consolidation |
| `references/1.17-period-end-close-and-the-reporting-cycle.md` | Close checklist engine, recurring/reversing entries, accruals, soft close vs. hard lock, tie-outs, year-end, close KPIs, close pack | Anything touching periods, locking, close console or year-end |
| `references/5.05-financial-reporting-and-audit-standards.md` | PFRS / PFRS for SMEs, SEC filings, PSA auditor expectations | Designing FS report formats or audit-facing features |
| `references/5.12-implementing-philippine-accounting-rules-without-an-in-house.md` | The ten skills for being "the accountant": regulations as specs, PFRS for SMEs, effective-dated rule tables, compensating controls, BIR-exact reports, worked-example tests, CPA engagement, policies memo | Any money rule, rule-table design, test fixtures, or CPA/policy question |

## Related skills

- **cas-ph-tax-bir-compliance** - VAT, withholding, percentage tax, BIR forms, books of accounts formats, accreditation, control register.
- **cas-industry-domains** - per-business posting scenarios (installment sales, repossessions, commissary transfers, hotel folios), internal audit and SoD (1.14).
- **cas-database-data** - DDL authorship, dual-engine schema, rule-table storage, BI and KPI dashboards.
- **cas-audit-trail-iam** - immutable audit trail mechanics and posting permissions.
- **cas-testing-tdd** - test infrastructure for worked-example fixtures and negative tests.
- **cas-javafx-ui-reports** - journal entry screen, close console UI, FS and books report design.
- **cas-backend-architecture** - service-layer invariants, config-driven design (3.23), no-DELETE rule (3.10).
- **cas-offline-sync-pos** - cashier sessions and gap-free numbering at offline terminals.

## Regulatory note

Rates, forms, thresholds, filing frequencies and SME eligibility criteria change with TRAIN/CREATE-era issuances and SEC/FRSC revisions. Verify every value against the current BIR/agency publication at implementation time and carry it as effective-dated, source-cited rule-table data. Nothing here replaces a signed CPA opinion on the company's final accounting policies; the accounting policies memo lives in the repo beside the code. (5.12)
