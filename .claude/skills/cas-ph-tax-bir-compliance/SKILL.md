---
name: cas-ph-tax-bir-compliance
description: Philippine tax and regulatory compliance for this CAS project - BIR CAS/POS accreditation (RR 17-2008, RR 10-2006), BIR-format books of accounts, registered invoices and gap-free numbering, VAT, percentage tax, withholding on compensation and expanded withholding, income tax, DST, BIR forms (2550Q VAT, 2551Q percentage tax, 1601C, 1601EQ, 1604C, 1604EQ, 2316, alphalists), e-invoicing under RA 11976 / RR 10-2023, eBIRForms/eFPS, SSS/PhilHealth/Pag-IBIG and 13th month, Data Privacy Act RA 10173, 10-year retention, ISO 27001, PCI DSS, systems audit and CAATs, contracts, obligations and control registers, enforcement modes, Z-reading and machine registers. Use whenever computing a tax, building a tax report or e-invoice adapter, designing a control, preparing an accreditation pack or demo, researching a BIR issuance, or reviewing compliance of a module.
---

# Philippine Tax, BIR & Compliance Engineering

This skill covers what the law and the BIR require of the CAS and how those obligations become working, testable, evidence-producing system behavior. In the Philippines the BIR must accredit a CAS before it can legally keep books, so compliance is a design requirement, not an afterthought (5.0). The stance: research rules from primary sources in hierarchy order, record them in an obligations register, engineer each into a classified control with evidence, and have a licensed professional (CPA, counsel, compliance officer, RDO) confirm interpretations before they become system behavior.

## Core rules

