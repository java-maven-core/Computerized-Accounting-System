---
name: cas-offline-sync-pos
description: Offline-first POS and branch sync design for this CAS project (JavaFX terminals on SQLite, Quarkus central API). Use whenever the task touches the offline terminal, the outbox/sync queue, reconnect and sync triggers, idempotency keys on sync payloads, conflict resolution (HQ price change vs. offline sale), gap-free BIR invoice/OR numbering across offline terminals (reserved number ranges, reserve exhaustion), the offline banner, queue depth and sync-health screens, the fleet view, daily three-count reconciliation, brownout rehearsal and brownout E2E tests, receipt printers (ESC/POS, 80 mm thermal), cash drawers, barcode scanners, the device-abstraction layer, UPS and power resilience, the hardware compatibility matrix, or branch networking (VPN to the API, 443-only firewalls). Trigger even when the user just says sync, offline mode, POS, terminal, or receipt printing.
---

# Offline Sync, POS & Branch Connectivity

This skill covers how a branch keeps selling when the network or power fails, and how every sale queued in the dark reaches the books exactly once, in order, with gap-free BIR numbering and an audit trail. It also covers the physical side: the network path to the central API and the POS peripherals. The stance: the sync is one designed subsystem (specified, built, run, enforced, verified), not a table each module appends to. Offline is the default posture, and every failure mode gets a name, a UX and a test.

## Core rules

