# CAS Deviation and Exception Register

Every approved departure from a rule, standard or framework section (framework 2.3 #4, 3.43; COMMON_STANDARDS §30, §31.1 exception record).

| Field | Value |
|---|---|
| Status | **DRAFT** (WI-0002, 2026-11-20). DEV-0001 records a decision the owner already approved (APR-0002); writing it down here doesn't approve anything new |
| Rules | An **undocumented deviation is a defect** (2.3 #4). Each row is narrowly scoped and time-bounded, and is reviewed at expiry; renewal needs a new decision; an expired row is invalid (§30) |
| Never waivable | The controls in `docs/project-profile.md` §13 can't appear here as deviations |
| Not deviations | Known defects (e.g. ISS-005: format failures, the JaCoCo 50% rule vs NT-03) are tracked as issues in profile §12 until fixed. A defect isn't approved, so it isn't a deviation |

## Register

### DEV-0001: Core build order differs from framework 3.70's text

| §30 field | Value |
|---|---|
| Rule IDs | Framework 3.70 (plug-in creation order as written). Related: 3.57, 3.60 |
| Requested deviation | Build the core in the order **skeleton → audit-trail writer → access control → GL/journal → module loader**, instead of the order 3.70's text implies |
| Scope and affected artifacts | Phase-1 build order; `docs/adr/ADR-0001-core-bootstrap-order.md`; `docs/continuity/work-items.md` ordering |
| Reason | 3.57, 3.60 and 3.70 disagree (ISS-002). Access control must record its own permission changes in the audit trail (3.61), so the audit trail has to exist first |
| Risk assessment | Low. It follows two of the three framework sections and the dependency logic; the only cost is a mismatch with 3.70's text until it's corrected |
| Compensating controls | ADR-0001 states the order; work-item dependencies enforce it |
| Approver and authority | Marlon Sayson, project owner and technical/architecture owner (profile §5); APR-0002, 2026-11-16 |
| Start | 2026-11-16 |
| Expiry / review date | Review **2027-02-14** (the profile's next review). It expires when framework 3.70 is corrected to match (the ISS-002 erratum), and the row then closes |
| Monitoring | Profile §12 ISS-002 tracks the pending erratum |
| Remediation plan | Correct 3.70 in the next framework version, then re-split the skills' references |
| Audit evidence | ADR-0001; PROP-0001 APR-0002 record |
| Status | ACTIVE |