1. **Accreditation before go-live, per system version and per branch.** Major changes require amendment or re-accreditation; map SemVer to it (MINOR = amendment-likely, MAJOR = re-accreditation) and file before that version's BIR documents go live. (5.1, 5.15 #7)
2. **Generate BIR books from the system**: General Journal, General Ledger, Cash Receipts, Cash Disbursements, Sales and Purchases Journals, subsidiary ledgers, with required particulars (date, reference, TIN, debit/credit). (5.1, 5.8)
3. **Invoices/receipts use sequential, non-reusable, gap-free numbering** with audit reports, and carry registered name, TIN, business address, VAT registration status and VAT breakdown (ATP for printed forms, or system-generated under accreditation). (5.1, 5.8)
4. **Tax engine supports every tax type in 5.2**: VAT (input/output ledgers, VAT-inclusive vs. exclusive pricing, monthly VAT data, summary lists), percentage tax per client/transaction, compensation withholding and 2316, creditable/expanded withholding with supplier tax profiles and per-invoice withholding and alphalist export, income tax book-to-tax data and MCIT monitoring, DST flagging of taxable documents. (5.2)
5. **Master data carries TIN, address and tax codes for every supplier/customer** - alphalists depend on it. (5.8)
6. **Every rate, threshold, bracket and deadline is effective-dated, source-cited rule-table data**; reconcile amending issuances chronologically so back-dated entries compute under the rule then in force. (5.12 #3, 5.13 #6)
7. **No hard deletes, immutable logs, period closing controls** - BIR and PSA audit expectations. (5.8)
8. **Retain books and records for 10 years** (RMO 22-2015) with backup, archival and legacy-data retrieval that survives software upgrades. (5.7)
9. **E-invoicing is designed-in architecture**: an e-invoice adapter (outbox, storage, retry) behind a feature flag, built to BIR technical specs, activated when the phase-in reaches the company's class. Tax reports map cleanly to eBIRForms/eFPS screens. (5.3, 5.15 #6)
10. **Personal data under RA 10173**: lawful processing, security measures, 72-hour breach notification, DPO/PIA where applicable. (5.6)
11. **Stay out of PCI scope**: never store card numbers or CVV; tokenized terminal/gateway integration. Treat ISO/IEC 27001 as the security blueprint even without certification; tag each control with the standard it satisfies. (5.9)
12. **Prevention first**: prevent at entry > block at posting > detect in reports > correct at close. Every control states its class (preventive / detective / corrective). (5.14 #1)
13. **Enforcement mode matches consequence**: hard block (money-critical, legally required), warning with recorded approval (judgment-dependent), soft flag + report (informational). Decided with the process owner and, for money rules, the CPA - recorded and dated, never by a developer alone. (5.14 #2)
14. **No control enforced only in the UI**: UI is advisory; the service-layer invariant is authoritative; DB constraints are the last resort; batch/report detection catches the rest. (5.14 #3)
15. **Fail closed**: a missing config or rule row blocks the posting rather than defaulting. (5.14)
16. **Every control produces its own evidence** (before/after values, actor, timestamp, approvals, archived filed forms, exception runs) so "show me this rule enforced" is a query. (5.14 #5, 5.10)
17. **A control change is a compliance event**: versioned, effective-dated, signed by CPA/owner before shipping, in-flight data reconciled under old and new rule. (5.14 #8)
18. **Vendors claim, regulation decides**: a vendor's "BIR-accredited" stamp does not transfer to our deployment; verify against the regulation and the RDO. (5.15 #9)
19. **Researcher is not interpreter**: every confirmed obligation or machine-requirement row carries the confirmer's name and date. Nothing here is legal advice. (5.11, 5.13 #9, 5.15 #10)

## How to apply

### Implementing a tax computation or report
1. Find or create the obligations-register row (obligation, citation with hierarchy place, effective dates, who complies, deadline/cycle, consequence, discharging feature).
2. Store rate/base/threshold in the rule table with `effective_from` / `effective_to` and citation; look it up by transaction date; refuse if missing.
3. Encode the BIR/agency worked examples verbatim as tests before the code.
4. Generate the form/alphalist/books from posted GL data - never re-keyed - in the prescribed layout or file format (e.g. DAT alphalists, summary lists of sales/purchases).
5. Add the control register row and a negative test.

```java
// Rule lookup by transaction date - fail closed
BigDecimal vatRate = ruleTables.find(RuleType.VAT_RATE, "STANDARD", txnDate)
    .orElseThrow(() -> new MissingRuleException(RuleType.VAT_RATE, txnDate));
```

### Designing a control (the control register)
For each obligation record: control ID, obligation row, class, mode, layer, automated test reference, evidence produced. Then:
- Implement at the right layer (service invariant + DB constraint; UI only as feedback).
- Write negative tests that attempt the forbidden thing: post unbalanced, delete a posted entry, exceed credit limit without authority, backdate past an effective date, act under the wrong role (SoD matrix tests).
- Add a UAT scenario with the process owner so the control fits the real workflow.
- Where the system cannot prevent (offline POS, single-clerk branch), enforce what it can (sequence integrity, totals capture, tamper-evident logging), detect the rest (variance at sync, blind counts, Z-report reconciliation), and register the residual risk as an accepted deviation with an owner. (5.14 #6)

### Module compliance build checklist (5.14 #9)
Register rows -> discharging features built -> controls implemented with class/mode/layer -> negative tests green -> evidence verifiable -> gap analysis clean (every applicable obligation has a working control; none unowned) -> owner + CPA sign-off.

### Researching a regulation (5.13)
- Read in hierarchy order: RA -> IRR -> RR -> RMC/RMO -> form instructions; later and more specific governs. A rule found only in a circular is not verified until traced to its statutory authority.
- Determine applicability first (VAT vs. non-VAT and threshold, entity size, industry registration, branch level) and record why it applies or was excluded.
- Extract deadlines and cycles into the register so the compliance calendar and reminder engine are generated from data.
- Research penalties/consequences to size priority; unknown consequences are researched or the acceptance documented.
- Horizon-scan pending bills and draft IRRs; log them as flagged backlog items; review monthly.
- End with register rows confirmed by the CPA/counsel/compliance officer, not a prose memo.

### Machine compliance: CAS, POS, special-purpose machines (5.15)
- Classify each machine (CAS server, POS terminal, SPM) with the why, before drafting any application.
- Extract machine requirements: sequential non-reusable numbering, no deletion/overwrite of recorded sales, gross sales reconstructable per shift/day, Z-reading and reset rules, date/time integrity, backup and retention, declared security features.
- Build the Z-reading/reset workflow as a state machine with its own log, not a print button.
- Keep a machine register (each terminal, printer, CAS server: classification, accreditation status, declared version, branch) and keep the hardware compatibility matrix aligned with the accreditation declaration; check declaration drift at every plug-in.
- Treat the RDO as a source: record its checklist and demo expectations with officer name and date, refreshed per application.
- Maintain a repo-versioned demo/inspection runbook (live sample transactions, Z-reading, audit-trail walkthrough, offline recovery, backup demo) and rehearse it.

### Accreditation / audit pack (5.1, 5.10)
Sworn application, system documentation (flowcharts, data dictionary, ERD), sample computer-generated books and reports, hardware/software specs, security and backup features, system demo. The same pack doubles as the systems-audit pack: architecture, control list, version traceability, evidence samples. Run a quarterly self-audit (user-access reviews, change-log inspection, restore drills) and CAAT queries in SQL: recompute the trial balance, verify gap-free invoice numbering, flag duplicate suppliers and odd-hour postings. Write findings as condition -> criteria -> cause -> effect -> recommendation, with severity, into the backlog.

### Payroll statutory (if payroll included, 5.4)
SSS, PhilHealth, Pag-IBIG employer/employee shares from effective-dated bracket tables, monthly contribution reports and remittance files; 13th-month and other benefits exemption cap; minimum wage earner exemption; 2316 to every employee by January 31 of the following year.

### Legal documents (5.11)
Document attachments on every master and transaction (versioned, metadata-tagged by type, party and dates, access-controlled); a deadline/reminder engine for contract renewals, mortgage releases and permit expiries; dealership terms become system parameters. Lawyers draft and sign; the CAS records, reminds and proves.

### Reviewing a change
Flag: a hard-coded rate or deadline; a control only in the UI; a default where a missing rule should block; a control without evidence or register row; a control/threshold change without effective date and sign-off; card data at rest; a release that prints BIR documents without a scheduled amendment filing; a declared hardware/version that no longer matches deployment.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 4.
- **Baseline rules that bite hardest here:** §2 level 2 (current law outranks the framework's text), §3 (verify, never assume), §12, §20, §33 (accredited-tag release item), AI-CODE-002.
- **Note:** ISS-001 is fixed in framework v2.93: the quarterly VAT return is 2550Q (revised under RMC 68-2024) and 2551Q is the percentage-tax return. That was verified against secondary sources only, so confirm the primary BIR text before encoding it in a rule table.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/5.00-compliance-and-professional-knowledge.md` | Why compliance is a design requirement (BIR accreditation) | Orientation |
| `references/5.01-bir-cas-accreditation-and-books-of-accounts.md` | RR 17-2008, application contents, per-version/branch approval, required books, registered invoice content, ATP | Accreditation pack, books reports, invoice printing |
| `references/5.02-philippine-tax-types-the-system-must-support.md` | VAT, percentage, compensation and expanded withholding, income tax, DST: rules, forms, system duties | Any tax computation or tax report |
| `references/5.03-e-invoicing-and-e-filing-readiness.md` | RA 11976 / RR 10-2023 e-invoicing, eBIRForms/eFPS, ePayment, digital submissions | E-invoice adapter, e-filing exports |
| `references/5.04-payroll-statutory-obligations.md` | SSS/PhilHealth/Pag-IBIG, 13th month, MWE exemption, 2316 | Payroll module |
| `references/5.06-data-privacy-and-security.md` | RA 10173, NPC rules, breach notification, DPO/PIA | Handling personal data |
| `references/5.07-record-retention.md` | 10-year retention (RMO 22-2015) | Backup, archival, migration design |
| `references/5.08-how-bir-requirements-drive-your-system-design.md` | BIR requirement -> system feature table | Scoping features from BIR requirements |
| `references/5.09-standards-and-frameworks-compliance.md` | PFRS, PSA, ISO 27001/27701/25010, NIST CSF, PCI DSS, COBIT/ITIL, ISO 9001/22000/HACCP, SOC reports | Security design, payments, claiming alignment |
| `references/5.10-systems-audit-and-it-assurance-skills.md` | IT audit method, GCC, application controls, control testing, CAATs, evidence, findings | Self-audit, audit evidence, CAAT queries |
| `references/5.11-legal-and-contract-management-skills.md` | Contracts, chattel mortgages, deeds, dealership terms, leases, retention decisions | Document attachments, reminder engine |
| `references/5.13-compliance-research-and-regulatory-analysis-skills.md` | Hierarchy reading, applicability, obligations register, deadlines, penalties, reconciliation, gap analysis, horizon scan, confirmation loop | Researching any regulation |
| `references/5.14-compliance-implementation-and-control-engineering-skills.md` | Control classes, enforcement modes, placement, control register, evidence, compensating controls, negative tests, change control, module checklist | Building or reviewing any control |
| `references/5.15-machine-compliance-research-skills-cas-pos-and-special-purpo.md` | Machine regulation stack, classification, technical requirements, RDO procedure, declarations, e-invoice spec, amendment calendar, demo readiness | POS/CAS accreditation, Z-reading, machine register |

## Related skills

- **cas-posting-engine-accounting** - posting engine, rule-table model, PFRS for SMEs, period close, the CPA engagement (5.5, 5.12 live there).
- **cas-industry-domains** - per-business obligations (DTI, DOE, LTO, FDA, DOT, DOLE), internal audit and SoD (1.14).
- **cas-offline-sync-pos** - POS peripherals, offline sync, gap-free numbering across the online/offline divide.
- **cas-audit-trail-iam** - immutable audit trail and permission engine that produce control evidence.
- **cas-security-observability** - security controls, logging, secure development standards.
- **cas-release-cicd** - SemVer, release tags, amendment calendar wiring.
- **cas-module-plugins-variants** - plug-in discipline (3.22) and the amendment rule at plug-in.
- **cas-business-analysis** - deep-research method, source maps, requirements traceability (2.x).
- **cas-database-data** - register schemas, retention/archival, CAAT SQL.

## Regulatory note

BIR issuances (RRs, RMCs, RMOs), rates, thresholds, form numbers, filing frequencies, RDO procedures, machine-class definitions and the e-invoicing phase-in change frequently and vary locally. Every fact in the references is to be verified against the current bir.gov.ph issuance, agency publication or the RDO at implementation time, carried as effective-dated, source-cited rule-table data, and confirmed by the CPA/compliance officer before it becomes system behavior. In particular, confirm the return form number for each tax type against current BIR forms before building a report. Framework v2.93 corrected the VAT return to 2550Q (ISS-001).
