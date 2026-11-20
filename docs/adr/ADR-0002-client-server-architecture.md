# ADR-0002: Desktop clients + central Quarkus server (option A)

| Field | Value |
|---|---|
| Decision ID | ADR-0002 |
| Status | **ACCEPTED** |
| Date | 2026-11-20 |
| Decision owner | Marlon Sayson, technical/architecture owner (project profile §5) |
| Approval | APR-0005 (PROP-0001 G1, owner reply "confirm A") |
| Risk tier | 3: system architecture; affects every module, security boundary and deployment (COMMON_STANDARDS §28) |
| Resolves | PROP-0001 **G1** |
| Supersedes | the standalone-desktop design in `JavaFX Project Structure Template.md` (corrected in the same change) |
| Related | ADR-0003 (option C, documented alternative, not adopted); ADR-0001 (core build order); `REPO-MAP.md` |

## Context
Two project documents disagreed on the system's basic shape:
- **`JavaFX Project Structure Template.md`** described a standalone JavaFX app. Business rules sat in `service/` and SQL in `repository/` (JDBC), inside the desktop program, talking directly to the database.
- **The skills framework** describes desktop clients calling a central REST API over the branch network or VPN (3.7, 3.18). PostgreSQL sits behind the server (3.15, 3.67). POS terminals keep a SQLite store so they can sell offline and sync later (3.79–3.83).

`REPO-MAP.md`'s `-server` module parts and `apps/cas-server-app` depend on which design applies.

## Decision
**Option A.** The CAS is built as:
1. **`cas-server`**: a central **Quarkus** application that owns every business rule, posting, permission check, document number and audit event. It is the only component that talks to the books database (**PostgreSQL** in production, 3.67).
2. **`cas-client`**: **JavaFX** desktop clients at HQ and branches. They hold **screens only** and call the server's REST API (contracts in `-contract`, 3.32). **No database credentials and no SQL on client machines.**
3. **Offline POS terminals:** a local **SQLite** store with a transactional **outbox**. Sales continue during outages, invoice numbers come from **reserved ranges** issued by the server, and the terminal syncs on reconnect (3.79–3.83).

## Rationale
- **Security boundary.** Credentials and rules stay on the server. A branch PC can't bypass a rule or reach the books directly (3.61 one authorization check, 3.65 one transaction path, 3.91).
- **One set of books.** All seven businesses and every branch post to one database, so consolidation, the trial balance and BIR books come from one place (1.15, 5.1).
- **Branches keep selling offline.** This is designed in (3.79–3.83), not bolted on, and brownouts are a known operating condition.
- **Upgrades are controlled.** The server is updated once, and clients and terminals are version-checked against it and the accredited tag (3.86–3.90).
- **The specification already assumes this shape.**

## Alternatives considered
| Option | Why not chosen |
|---|---|
| **B.** Standalone desktop app → central DB over the network | Database credentials and rules on every PC; no offline selling; conflicts with 3.61/3.65 and the 3.79–3.83 offline family |
| **C.** Standalone app with a local DB per branch, consolidated later | Many sets of books to reconcile, harder gap-free numbering and per-branch operations. **Documented in full in ADR-0003** as an alternative and a possible contingency |

## Consequences
- **`REPO-MAP.md`:** the G1 dependency is resolved. The `platform/cas-core-server`, `<module>-server` and `apps/cas-server-app` parts stand as mapped.
- **`JavaFX Project Structure Template.md`** is corrected in this change. The client keeps screens, ViewModels and API calls; `service/` and `repository/` code belongs to the server.
- **Migrating `cas-desktop`:** its future business and SQL code goes to the server, and the desktop keeps only screens (ISS-012).
- **G2 (numbering):** allocation happens on the server with a locked counter row (3.63), plus ranges for offline terminals. Still to be decided under G2.
- **G6 (hosting and retention)** is now unblocked: the central server and database need a home and a 10-year retention plan (5.7). Still to be decided under G6.
- **New work the core must build:** the REST layer, authentication between client and server (3.59–3.61), and the sync subsystem. Phase 1 (P3) covers the core first.
- **Reversal:** changing architecture later would need a new ADR superseding this one.
