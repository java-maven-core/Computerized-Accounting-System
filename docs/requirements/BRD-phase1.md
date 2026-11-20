# BRD: Phase 1 (Core Books)

Business requirements document, framework 2.16. It holds the **business needs** that the system requirements in `SRS-phase1.md` trace back to.

| Field | Value |
|---|---|
| Document ID / version | BRD-P1 / 0.1 |
| Status | **DRAFT** (WI-0002, 2026-11-20). Written by Claude Code from facts already confirmed in `docs/project-profile.md` §1 and PROP-0001 P3. **No business need here has been signed** |
| Required sign-offs (2.16 #6) | Owner (business needs): PENDING, Marlon Sayson. External CPA (money needs, BN-03…BN-06): PENDING, not yet engaged. QA (testability): PENDING, holder per profile §5 |
| Change rule | Changes go through a PR with impact analysis; a changed need re-signs (2.16 #8) |

## 1. Business context
- A multi-line Philippine enterprise: motorcycle, mobile phone and appliance retail; logistics and distribution; marketing; a hotel and restaurant; a central commissary (profile §1).
- **There is no in-house accountant.** The system must carry the controls an accountant would apply, and an external CPA validates the money rules (5.12).
- The system must be **accreditable by the BIR** as a computerized accounting system (5.1).

## 2. Phase-1 objective
Stand up the **core books**: a trustworthy general ledger with its controls, on which every later business-line module posts. Confirmed scope (PROP-0001 P3): walking skeleton, audit-trail writer, access control, chart of accounts, effective-dated rule tables, journal entry and posting engine, period open / soft-close / lock, trial balance.

**Out of phase 1 (recorded deferrals, not dropped scope):** live BIR e-invoice transmission (the design stays ready for it); BI and Power BI; the seven business-line modules.

## 3. Business needs

| ID | Need | Why (source) |
|---|---|---|
| BN-01 | Every change to the books can be traced to who did it, when, and why | BIR accreditation needs an immutable audit trail (5.1); no accountant reviews entries by hand (5.12 #4) |
| BN-02 | Only authorized people can do each action, and conflicting duties are separated | Fraud prevention and SoD (1.14, 5.12 #4) |
| BN-03 | The books always balance: an unbalanced entry can't be saved | The posting engine replaces the accountant's check (5.12 #4) |
| BN-04 | Posted records are never edited or deleted; mistakes are corrected by reversal | Books of accounts must stay intact (profile §13; 1.17) |
| BN-05 | Rates and rules change by date without a software release, and every rule cites its source | Rule changes are frequent; the CPA and BIR must see why the system computes what it does (5.12 #3, #10) |
| BN-06 | Registered document numbers have no gaps and are never reused | BIR registration of invoice series (5.1; profile §13) |
| BN-07 | A closed period can't be changed except by entries in a later period | A reliable close for the CPA and auditors (1.17) |
| BN-08 | Management and the CPA can see a trial balance for any period | The basis of statements and the close (1.17) |
| BN-09 | Business-line modules can be added later without rebuilding the core | The seven lines arrive in phase 2 onward (3.22; `REPO-MAP.md`) |
| BN-10 | Records stay retrievable for the retention period: statutory floor **5 years** for books (NIRC Sec. 235 as amended by RA 11976), proposed policy 10 years + legal hold | `docs/registers/data-classification.md` §4. (Framework 5.7's "10 years" predates RA 11976: ISS-015) |
| BN-11 | Employee and customer personal data is protected | Data Privacy Act, RA 10173 (5.6) |

## 4. Success measures
Not yet defined. Measurable targets need the owner's input. NT-01 to NT-06 (profile §11) are system targets, not business success measures.

## 5. Feasibility (2.16 #2)
**NOT_RUN.** The four lenses (technical, economic, operational, schedule) haven't been walked.
- **Technical:** partly answered by ADR-0002 and the confirmed stack.
- **Economic:** depends on G12 (budget for the CPA, the pentest and the private repo).
- **Operational:** depends on G5 (what the business uses today).
- **Schedule:** depends on the BIR accreditation calendar.

## 6. Open items
- G4: legal and tax profile (one company or several, TINs, VAT status per line). It shapes BN-05, BN-06 and the chart of accounts.
- G3: whether invoices fully replaced official receipts under RA 11976 / RR 7-2024. **Unverified**; affects BN-06.
- G6: hosting and retention method. Affects BN-10.