1. **The API is the only endpoint a branch reaches.** Branches connect to the central API over a site-to-site VPN (WireGuard/IPsec). Firewalls allow only 443 out to the API and nothing in. This keeps branch firewall rules simple, and per-branch latency counts toward the performance budget. (3.18)
2. **Servers and printers get static IPs, and nothing keeps a default password.** Peripherals must be addressable predictably, and default credentials on routers, printers and cameras are an open door. (3.18, 3.21 #7)
3. **Hardware sits behind a device layer.** Printer, drawer and scanner interfaces keep hardware variety out of business logic, so swapping a model is a configuration change, not a code change. (3.21)
4. **Printing is decoupled from posting.** The invoice number commits with the transaction, and the print job retries on its own. A jammed printer then blocks nothing and duplicates nothing. (3.21)
5. **The sync model is data: the sync register.** Each payload type is a versioned register row with its direction (outbound sales/payments/adjustments, inbound masters/prices/flags/permissions/availability), priority, ordering guarantee, retention and size budget. Code conventions drift, and registers can be validated. (3.79 #1)
6. **Triggers are configuration.** On reconnect, on schedule or on demand, set per branch, so a branch with poor bandwidth tunes its sync without a code change. (3.79 #2, 3.81 #3)
7. **The sale and its payload commit in the same local transaction (outbox).** A queued sale that didn't commit is a phantom. A committed sale without its payload gets lost. (3.80 #2, 3.81 #1)
8. **The POS never blocks on the network.** Design as if the line is down right now. Every reconnect is a bonus. (3.81 #1)
9. **Each payload type has a specified conflict rule. Nothing falls back to a default winner.** For masters, HQ wins per field class. Transactions are never merged: one sale is one idempotent payload. Numbering follows the terminal reserve rule. For price changes, the sale stands at its sale-time price and the variance becomes a report row routed to the owner. An unclassified conflict fails loudly. (3.79 #3, 3.82 #4)
10. **BIR numbering stays gap-free across the offline divide.** Terminals use reserved ranges: leases from the server while online, a bounded local reserve while offline. When the reserve runs out, selling stops and no number is skipped. At sync, reserved-but-unsold numbers are reconciled (rescinded) and never reused. One allocator, owned by the numbering service rather than the POS module, serves both the server and the terminal. (3.79 #4, 3.82 #5)
11. **The database enforces exactly-once.** Every payload carries an `Idempotency-Key`, and the server dedups it through a unique constraint inside a declared window. The replay test runs on the real engine, because agreement on H2 proves nothing here. (3.79 #6, 3.82 #3)
12. **Sync order is data.** Masters sync before the transactions that reference them, and flags before the surfaces they gate. A payload that arrives out of order is buffered or refused with the reason named. (3.79 #5)
13. **Sync states are explicit:** queued → sent → acknowledged → posted → reconciled. A partially failed batch resumes at the named payload. (3.79 #7)
14. **The outbox is money data at rest on a branch device.** Encrypt it at rest, integrity-check it, keep the cache small, and record sync events as first-class audit events. A stolen terminal follows the data-privacy incident path. (3.79 #8, 3.4)
15. **Only register-declared types enter the queue.** An undeclared payload type in the queue fails the build. A declared type that never enqueues is a dead row. (3.82 #2)
16. **Transport is bounded and breaker-protected.** Retries are bounded with backoff, and a circuit breaker trips after repeated failures. No external call happens inside a DB transaction at either the terminal or the server. Checksums are verified before a payload is applied. (3.82 #6)
17. **Conflicts become work items, never silent overwrites.** Each resolution writes an audit event and a report row. (3.81 #4)
18. **Old terminals are refused with an explanation.** Payload schemas stay backward-compatible within a declared window. A terminal below the payload floor is refused, the upgrade path is named, and the release check flags it. (3.81 #9, 3.82 #9)

## How to apply

### Writing sync or terminal-side code
- Enqueue only through the register-driven enqueuer. Never `INSERT` into the outbox directly from a module.
- Write the sale rows and the outbox row in one local SQLite transaction. SQLite allows a single writer, so keep terminal transactions short and serialized (3.82).
- Send outbound payloads after commit, never inside the transaction.
- Give each failure inventory item a named state and a UX message: reconnect mid-batch, duplicate delivery, partial ack, corrupt payload, resume after a days-long outage (3.80 #3). These are build inputs, not afterthoughts.
- Ask the numbering service for the next number (lease or local reserve). When the reserve is exhausted, refuse the sale and show the named reason on the banner (3.80 #4).

```sql
-- Server-side dedup: the database proves exactly-once (3.82 #3)
ALTER TABLE sync_ingest
  ADD CONSTRAINT uq_sync_ingest_idem UNIQUE (idempotency_key);
```

```java
// Shape only: register-declared type, same-transaction outbox, no network call inside
tx.run(() -> {
    saleRepo.insert(sale);                       // number already drawn from the reserve
    outbox.enqueue(PayloadType.SALE, sale, idempotencyKey); // rejects undeclared types
});
syncScheduler.nudge();                           // outside the transaction
```

### Adding a new payload type (add-a-payload checklist, 3.82 #8)
1. Add a sync register row (direction, priority, ordering, retention, size budget).
2. Write and version the payload schema.
3. Add a conflict class row with its winner, merge rule and audit event.
4. Write negative tests: duplicate, corrupt, out-of-order and unclassified conflict.
5. Show the new type in the fleet view.
6. Add the module DoD sync line: *payloads register-declared, schema-versioned, idempotency-proven, conflict-classified* (verified by machinery, not self-attested).

### Tests to write (the sync test pack, 3.82 #7)
- **Golden round-trip:** sale → queue → sync → post → reconciled. Assert one GL entry and one correlated event chain.
- **Negative set:** each case is refused or recovered with a named reason:
  - duplicate payload
  - corrupt payload
  - out-of-order arrival
  - reserve exhaustion (the first sale past the reserve is refused)
  - unclassified conflict
  - dead terminal resuming after days
  - rolled-back sale leaves no gap
  - reserved-unsold number is reconciled and never reused
- Run idempotency replays on the production engine (Testcontainers), not H2.
- **Brownout E2E, nightly:** sell offline → reconnect → sync → post → read the GL entry and the audit chain (3.81 #7, 3.83 #7).

### Screens and runtime UX (3.81)
- The status strip shows queue depth and last-sync time from the shell's first release.
- During reconnect, show "syncing — N items" with real counts and no silent spinner. Inbound syncs first, then the outbound queue in declared order.
- Reserve ladder: **warn → restrict (high-value sales) → stop selling**, each state named on the banner.
- The admin console provides a sync-health page (supervisor) and a fleet view (per terminal: version, last sync, queue depth, reserve state).
- Daily reconciliation report per terminal per day: sales count vs. synced count vs. posted count. A mismatch becomes a finding with an owner before the day ends.
- Sync telemetry beyond the health counters is a declared feature. It needs a privacy review and defaults to off.

### Creation acceptance: the brownout rehearsal (3.80 #6)
Kill the network on a test terminal mid-day and keep selling. The queue grows, the banner reports the outage honestly and the reserve counts down. Restore the network, sync, and walk through the evidence with the owner: no gaps, no duplicates, every conflict resolved per the table, and banner claims matching server reality. This is the one acceptance the owner has to attend. New terminals bootstrap from their first sync: table subset, identity envelope and numbering reserve (3.80 #7). Retire the paper-ticket workaround by ADR with a final reconciliation report (3.80 #8).

### Coverage verification (3.83)
For each module and submodule (derived from the registries, never hand-listed), compute five checks:
- (a) payload conformance
- (b) idempotency proof
- (c) numbering integrity
- (d) conflict conformance
- (e) evidence completeness

Modules without offline surfaces get the recorded verdict "server-only".

The verdict is one of: conforms / conforms-with-registered-deviations / non-conforming / planned. **Non-conforming blocks flag-on.** Also flag the following as findings:
- a submodule declared offline that never queues anything
- queued payload types that were never declared

### POS peripherals and branch hardware (3.21)
- **Receipts:** use raw ESC/POS for fast thermal output and the cash-drawer kick. Use the JasperReports pipeline for rich BIR-format receipts. Spool with retries and detect paper-out.
- **Scanners:** support keyboard-wedge, HID or serial behind the device layer. Biometric attendance imports go through their declared formats.
- **Compatibility matrix:** keep tested printer/scanner/terminal models and driver versions in the repo, aligned with the accredited configuration. Soak-test new hardware in one branch before fleet rollout.
- **Power and assets:** size the UPS for the server, the router and at least one POS lane. Script graceful shutdown and rehearse brownout recovery on real hardware. Tag terminals in the fixed-asset registry and keep a spare-peripheral policy per branch.
- **Networking:** troubleshoot layer by layer (link → IP → DNS → app) and log the result in the helpdesk KB. Keep a network diagram per branch in the ops runbook (3.18).

### Reviewing a PR that touches sync
Check for each of these:
- the payload type is declared in the register
- the outbox write sits in the sale's transaction
- the network call sits outside the transaction
- the idempotency key is present and backed by a DB constraint
- the conflict class is specified
- numbering comes from the allocator
- an audit event is written
- negative tests are present
- the payload schema version is bumped compatibly

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 3; Tier 4 for gap-free numbering.
- **Baseline rules that bite hardest here:** §14 (idempotency key, dedup committed atomically, outbox, ordering, explicit retry limits), §16, §6 (no blind replay of side effects).
- **Note:** Retry limits, backoff and reserve sizes are project values to be decided and recorded, not defaults (§14, profile §11).
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.18-networking-and-connectivity-skills.md` | Branch LAN, VPN to API, 443-only firewall, bandwidth/QoS, layer-by-layer troubleshooting | Designing branch network, firewall rules, connectivity monitoring |
| `references/3.21-pos-and-peripheral-hardware-skills.md` | Receipt printers (ESC/POS vs Jasper), scanners, device layer, UPS, spares, compatibility matrix, terminal physical security | Printing code, device integration, hardware spec for accreditation, power resilience |
| `references/3.79-offline-sync-specification-skills.md` | Sync register, triggers, conflict table, reserved-range numbering, ordering, idempotency, state model, queue security | Specifying or changing what syncs and how conflicts/numbering behave |
| `references/3.80-offline-sync-creation-skills.md` | Building queue, transport, reserve allocator, reconciliation engine, brownout rehearsal, terminal provisioning, paper-era retirement | Implementing the sync subsystem or its acceptance gate |
| `references/3.81-offline-sync-loading-and-usage-skills.md` | Queue-first usage, visibility (status strip, sync-health, fleet), reconnect order, conflicts as work, reserve ladder, daily three-count reconciliation | Building sync screens/reports or runtime reconnect behavior |
| `references/3.82-offline-sync-implementation-mechanics.md` | Enforcement map, register-only enqueue gate, dedup constraint, conflict evaluator, allocator mechanics, breaker transport, golden/negative pack, DoD line | Writing enforcement code, tests, PR checklist items |
| `references/3.83-offline-sync-coverage-verification-skills.md` | Registry-derived universe, five checks, declaration-vs-queue reconciliation, verdicts, sync matrix, brownout E2E, BIR evidence pack | Verifying sync coverage, flag-on gating, audit/accreditation evidence |

## Related skills
- **cas-ph-tax-bir-compliance**: BIR invoice/OR numbering rules, CAS/POS machine accreditation, Z-reports, data privacy incident path.
- **cas-database-data**: SQLite offline store, engine adapters, connection spec, `SELECT ... FOR UPDATE` numbering on the server.
- **cas-audit-trail-iam**: sync events as audit events, correlation IDs, offline identity envelope.
- **cas-module-plugins-variants**: offline banner, availability states, flag-on gating, loader altitudes.
- **cas-release-cicd**: terminal updater, payload/terminal version coherence, post-upgrade brownout E2E.
- **cas-testing-tdd**: failure-mode scenarios, engine-real tests, TestFX offline suite.
- **cas-javafx-ui-reports**: status strip, message standard, Jasper receipt printing.
- **cas-security-observability**: outbox encryption, sync-bug debugging, logs and metrics.
- **cas-industry-domains**: branch operations, continuity rules (1.10), retail capture points.

> Regulatory note: anything touching BIR documents is inside the accreditation perimeter and must be re-verified against current BIR guidance (5.1/5.15) at each spec revision. That includes numbering, receipt content and timing, and declared POS hardware. Carry such requirements as effective-dated, source-cited data rather than hard-coded assumptions.
