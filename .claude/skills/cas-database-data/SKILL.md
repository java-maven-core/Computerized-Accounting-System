---
name: cas-database-data
description: Database, DDL and data-layer craft for this Computerized Accounting System (CAS) project. Use it whenever writing or reviewing a Flyway migration or CREATE TABLE, choosing column types for money (DECIMAL(19,2)), indexes, CHECK/FK constraints, gap-free document numbering with SELECT FOR UPDATE, PostgreSQL vs MySQL vs H2 vs SQLite differences, dual-engine DDL and parity tests, db/migration folder layout and the assembled cas-full.sql schema, datasource and Agroal pool config, transaction boundaries, isolation, timeouts and deadlock retry, read-only reporting routes, the EngineAdapter class family, backups and ledger archival, the CSV data dictionary and COMMENT ON, master data (customer/supplier TIN dedup), BI/ETL reporting schemas, KPI dictionaries and dashboard standards. Also use for SQL queries such as running ledger balances, chart-of-accounts trees, or EXPLAIN ANALYZE tuning.
---

# CAS Database & Data

This skill covers how the CAS stores, reaches and describes its data: PostgreSQL as the production default (MySQL a maintained alternative, H2 for tests only, SQLite for offline terminals), Flyway migrations as the single source of schema truth, one specified connection and transaction policy, and a generated data dictionary that doubles as the BIR accreditation data section. Its stance is that the database is where an accounting system lives or dies: every CREATE statement is derived and documented, every connection goes through one door, every engine difference is declared as data, and every claim is proven by CI rather than remembered.

## Core rules

