# ADR-0003: Per-branch database with consolidation (option C): documented alternative

| Field | Value |
|---|---|
| Decision ID | ADR-0003 |
| Status | **PROPOSED: documented alternative, NOT ADOPTED.** ADR-0002 (option A) is the accepted architecture |
| Date | 2026-11-20 |
| Decision owner | Marlon Sayson, technical/architecture owner |
| Requested by | Owner, with the G1 decision: "confirm A. however, create another for C" (APR-0005) |
| Risk tier | 3 (architecture); Tier 4 if adopted, because of books integrity and per-branch BIR accreditation |
| Related | ADR-0002 (accepted); framework 1.15, 3.63, 3.79–3.83, 5.1, 5.7 |

> **Why this record exists.** Option C is kept as a fully reasoned design, so it can be evaluated quickly if circumstances change. It is **not** the build target. Adopting it would need a **new ADR that supersedes ADR-0002**, plus owner approval (COMMON_STANDARDS §8).

## Context
Under option A, every branch depends on a central server for everything except POS selling, which works offline through each terminal's SQLite outbox. Option C asks what happens if **each branch runs on its own database** and HQ **consolidates** the branches' books periodically.

## The option C design (if it were adopted)
1. **One database per branch.** Each branch's books, transactions and document numbering live in a local database at the branch.
   - **Recommended form: a branch node.** A small local server (Quarkus + PostgreSQL) at the branch, with the branch's desktop clients calling it.
   - This keeps option A's rule that **database credentials and business rules stay off client PCs**, now enforced at branch level.
   - A pure "desktop app opens the database directly" form is **not recommended**, for the same security reasons that ruled out option B.
2. **HQ consolidation.** Branch transactions flow to an HQ database:
   - on a schedule (e.g. nightly), or at least before every period close;
   - through the same outbox/inbox machinery as offline sync (3.79–3.82): idempotent, ordered, checksummed.

   HQ produces consolidated statements and eliminates inter-branch and intercompany balances (1.15).
3. **Master data flows HQ → branch.** Chart of accounts, rule tables (rates), items, prices, users and permissions are owned at HQ and pushed to branches. HQ wins on conflict. **Transactions are never merged or edited** in transit (3.79's conflict law).
4. **Numbering per branch.** Each branch allocates its own gap-free series from its local database (3.63). This matches BIR's per-branch registration of invoice series (5.1), but every branch's series must be registered and monitored.
5. **Period close needs every branch.** A period can't be hard-locked at HQ until every branch has synced, been reconciled (the three-count of 3.81: sales = synced = posted) and been locked locally.
6. **Accreditation and retention per branch.**
   - Each branch node is a deployed CAS installation, inside the per-branch, per-version accreditation (5.1).
   - Each branch needs its own backups and its share of the **10-year** retention (5.7).
   - HQ's consolidated copy doesn't replace the branch's books.

## Trade-offs against option A
| Dimension | Option C | Option A (accepted) |
|---|---|---|
| Branch keeps working with no HQ link | **Everything** works locally: sales, AP, inventory, close prep | POS selling works offline; back-office functions need the server |
| Sets of books | **Many**, reconciled at HQ | **One** central set |
| Consolidated view | Delayed until branches sync | Real time |
| Gap-free numbering | Per branch, local, simple per branch; many series to watch | Central counter + reserved ranges for offline terminals |
| Master data | Pushed to every branch; risk of stale rates at a branch | Read live from one place |
| Upgrades | Every branch node upgraded and accredited; mixed versions possible | Server upgraded once; clients version-checked |
| Operations | A server, database, backup and monitoring **per branch** | One central server and database |
| Security surface | Many databases at many sites | One database behind one server |
| Failure blast radius | A branch failure stays local | An HQ outage affects back-office work everywhere (POS continues offline) |

## When to reconsider (triggers)
Re-open this ADR, with evidence, if:
1. **Measured** branch connectivity is too poor for option A's back-office work. Following COMMON_STANDARDS §16, the threshold is set from real measurements, not assumed.
2. Central hosting for the server and database **can't be provided** at the required availability (G6).
3. A **regulatory or contractual** requirement makes a branch keep its own books locally.
4. A business line gets a site that **must run fully independently** for long periods (e.g. a remote commissary or hotel).

**Partial path:** option A already contains a small version of C, the offline POS terminal store. If a trigger fires for only some sites, a **hybrid** ("branch node" profile for those sites only) can be designed as a new per-profile plug set (3.72 #6) without abandoning A. That too would need its own ADR.

## What would change if C were adopted
- **`REPO-MAP.md`:**
  - `apps/` gains a branch-node assembly and an HQ consolidation assembly;
  - `core/sync` grows into a full branch↔HQ replication subsystem;
  - modules stay **contract / server / client**.
- **ADR-0001's build order** gains a consolidation and sync step before the first multi-branch go-live.
- **New work:** branch provisioning, per-branch backup, consolidation reconciliation reports, per-branch accreditation evidence.
