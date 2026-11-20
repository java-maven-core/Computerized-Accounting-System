# CAS Operating Procedures

Migration, retry and replay, backup, recovery, release and emergency procedures (COMMON_STANDARDS §13, §14, §24, §30, §33; framework 3.86–3.90, 5.7).

| Field | Value |
|---|---|
| Status | **DRAFT** (WI-0002, 2026-11-20). These are **not runnable procedures yet**: there is no server, database, pipeline or hosting. The draft records the rules already decided, so later work builds to them, and marks every missing step BLOCKED with its reason |
| Owner | Project owner, Marlon Sayson, until the release authority is named (profile §5) |
| Blocking decisions | **G6** (hosting and retention), the stack compatibility matrix (3.92), and naming the release authority |

## 1. Schema migrations

**Decided rules:**
- Flyway only. Migrations live in the server's `db/migration/core/` and `db/migration/<module>/` (`REPO-MAP.md`, 3.53).
- They're applied **by the pipeline, never by hand** (3.87, 3.89), and are **forward-fix**: a released migration is never edited (§13).
- **No destructive migration of posted accounting data**, ever (profile §13).

**Before any migration runs against a non-test database (§13):**
1. Verify the target environment's identity.
2. Have the release authority's approval.
3. Take a fresh, verified backup (section 3).
4. Know the repeat behaviour.
5. Run it against representative data first.
6. Check the postconditions: row counts, control totals, constraints.

**BLOCKED:** the pipeline steps, environments and commands. They depend on WI-0010 and G6.

## 2. Retries, duplicates and replay

**Decided rules:**
- Every posting request and sync payload carries an **idempotency key**; a duplicate yields the original result, not a second entry (REQ-GL-007; 3.79–3.82).
- Database retries only for operations that are idempotent, with a retry limit and backoff (3.63).
- Offline outbox: ordered, checksummed and replayable. **Transactions are never merged or edited in transit** (3.79).
- Daily three-count reconciliation per terminal: sales = synced = posted (3.81).

**BLOCKED:** the retry limits and backoff values, which are NOT YET BASELINED (NT-04, §16).

## 3. Backup

**Decided rules:**
- Books and accounting records stay retrievable for the period in `docs/registers/data-classification.md` §4. The statutory floor is **5 years** (RA 11976 Sec. 33), and the proposed policy is 10 years plus a legal hold.
- Records and **off-site backups stay in the Philippines** (RR 9-2009).
- Backups are only trusted once a **restore has been tested**.
- Backups of RESTRICTED data are encrypted (`docs/registers/data-classification.md`).

**Interim (today):** the only copy of the repository is local, which is RSK-003. Until the owner confirms the GitHub repo, an off-machine copy of the repo folder is the stop-gap.

**BLOCKED:** the method, frequency, off-site location and retention schedule. They depend on G6.

## 4. Recovery

**Decided rules:**
- Recovery restores the books to a point where they reconcile: trial balance in balance, audit-trail chain intact, no numbering gaps.
- Data-integrity incidents are corrected **by reversal entries, never by editing posted data** (profile §13).

**BLOCKED:** recovery-point and recovery-time targets (not baselined), plus the restore runbook and drill schedule. They depend on G6.

## 5. Release

**Decided rules:**
- SemVer tags.
- The **BIR-accredited tag** marks the accredited version, and startup refuses a version that doesn't match it (3.72 #7, 5.1).
- Release states: built → staged → soaking → rolling → verified → closed (3.88), mapped to §5 in profile §9.
- **No production action without the release authority's approval** (§33; non-waivable).
- Approval is a separate record from the gate PASS.

**BLOCKED:** the pipeline, installer signing, rollout calendar and branch order (3.86–3.90). The release authority is not named.

## 6. Emergency changes (§30)

**Decided rules:**
- Only for a documented urgent threat, outage or data-integrity risk. **An ordinary deadline isn't an emergency.**
- Authority: the release authority, with the project owner carrying the change out (profile §5).
- Minimal scope, evidence preserved, **no hard deletes**.
- Retrospective review within **5 working days**. This window is a proposal and needs owner confirmation.

**BLOCKED:** the emergency authority isn't named.

## 7. Incidents and personal-data breaches

**Decided rules:**
- Personal-data breaches follow RA 10173's **72-hour** notification rule (5.6; verify against the NPC rules).
- The DPO leads.

**BLOCKED:** the procedure is unwritten. The DPO (Michael Cuison, named 2026-11-20) is to own and approve it.
