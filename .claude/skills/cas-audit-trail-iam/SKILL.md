---
name: cas-audit-trail-iam
description: Designs, builds, enforces and verifies the CAS project's Enterprise Audit Trail (EATM) and Identity & Access Management (IAM). Use whenever work touches audit logging, the audit_log table, AuditEventWriter, audit-event register, correlation IDs, append-only grants, integrity probes, retention/archival of the trail, the audit workspace screens, or users, roles, permissions, the permission engine, segregation-of-duties (SoD) conflict matrix, JWT/OIDC sessions, terminal binding, offline identity, break-glass, joiner/mover/leaver flows, access recertification, the admin console, or EATM/IAM coverage matrices per module and submodule. Also use when reviewing code for inline role checks, raw audit inserts, or UI-only guards, or when adding a module/submodule that must log and gate its actions in this Philippine computerized accounting system.
---

# Enterprise Audit Trail & Identity/Access (EATM + IAM)

This skill covers the two subsystems that make the CAS provable: the **audit trail** (who did what, when, and from where) and the **permission model** (who may do it at all). The stance from the references: both are core components built before the first business module, each with one standard, one door in code, one register as data, a negative/golden test pack on the real engines, and a computed per-module/per-submodule coverage matrix. In a CAS the permission model *is* the internal control system made executable, and the trail is its evidence; neither is a feature to bolt on later.

## Core rules

### Audit trail (EATM)

