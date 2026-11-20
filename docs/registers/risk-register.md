# CAS Risk Register

The project's own exposures (framework 2.15; COMMON_STANDARDS §1 item 9, §31.1 risk record).

| Field | Value |
|---|---|
| Status | **DRAFT** (WI-0002, 2026-11-20). Risks seeded by Claude Code from the framework's seed list (2.15 #2) and this project's recorded issues. **The likelihood and impact scores are Claude's proposals**; the owner confirms or changes them at the first review |
| Owner / acceptance authority | Marlon Sayson, project owner (profile §5), for every row until other role holders are named. An **accepted** risk needs the owner's recorded decision, never silence (2.15 #4) |
| Scoring | Likelihood (L) and impact (I) on 1–5; exposure = L × I. **High ≥ 15**, medium 8–14, low ≤ 7 |
| Lifecycle | identified → scored → responding → closed (2.15 #9). A risk that happens becomes an issue or a deviation, and the link is kept |
| Review | Monthly, alongside an existing meeting (2.15 #7). First review: **2026-12-20**. Re-score on triggers: a new regulator issuance, a new branch, a missed milestone |

## Register

| ID | Risk | Category | L | I | Exp. | Response | Mitigation (designed action) | Contingency trigger | Status |
|---|---|---|---|---|---|---|---|---|---|
| RSK-001 | **No external CPA engaged.** Tier 4 work can't be approved; money rules risk being wrong or stalled | People / compliance | 5 | 5 | **25** | Mitigate | Engage a CPA, plus a named backup CPA (5.12 #7); budget via G12 | CPA not engaged by the first Tier 4 work item (WI-0012) | identified (already happening) |
| RSK-002 | **Key-person dependency.** One person holds the owner, technical, security and risk roles; SoD between author and approver is thin | People | 4 | 5 | **20** | Mitigate | Docs written for the next reader (6.2); scaffolds; a second reviewer for Tier 3+ work; name the other §5 roles | Owner unavailable more than 2 weeks | identified |
| RSK-003 | **The repository exists on one disk only.** It's committed locally, not pushed, with no off-machine backup; a disk failure loses everything | Technical | 3 | 5 | **15** | Mitigate | Create the private GitHub repo and push (needs owner confirmation), or an interim off-machine backup of the `.git` folder | Any disk warning; before any long absence | identified |
| RSK-004 | **Regulations change mid-build, or the framework's PH law text is wrong** (ISS-001 found one error; G3 unverified) | External / compliance | 4 | 4 | **16** | Mitigate | Rules as effective-dated data (5.12 #3); every rule verified against the primary BIR text; a named regulatory monitor (5.12 #9) | New RR/RMC affecting a rule table | identified |
| RSK-005 | **BIR accreditation timing gates every go-live** (5.1, 1.16) | Schedule / compliance | 3 | 5 | **15** | Mitigate | Accreditation calendar feeding the roadmap; accreditation evidence built as part of each module's DoD | Accreditation filing date slips | identified |
| RSK-006 | **Scope breadth.** Seven business lines invite scope creep | Schedule | 4 | 4 | **16** | Avoid | Phase-1 scope fixed (P3); modules plug in only after DoD (`REPO-MAP.md`); backlog discipline (6.1 #7) | A phase-2 feature requested during phase 1 | responding |
| RSK-007 | **Brownouts and sync failures lose sales or break numbering** (1.10) | Technical | 4 | 4 | **16** | Mitigate | Offline outbox, reserved ranges, three-count reconciliation (3.79–3.83); UPS; restore drills | Unreconciled day at any branch | identified |
| RSK-008 | **Branch connectivity too poor for central back-office work** (ADR-0002's main weakness) | Technical | 3 | 4 | 12 | Mitigate | Measure connectivity at real branches; ADR-0003 reconsideration triggers | Measured outages above the threshold set from measurements | identified |
| RSK-009 | **Personal-data breach or non-compliance** (RA 10173). DPO named 2026-11-20 (Michael Cuison); classification §1–3 owner-approved, DPO sign-off pending | Compliance | 3 | 5 | **15** | Mitigate | Name the DPO; approve the data classification; encryption and access rules per class; privacy impact assessment (5.6) | Any suspected breach (72-hour notification, 5.6) | identified |
| RSK-010 | **AI-generated work accepted without independent review.** 13 of 14 skills unreviewed (G10); illustrative names may be read as rules | Technical / governance | 3 | 4 | 12 | Mitigate | §26 contract; Tier 3+ human review; conformance suite (§22); G10 review pass | A defect traced to unreviewed AI output | identified |
| RSK-011 | **Retention can't be met** (5-year floor, 10-year proposed policy; records and backups must stay in the Philippines under RR 9-2009). Hosting and backups are undecided (G6) | Compliance | 3 | 5 | **15** | Mitigate | Decide G6 by ADR; backup plus restore drills; archive format that survives upgrades (5.7) | No G6 decision before WI-0010 needs a database | identified |
| RSK-012 | **Budget not approved** for the CPA, the pentest and the private repo (G12) | Financial | 3 | 4 | 12 | Mitigate | Present the costs to management as pending budget decisions | Budget refused or deferred | identified |
| RSK-013 | **Hardware lead times** against an accreditation-pinned compatibility matrix (3.21) | Schedule | 2 | 3 | 6 | Accept (phase 1 has no POS hardware) | Re-score at phase 2 planning | POS module planning starts | identified |
| RSK-014 | **Legacy systems not understood.** Four legacy repos exist; their role and the migration of opening balances are unknown (G5) | Technical / schedule | 3 | 4 | 12 | Mitigate | Answer the G4/G5 questionnaire; analyse legacy code before trusting it (3.20) | Cutover planning starts | identified |
| RSK-015 | **Build toolchain drift.** Spotless crashes on JDK 25 (ISS-009); other machines and CI may run Maven on the wrong JDK | Technical | 3 | 2 | 6 | Mitigate | Maven Enforcer `requireJavaVersion` (ISS-009's proposed fix) | CI set-up | responding |

**Top exposures (≥ 15):** RSK-001, RSK-002, RSK-004, RSK-006, RSK-007, RSK-003, RSK-005, RSK-009, RSK-011.

**Not a risk register entry:** current defects (ISS-005, ISS-013) are tracked as issues in profile §12, because they have already happened.