**Types, constraints, transactions**
- Money is `DECIMAL(19,2)` end to end (DB, DTOs, UI); quantities `DECIMAL(19,4)`; never FLOAT/DOUBLE. Timestamps timezone-aware, stored UTC and displayed Manila time. (3.15 #2, 3.52 #2, 4.4 #5)
- Posting a journal entry and updating balances succeed or fail together (ACID). (3.2)
- **Gap-free numbering**: allocate the next invoice/entry number by updating a counter row with `SELECT ... FOR UPDATE` inside the posting transaction itself; never `MAX(id)+1`, never client-side, never a post-commit step. UNIQUE on document number per branch is the DB anchor. (3.15 #3, 3.52 #3)
- The DB proves what it can column-locally (CHECK, FK, UNIQUE, NOT NULL, effective-date overlap exclusion); aggregate invariants like debits = credits are enforced by the posting service in one transaction. Do not build trigger spaghetti; triggers only for mechanical tasks (audit stamping, updated-at), each documented. (3.15 #4, #7, 3.52 #3)
- Posting integrity is layered: DB checks -> transaction + row locks -> service validation -> UI validation. (3.15)
- Defaults: PostgreSQL READ COMMITTED (InnoDB defaults to REPEATABLE READ); optimistic vs pessimistic locking declared per aggregate; deadlock/serialization retry only for operations declared idempotent, bounded, with backoff. (3.15 #3, 3.63 #4, #5)
- **No external HTTP call inside a database transaction.** A retry around a non-idempotent post burns a BIR invoice number. (3.63 #5, warning)

**DDL authorship and location**
- Every CREATE statement cites its source in the module's architecture declaration; no table nobody asked for. Cross-aggregate references by ID, no boundary-crossing FKs. (3.52 #1)
- House DDL standard: snake_case names from the word register; column order identity -> business keys -> state -> money -> dates -> audit; NOT NULL by default with explicit defaults; code columns are FKs to rule tables, never free text; `COMMENT ON` for every table and column (the dictionary's truth lives in the migration). (3.52 #2, 4.4 #1)
- Every FK gets an index (PostgreSQL doesn't create one); every index names the query it serves or it is dropped. (3.52 #4)
- One migration per change, named for what it does (`V072__create_purchase_order_child_tables`), forward-only; applied migrations are never edited. (3.52 #5)
- Two-level location: the authoritative CREATE lives only in the owner's folder (`db/migration/core/` for shared core: masters, GL, rule tables; `db/migration/<module>/` per module); `/docs/schema/<module>.sql` and `cas-full.sql` are rendered by CI, never hand-edited or copied. No module writes DDL into another module's folder or into core; core money tables are authored with the CPA. Shared/multi-claimed tables go to core. (3.53)
- Flyway `locations` lists core then modules in declared load order; CI runs an empty-DB rebuild of the assembled schema on H2 and the real engine. (3.53 #2, #3)
- Standard audit columns on every transactional table (`created_by/at`, `posted_by/at`, revision/immutable flags); effective-dating as `valid_from`/`valid_to`. (4.4 #5, #6)

**Engines**
- PostgreSQL is the default (ADR); MySQL is the documented alternative with engine floor 8.0.16+ (CHECK constraints are ignored before that); H2 is test-only, never a deployment target and never proof; SQLite is the offline terminal store. (3.15, 3.54 #2, #5, 3.67 #1)
- Author DDL once against a portable subset; engine variants exist only where the difference map says so, as sibling files `V072__x__psql.sql` / `V072__x__mysql.sql`. Never commented-out alternatives or runtime `if(engine)` strings. (3.54 #1, #4)
- CI parity matrix on every migration PR: H2 + PostgreSQL Testcontainers + MySQL Testcontainers; a red MySQL is a red PR. (3.54 #5)
- Engine-specific behavior (timeout syntax, deadlock codes, lock substitution) lives only in the `EngineAdapter` family in `core/dbengine/`, driven by rendering/capability tables; engine literals anywhere else fail the build. (3.67 #2, #7, 3.68)
- Engine-version facts carry a "verified on vX.Y, date, by" line; verify against the actual versions at build time. (3.54, 3.67 warnings)

**Connections**
- One configured pool per environment; no module-owned JDBC URL; credentials only in profiles/secrets, never code or logs. A second, declared, read-only route serves reporting; the posting pool never serves month-end reports. The DB never accepts internet connections. (3.63 #1, #6)
- Separate DB users: app (read/write on schema), reporting (read-only), migration (DDL, pipeline-only). (3.15 #8)
- Transactions begin in the service layer via the core transaction template, one per aggregate invariant, never in controllers/UI; raw `DataSource.getConnection()`, manual JPA transactions or second pools in module code fail CI. (3.63 #3, 3.65 #2, #3)
- Pool exhaustion and timeouts fail fast with a named error envelope, never hang; statement timeouts are also set on the DB role. Pool budgets derive from the performance budgets. (3.63 #2, 3.65 #3, #4)
- The data-access subsystem is bootstrapped first, with the skeleton: pool profiles (dev/staging/prod/offline), transaction template, reporting route, health checks in `/q/health`. (3.64 #4, #6)

**Data, dictionary, BI**
- Data dictionary generated from the schema and enriched; never a parallel hand-maintained document. Migration and dictionary change in the same PR; deprecated fields recorded, never silently dropped. (4.4 #1, #8)
- Dictionary CSVs at `/docs/dictionary/cas-central.csv` and `/docs/dictionary/modules/<module>.csv` with fixed columns; UTF-8 without BOM, LF, RFC-quoted, parsed by a real CSV library; one edit direction only. (4.4 #10, #11)
- `dictionary-consistency` CI gate checks dictionary <-> seed structure CSVs <-> seed sample data; conflicts are fixed upstream (truth chain: migrations -> dictionary -> structure CSVs -> sample data). (4.4 #12)
- Analytics reads a copy (reporting schema or replica) via the read-only user; warehouse totals tie out to CAS reports before anyone sees a dashboard. (4.1)
- Masters: one golden record per customer/supplier/item/employee; dedup at entry (fuzzy search, duplicate-TIN blocking), merge never hard-delete; TIN and statutory fields validated and required before a supplier can be paid; supplier bank-account changes need dual approval + callback; BIR report generation refuses to run with unresolved master-data exceptions. (4.2)
- KPIs: no KPI without a dictionary row (formula, source, unit, decimals, directionality, owner, cadence, target source); targets are effective-dated config rows; every KPI shown vs target / prior period / same period last year, stamped "as of", traceable to a report that ties out. (4.3)

## How to apply

### Writing a new table / migration
1. Open the module's architecture declaration; identify the aggregate/entity, state column (from the transition table), rule-table FKs, and whether it is effective-dated.
2. Place the file in the owner's folder (`db/migration/core/` or `db/migration/<module>/`) with the next version and a descriptive name. Start from the scaffold's table skeleton, not a blank file.
3. Write portable DDL; if you need a partial index, exclusion constraint or TZ-type variant, put it in a `__psql`/`__mysql` sibling and cite the difference map.
4. Comment every table and column; index every FK; name each index's query.
5. Update the table register, the dictionary CSV row(s), and seed structure/sample CSVs in the same PR; let CI regenerate `/docs/schema/`.
6. Run the parity matrix (H2 + PostgreSQL + MySQL) and the empty-DB rebuild.

Illustrative portable core (PostgreSQL comment form; MySQL uses inline `COMMENT '...'`):

```sql
CREATE TABLE journal_line (
    id               BIGINT        NOT NULL PRIMARY KEY,
    journal_entry_id BIGINT        NOT NULL REFERENCES journal_entry (id),
    line_no          INT           NOT NULL,
    account_id       BIGINT        NOT NULL REFERENCES account (id),
    debit            DECIMAL(19,2) NOT NULL DEFAULT 0,
    credit           DECIMAL(19,2) NOT NULL DEFAULT 0,
    created_by       VARCHAR(64)   NOT NULL,
    created_at       TIMESTAMP     NOT NULL,
    CONSTRAINT ck_journal_line_amounts
        CHECK (debit >= 0 AND credit >= 0 AND NOT (debit > 0 AND credit > 0)),
    CONSTRAINT uq_journal_line UNIQUE (journal_entry_id, line_no)
);
CREATE INDEX ix_journal_line_account ON journal_line (account_id);  -- ledger by account
COMMENT ON TABLE journal_line IS 'One debit or credit line of a posted journal entry.';
COMMENT ON COLUMN journal_line.debit IS 'Debit amount in PHP; zero when the line is a credit.';
```

(Exact audit column set, identity strategy and timestamp type come from the house standard and difference map; the above shows the shape, not the final standard.)

Gap-free number allocation inside the posting transaction:

```sql
SELECT next_no FROM document_sequence
 WHERE branch_id = ? AND series_code = ? FOR UPDATE;
UPDATE document_sequence SET next_no = next_no + 1
 WHERE branch_id = ? AND series_code = ?;
```

On SQLite this is substituted with `BEGIN IMMEDIATE` and the single-writer discipline, through the adapter, never in module code. (3.67 #2)

### DDL review checklist (3.52 #7)
Every column backed by a dictionary row? Every FK indexed? Every money column `DECIMAL(19,2)`? Every table and column commented? Names from the word register? Audit columns present and in order? Effective-dating where required? No nullable "misc" columns? No cross-aggregate FKs? H2 + real-engine parity proven? File in the right folder, nothing hand-edited in `/docs/schema/`?

### Data access code
- Use the core transaction template / `@Transactional` service methods; never open connections in JavaFX controllers or repositories outside the template.
- Map retryable failures through `EngineAdapter.isRetryableDeadlock(SQLException)`, not literal SQLState/error codes (PostgreSQL `40P01`, SQLState `40001`, MySQL `1213` belong only in the adapters/rendering table).
- Engine type is read once from the config profile and resolved by CDI to one adapter; an unknown type refuses to start, naming the valid roles. No silent fallback to PostgreSQL. (3.68 #3)
- Adding an adapter capability: new interface method + every adapter updated in the same PR, or a capability-table row declaring the gap with its compensating control. (3.68 #4)
- Reports and BI queries use the read-only reporting DataSource.

### Connection tests to have (3.64 #7, 3.65 #6)
Rollback golden test (poisoned posting leaves zero rows and zero audit events); two-cashier test (double-post refused, 409); deadlock retry on the number allocator (one waits, both succeed, series gap-free); timeout test; pool-exhaustion test; read route refuses a write; same payload posted twice yields one entry. Run on real engines via Testcontainers; the offline pack on SQLite. Details in cas-testing-tdd.

### Queries and performance
Use CTEs and window functions (`SUM(...) OVER (PARTITION BY account_id ORDER BY entry_date, id)`) for running balances, recursive CTEs for the chart-of-accounts tree, views for report queries. Composite indexes on hot paths such as `(branch_id, entry_date)`; partial indexes (PostgreSQL only, in variant files) for open receivables. Diagnose with `EXPLAIN ANALYZE` / `pg_stat_statements` or the MySQL slow query log / `performance_schema`. Plan partitioning by period or an archive schema once volume justifies it, with an archival runbook and a retrieval path for closed years (10-year retention). (3.15 #1, #5, #6, #13)

### Data dictionary rows
Fixed CSV columns: `entity, table, column, data_type, precision, nullable, default, unit, code_domain, fk_to, glossary_term, provenance_source, consumed_by, audit_class, description, status, owner, notes`. Module files reference central definitions (audit columns, money typing, effective dating, sign conventions) and never redefine them. The accreditation export is central + every live module file with a `module` column, per SemVer tag, diffed against the previous accredited version. (4.4 #7, #10, #11)

### Dashboards and KPIs
Register the KPI in the dictionary first (with owner sign-off), read targets/thresholds from effective-dated config rows, build from the shared KPI component library, apply direction-aware colors from the design tokens, show baselines and "as of", link each card to its report, and flag (do not hide) a KPI that fails to tie out. Verify industry formulas (RevPAR, ADR, fill rate, DSO) against their standard definitions before encoding. (4.3)

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 3; Tier 4 for production ledger migrations.
- **Baseline rules that bite hardest here:** §13 (migrations are contracts: preconditions, validation, recovery), §6 (destructive actions), §12, AI-CODE-009/010, AI-CODE-014.
- **Note:** Never run a migration against a non-local database without explicit authorization and the release gate (§33).
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.02-database-skills.md` | SQL, ACID, platforms, backup basics | Orientation |
| `references/3.15-database-platform-skills-mysql-and-postgresql.md` | Engine choice, money types, isolation, numbering, guards, indexing, users, backup, partitioning | Any SQL, engine setup, locking, backups, archival |
| `references/3.52-table-ddl-authorship-skills.md` | House DDL standard, constraints, indexes, migration naming, table register, review checklist | Writing or reviewing any CREATE TABLE |
| `references/3.53-ddl-location-and-schema-assembly-skills.md` | `db/migration/core` and per-module folders, `/docs/schema/` rendering, load order, ownership | Deciding where DDL lives, schema assembly CI |
| `references/3.54-dual-engine-ddl-authorship-skills.md` | Portable subset, difference map, variant files, parity matrix | Engine-specific SQL, MySQL support, CI matrix |
| `references/3.63-database-connection-specification-and-design-skills.md` | Topology, pools, transaction model, isolation/timeout/retry, offline envelope | Designing connection/transaction policy |
| `references/3.64-database-connection-creation-skills.md` | Building the data-access subsystem, bootstrap, acceptance gate | Setting up datasources, health checks, first wiring |
| `references/3.65-database-connection-implementation-mechanics.md` | Transaction template, bypass grep, retry/idempotency, connection test pack | Implementing data access, writing connection tests |
| `references/3.66-database-connection-module-and-submodule-coverage-verificati.md` | Five checks per module, coverage matrix, sweeps | Verifying modules/jobs use the doors |
| `references/3.67-multi-engine-connection-consistency-skills.md` | Engine roles, rendering/capability tables, SQLite offline store, engine admission | Per-engine behavior, SQLite, adding an engine |
| `references/3.68-engine-adapter-implementation-mechanics.md` | `EngineAdapter` interface, per-engine classes, DI selection, contract tests | Writing or changing engine adapters |
| `references/4.00-data-and-analytical-skills.md` | Data analysis basics | Orientation |
| `references/4.01-business-intelligence-and-data-engineering-skills.md` | OLTP vs analytics, ETL, star schemas, BI tools, tie-out | Reporting schema, ETL, dashboards data |
| `references/4.02-master-data-management-and-data-governance-skills.md` | Golden records, dedup, stewardship, TIN fields, bank-account change control | Customer/supplier/item masters |
| `references/4.03-kpi-and-dashboard-standards-skills.md` | KPI registry, presentation, comparisons, layout, governance | Building any KPI or dashboard |
| `references/4.04-data-dictionary-and-field-documentation-skills.md` | Generated dictionary, CSV format, two-level dictionary, consistency triad | Dictionary rows, COMMENT ON, seed CSV checks |

## Related skills
- cas-backend-architecture: layers, aggregates, `@Transactional` services, ParametersService, REST idempotency.
- cas-posting-engine-accounting: what the journal, COA and rule tables must contain.
- cas-offline-sync-pos: outbox sync, terminal numbering, SQLite store usage.
- cas-testing-tdd: Testcontainers, seed packs, parity and connection test suites.
- cas-audit-trail-iam: audit event tables and writer, CPA read-only role, permissions.
- cas-ph-tax-bir-compliance: retention, accreditation pack, alphalists, TIN rules.
- cas-release-cicd: CI matrix jobs, migration pipeline, backups in ops.
- cas-security-observability: secrets, TLS, DB monitoring and logging.
- cas-javafx-ui-reports: KPI card components, report catalogue, JasperReports.
- cas-module-plugins-variants: multi-claimant table placement, module promotion to core.
- cas-business-analysis: CRUDE matrices, glossary/word register feeding names.

Regulatory and external facts touched here (10-year retention, BIR accreditation data-dictionary deliverable, TIN formats, industry KPI definitions) must be verified against the current BIR/agency or standards publication and carried as effective-dated, source-cited data rather than hard-coded; engine-version facts likewise carry their verification date.