1. **One audit-event standard for every module.** Every event carries: event ID, actor (the user table's key, never a free-text name), actor role at time of action, timestamp (UTC stored, branch-local rendered), module, entity + entity key, action verb from a closed vocabulary (`create`, `update`, `post`, `void`, `approve`, `activate`, `print`), before/after JSON snapshot, correlation ID, source (screen/API/nightly job), and result (success/failure with reason). Module-specific fields go in typed extension tables, never a deviant core schema. Why: a trail in five formats cannot answer "who changed the withholding table, and when?" in one query. (3.55 #1)
2. **Every event is a row in the audit-event register** (name, emitting module, trigger, evidenced control/permission, retention class, dictionary backing), CI-validated in both directions: every emitted event registered, every registered event actually emitted. (3.55 #2, 3.56 #6)
3. **Coverage is computed, not claimed.** Every control-register row, permission-gated action, money-rule change and flag/config change maps to at least one registered event; the coverage matrix is a register join rendered in CI and fails on uncovered controls. Why: a control without an event is enforced invisibly and can't prove it enforced anything. (3.55 #3, 3.56 #6)
4. **`AuditEventWriter` is the only door to the trail.** Typed builder, verb as an enum (new verb = vocabulary PR), entity names validated against the word register, before/after captured by the writer, module set from configuration. No raw SQL, no JPA entity mapped to `audit_log`, no second writer class; a bypass grep fails the build naming the file. (3.56 #2)
5. **The event shares the business transaction.** Write it inside the posting transaction so it commits or rolls back with what it evidences. Money-path events are fail-closed (cannot record the event, the posting refuses); low-stakes events degrade with an alarm. Why: a separate-transaction event testifies to postings that never happened. (3.56 #3)
6. **Append-only, proven.** INSERT-only grants on audit tables, DB-level rejection of UPDATE/DELETE, no hard deletes anywhere, plus a daily integrity probe (gap-free event IDs; hash-chain/checksum where the threat model requires) whose own runs are registered audit events. Proven by negative tests on PostgreSQL and MySQL Testcontainers only, because H2's grant model proves nothing here. (3.55 #5, 3.56 #5, #7)
7. **Correlation ID mints once and travels implicitly.** A request filter or job-start hook puts it in request-scoped context; service, repository and writer read it without hand-passing; the FXML client sends its request ID; async continuations propagate it explicitly. Why: "trace this entry to its source document" must be one query. (3.55 #6, 3.56 #4)
8. **Retention by class; archival moves, never deletes.** Retention classes come from the register; archives are human-readable (CSV/PDF per class); archive/export actions are themselves events; accreditation and external-audit exports assemble from the standard schema per SemVer tag. (3.55 #7, 3.56 #9)
9. **Bootstrap before the first business module.** `audit_log` + typed extensions + grant migrations in `db/migration/core/`, the writer, the register with the journal module's first events, the negative suite and the probe ship with the skeleton. Why: every transaction posted before the trail existed has a history that starts mid-story, permanently. (3.57 #6, 3.56 "What this means")
10. **Derive what to audit from the work, and write the audit questions first.** Candidates come from guard crossings on money/custody, permission-gated actions, control-register rows, money-rule changes, document lifecycle events (issue, void, cancel, reprint) and flag/config changes, each admitted by "what audit question does this answer?". Consumer questions (BIR examiner, external auditor, CPA, management, data-privacy officer) are register rows with answer paths. (3.57 #2, #3)
11. **Legacy logs are decided explicitly**: imported as read-only archived events in their own namespace flagged `imported`, or excluded by ADR; never partially and silently. (3.57 #8)

### Identity & access (IAM)

12. **One identity space.** The employee master is the identity source; one person, one identity; multiple roles across businesses are role assignments, never second accounts; system actors (nightly jobs, sync agents, POS terminal) are declared least-privilege service identities; shared accounts are prohibited because they make the trail unattributable. (3.59 #1)
13. **Roles and permissions are data.** Permission names from the word register with module scoping (`mcparts.purchase.approve`); branch is a first-class permission dimension; coarse roles composed from fine permissions so a new business line configures rather than forks. (3.59 #2)
14. **The SoD conflict matrix is data, enforced at assignment.** Each 1.14 conflict (receive goods / record receipt / approve payment; give / approve discount; handle / post cash) is a row; the engine refuses a conflicting assignment, checked across a person's combined assignments in all businesses; the matrix is reviewed with the external CPA like a money rule. (3.59 #3)
15. **Field visibility is adopted, not re-derived.** Role x state x field (visible/editable/required) comes from the workflow artifacts and CRUDE matrices (2.7 #5, 2.8) and is delivered as data to screens and APIs. (3.59 #4)
16. **The permission engine is the only authorization door.** Modules ask the engine; inline role strings (`if (user.role.equals("admin"))`), UI-only guards on money paths, or a second authorization class fail the bypass-grep CI gate. (3.61 #2)
17. **One decision, rendered at every layer.** API (`@RolesAllowed`/JWT roles), service-layer engine checks, UI (menus/fields/buttons enabled from permission data) and DB grants (separate app/reporting/migration users) all render the same decision; layers never re-decide. (3.61 #3)
18. **Fail-closed, default-deny.** Unknown permission, missing config or unresolvable role means deny; no permission exists without a documented need citation; assignments are recertified quarterly as recorded decisions. (3.59 #8, 3.61 #4)
19. **Sessions, tokens and offline identity are declared policy.** OIDC/JWT with role claims generated from the permission tables, timeout/auto-logout, terminal binding, revocation propagation (a disabled user's token dies at the next validation; the offline cache expires within the spec's window), and a designed offline envelope with graceful, named denial UX. (3.59 #5, 3.61 #5, #6)
20. **Privileged access is specified too.** Admin powers are permission-gated with the strictest conflicts; break-glass is designed, audited and time-boxed; critical permissions (posting-engine config, user administration) need dual approval; the CPA gets a read-only audit role. (3.59 #6)
21. **Joiners, movers, leavers tie to HR status.** Movers re-run the conflict check across combined assignments; leavers lose access the day HR records it. Every grant/revocation is an audited event. (3.59 #7, 3.61 #9)
22. **The first login is a named person with least-privilege roles, not "admin".** IAM tables, engine stub and seed roles (admin, cashier, approver, auditor, CPA-read-only) ship with the skeleton; god-accounts never migrate from legacy systems. (3.59, 3.60 #6, #8)

### Shared verification rules

23. **Coverage universe comes from the registries.** Every module and submodule row in the module registry gets an EATM row and an IAM row born in `planned` state in the same PR. (3.58 #1, 3.62 #1)
24. **Five computed checks per module and per submodule.** EATM: event presence, writer purity, coverage green, conformance, correlation proven. IAM: enforcement presence, engine purity, access-matrix green (allow and deny), SoD integrity, field fidelity. A submodule with zero events or zero gated actions needs a recorded "nothing to audit / nothing to gate" verdict; silence is a finding. (3.58 #2-#3, 3.62 #2-#3)
25. **Four-state verdicts**: conforms / conforms-with-registered-deviations / non-conforming (blocks flag-on) / planned. "Assumed-conforming" is not a state; registry lifecycle vs EATM/IAM state drift is a finding. (3.58 #4, 3.62 #4)
26. **Standing sweep**: per plug-in (gates flag-on), quarterly (audit season), at evolution triggers; the revocation-propagation probe runs daily. The checker is checked: stale registries fail loud, matrices are diffed cycle-over-cycle. (3.58 #6, #9, 3.62 #6, #9)

## How to apply

### Adding an auditable action to a module (the registration flow, 3.56 #8)
1. Add the register row first: name, trigger, evidenced control row, retention class.
2. Pick the verb from the closed enum; if none fits, open a separate vocabulary PR.
3. Put module-specific fields in a typed extension table (Flyway migration, commented columns).
4. Emit through the writer inside the business transaction:
   ```java
   // inside the same @Transactional method that posts the entry
   auditWriter.record(AuditEvent.builder()
       .actor(currentUser)                 // user-table key, never a display name
       .verb(Verb.POST)                    // closed enum
       .entity("journal_entry", entry.getId())
       .build());                          // writer captures before/after; module from config;
                                           // correlation ID from request-scoped context
   ```
5. Add the seed-pack sample event, a conformance test, and dictionary rows.
6. Confirm the coverage-matrix row for the control turns green; the module DoD's EATM line reads it from CI, not from the author.

### Writing audit DDL
- `audit_log` base + typed extension tables live in `db/migration/core/`; modules consume by reference, never redefine.
- Columns carry COMMENTs so the data dictionary describes the trail.
- Index for the named queries: trace-back (by correlation ID / entity key) and user-day (actor + timestamp range).
- Estimate volume (events/day x retention years) and decide partitioning at creation.
- Grant SQL is engine-isolated: PostgreSQL role REVOKEs and MySQL privilege rows live in the difference map; e.g. revoke UPDATE/DELETE on audit tables from the app role on each engine, and prove it with that engine's negative test.

### Tests to write (3.56 #5, 3.61 #7)
- Per DB role: UPDATE and DELETE on audit tables rejected (PostgreSQL and MySQL Testcontainers).
- ORM-cascade probe: a JPA entity mapped to the audit table fails to persist.
- Golden rollback: poison a posting, assert zero events written.
- Golden correlation: one API call -> one posting -> N events, all with the minted ID, asserted field-by-field.
- IAM: per SoD conflict, attempt the assignment and expect refusal; per role, the forbidden action denied; leaver denied mid-session; the golden access matrix (every role x gated action, allow and deny) generated from the specification so spec and test change in the same PR.

### Gating an action (IAM provisioning flow, 3.61 #8)
1. Register the permission row with its need citation from the specification; scope it by module (and branch where applicable).
2. Run the conflict-matrix check; add a conflict row if the new permission creates an SoD pair.
3. Add seed-pack rows, the negative test, and dictionary rows.
4. Check through the engine at the service layer and render the UI from the same decision:
   ```java
   permissionEngine.require(currentUser, "journal.entry.post", branchId); // denies by default
   postButton.setDisable(!permissionEngine.allows(currentUser, "journal.entry.post", branchId));
   ```
   Never compare role strings in controllers or services, and never rely on a disabled button for a money path.
5. The grant itself becomes an audited event.

### Screens (FXML-first, thin controllers, TestFX smoke)
- Audit workspace (3.57 #5): event browser (filter by actor/verb/entity/date/correlation ID), trace-back view (entry -> lines -> source document), user-day timeline, coverage-matrix view, integrity status page. These are journal-era screens, not "phase two".
- Admin console (3.60 #5): user administration, role assignment with live conflict checking, recertification view, session/terminal management, break-glass invocation.
- Render the EATM and IAM matrices side by side: EATM green + IAM red means a control is auditing an action it doesn't guard (3.62 #5).

### Reviewing code (checklist)
- Any insert into audit tables outside `AuditEventWriter`? Any writer call in its own transaction (e.g. `REQUIRES_NEW`) on a money path?
- Any free-text verb, actor name instead of user key, or local-time timestamp stored?
- Correlation ID passed by hand or minted mid-flow at a module seam?
- Inline role strings, a second auth class, UI-only guards, role logic duplicated into the token?
- Shared or service accounts borrowed by humans; permissions granted without a register row?
- New gated action or control without its event row, matrix test, and coverage row?

### Creation and acceptance (3.57 #7, 3.60 #7)
EATM is done when: coverage matrix green on the seed control set, integrity probe passing with its runs registered, conformance scanner green, correlation golden passing, retention job dry-run done, exports rendering, workspace smoke tests passing, and the CPA walks one real query ("show me who changed the VAT rate") answered in one query. IAM is done when: seed roles match specification rows, conflicting assignments are refused, the leaver flow disables access, every access question has an answer path, and the owner + CPA walk one real provisioning.

### Build order
Specify (3.59) -> create (3.60) -> implement (3.61) -> verify (3.62) for IAM; skeleton -> EATM bootstrap -> journal module as first trail consumer for EATM. Both ship in the skeleton's starter pack beside the transaction template and the plug-in loader.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 4 for the permission model and SoD matrix; Tier 3 otherwise.
- **Baseline rules that bite hardest here:** §12, §29 (separation of duties), §34.2 (privacy of audit records), AI-CODE-011.
- **Note:** The four-state verdicts map to gate results per docs/project-profile.md §9.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.55-enterprise-audit-trail-management-consistency-skills.md` | The audit-event standard, event register, computed coverage, vocabulary lint, append-only integrity, correlation, retention, quarterly audit of the trail | Designing event shapes, the register, or the coverage/integrity rules |
| `references/3.56-eatm-consistency-implementation-mechanics.md` | Enforcement map, `AuditEventWriter`, transaction-boundary rule, correlation plumbing, negative/golden suite, CI gates, daily probe, registration flow, retention job | Writing the writer, migrations, grants, tests, CI gates, or adding an event |
| `references/3.57-eatm-creation-skills.md` | Building the trail as a core component: event-universe derivation, audit questions, data architecture/volume, audit workspace screens, bootstrap, acceptance, legacy logs | Bootstrapping the trail, sizing tables, building workspace screens, importing legacy logs |
| `references/3.58-eatm-module-and-submodule-coverage-verification-skills.md` | Registry-derived universe, five checks per module/submodule, verdicts, generated matrix, sweeps, seam correlation | Verifying "is EATM in every module/submodule?" or gating a flag-on |
| `references/3.59-iam-specification-and-design-skills.md` | Identity model, role/permission data, SoD matrix, field visibility, session/offline policy, privileged access, lifecycle, least privilege, the spec artifact | Designing roles, permissions, SoD rows, session or offline policy |
| `references/3.60-iam-creation-skills.md` | Access-universe derivation, access questions, IAM tables, admin console, bootstrap, acceptance, legacy accounts | Creating IAM tables/screens, seeding roles, migrating legacy users |
| `references/3.61-iam-implementation-mechanics.md` | Permission engine, layered enforcement, fail-closed, offline envelope, token mechanics, IAM test pack, provisioning flow, recertification job | Writing authorization code, JWT handling, IAM tests, or adding a permission |
| `references/3.62-iam-module-and-submodule-coverage-verification-skills.md` | IAM coverage universe, five checks, verdicts, matrix beside EATM's, daily revocation probe, seam identity, recertification pack | Verifying "is IAM enforced everywhere?" or preparing access-review evidence |

## Related skills

- **cas-posting-engine-accounting**: the posting transactions the trail must share, money-rule tables whose changes must be audited.
- **cas-ph-tax-bir-compliance**: BIR CAS accreditation, POS tamper evidence (5.15), retention periods (5.7), data privacy (5.6), control register (5.14).
- **cas-database-data**: DDL authoring, `db/migration/core/` placement, dual-engine difference map, Testcontainers, data dictionary.
- **cas-backend-architecture**: Quarkus request filters, REST/OpenAPI contracts, module contracts and declarations.
- **cas-javafx-ui-reports**: FXML screen standard and TestFX for the audit workspace and admin console.
- **cas-testing-tdd**: negative/golden test craft and scenario inventory.
- **cas-module-plugins-variants**: plug-in DoD lines, flag-on gate, availability matrix, manifest-seeded permissions and event types.
- **cas-offline-sync-pos**: offline identity envelope, terminal binding, revocation on sync.
- **cas-security-observability**: security testing (IDOR, role escalation), logging vs audit trail, ops alerting.
- **cas-project-governance**: audit season cadence, standards register, findings routing, router to other skills.

## Regulatory note

BIR audit-trail evidence expectations and POS tamper-evidence rules (5.15 #3), retention periods (5.7), password and session norms, data-privacy (5.6) and ISO 27001 (5.9) access-control requirements must be verified against the current BIR/agency publications at build time. Carry them as effective-dated, source-cited data (e.g. the register's retention-class column holds its verification date) rather than hard-coded constants.
