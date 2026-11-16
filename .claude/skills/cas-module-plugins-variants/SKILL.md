---
name: cas-module-plugins-variants
description: Governs how CAS project modules are delivered, extended, shared, plugged in and activated. Use when defining module DoD, plugging in a module, writing a plug manifest or entrypoint, building the module loader, feature-flag activation per branch, availability or self-checks, adding a submodule to a live module, building per-industry variants (purchasing-general, motorcycle, mobilephone, mcparts, appliance, commissary), variability matrix, extension hooks, cas-stamp, engine-purity gates, golden-case parity, promoting shared code to the core (rule of three), or deciding where a submodule claimed by several modules lives (claim register, placement ADR). Also use when reviewing code for variant names in engine code, self-registering modules, cross-module table reads, or half-enabled submodules in this Philippine multi-business accounting system.
---

# Module Plug-Ins, Families & Variants

This skill covers the CAS's modular delivery model: one industry module at a time, plugged in only when complete, switched on per branch by flag, loaded by one manifest-driven loader, grown through governed submodule additions, and extended per industry through one engine with typed variants. The stance: modularity is made mechanical. Every rule maps to something that runs and something that fails (a manifest, a stamp, a gate, a self-check, a computed matrix), so "is this module plugged in correctly?" and "is this still one system with N flavors?" are answered by data, not memory.

## Core rules

### Delivery and plug-in discipline
1. **A module plugs in only when complete.** DoD: every traced transaction supported end-to-end; tests + JaCoCo gate green; BIR-format outputs via the shared report engine; process owner UAT sign-off and external CPA sign-off on money rules; docs/runbooks updated; no open defects above the severity threshold. Why: protects trust in the live books, which a CAS cannot cheaply recover. (3.22 #1)
2. **Contract-first.** Modules touch the core and each other only through published service interfaces and DTOs; reaching into another module's tables makes a module unpluggable. (3.22 #2, 3.25 #4)
3. **The shared core stays frozen for strangers.** Plug-in or variant work never edits the posting engine, GL or masters to make room; needed core changes are separate reviewed core tickets before integration, and the core regression suite runs on every plug-in. (3.22 #3, 3.24 #3)
4. **Plugged is not live.** Modules compile in but are switched on per branch by a permission-controlled, audited feature flag; enabling/disabling is an operations decision, not a code change; backout is flag off. (3.22 #4, #6)
5. **Plug-in is a rehearsed mini-cutover.** Staging rehearsal (core regression, module suite, data-volume tests, owner walkthrough), users trained first, parallel run until totals reconcile and the old way is formally retired, and where it prints BIR documents the accreditation amendment is applied for before its invoices go live. One module (or submodule) in active integration at a time. (3.22 #5-#7, #9, 3.25 #8)
6. **Any module can be disabled without breaking the rest.** No hidden dependencies on other modules' data or plug-in order. (3.22 #8)

### Submodule evolution and shared code
7. **Submodule additions are governed.** Proposal with a named process owner before build; boundary re-check (it may really be a new family, e.g. service job-order spanning motorcycle/phone/appliance); additive-only schema on the live parent (new tables, never column surgery), reversible backfills; submodule-scale DoD; SemVer MINOR; BIR amendment before its first live document. (3.25)
8. **Rule of three for promotion.** Build locally first, watch on second use, promote on third (or two uses + a declared variant). Triage: same concept/same meaning -> promote; similar shape, different domain rule -> keep separate; copy-paste drift -> refactor now. The CPA decides "same rule?" for anything touching money. (3.26 #1, #2)
9. **Promotion is a core ticket, never a file move**, into a named layer (domain-shared services, cross-cutting libraries, shared UI components) with an owning team; "utils" is never the answer. Promotion is MINOR; later contract changes are MAJOR. (3.26 #4-#6)
10. **The core never depends on a module**, enforced by an ArchUnit/Checkstyle-style CI rule; duplicate-code detection (PMD/CPD-class) runs from the first module. (3.26 #3, #7)

### Multi-claimant submodules
11. **Identify claims with evidence.** Six detectors: glossary overlap, trace crossing, state-machine twin, change-history correlation, owner dispute, duplicate-family finding. One signal = watchlist; two independent signals from different artifact families = a claim in the claim register. (3.48 #1-#3, #7)
12. **Walk the placement menu at the second claim**: (a) keep in one parent, (b) promote to a shared-core submodule, (c) promote to its own module, (d) split per variant (family), (e) duplicate deliberately with drift risk accepted in writing. Record criteria verdicts (change reasons, volume, vocabulary, owner conflicts, coupling direction, sequencing) in a placement ADR with a re-examination date. A claim without a traced consumer is a wish. (3.47 #1-#3, #6)
13. **One owner, many consumers.** Ownership stays singular; other claimants form the change-review board and consume via contract only. (3.47 #4, #5)

### Families and variants
14. **One engine, many flavors; forking is forbidden.** Start from a variability matrix (shared vs differs per variant); variants are configuration and extensions of the engine. (3.24 #1, #2)
15. **Every difference lands in exactly one bucket**: (a) config value (document types, numbering, approval matrices, costing method FIFO vs weighted average, GL posting maps) -> rule-table rows; (b) typed child data (engine/chassis no., dual IMEI, bundle components) -> child tables keyed to the PO/receipt line, never nullable "misc" columns; (c) hook implementation for genuinely structural differences (e.g. LTO matriculation state); (d) not-a-difference -> delete the variant code. (3.24 #3-#5, 3.49 #2)
16. **The engine contains zero variant names.** A name gate (variant word list) and a package rule (engine may not depend on variant packages) fail CI. (3.49 #5, 3.50 #5)
17. **Hooks are typed, fail-closed extension points** declared by the engine; a variant activated without a required hook fails its self-check. Don't declare a hook until a second variant proves the difference is structural. (3.49 #3, ⚠️)
18. **Every variant is stamped, and the stamp fails by design.** `cas-stamp purchase --item-type <type>` generates layout, config-pack skeleton, empty versioned child-table Flyway set, hook stubs that throw, golden parameter file, contract delta, DoD checklist and variability-matrix row; the variant fails its startup self-check until it's real. (3.49 #1, 3.50 #2)
19. **Golden parity.** One scenario template (PO -> receipt -> 3-way match -> AP posting) with per-variant data files; every engine change re-runs every variant's goldens; a variant with no parameter file fails completeness. Expectations come from cited rules, never copied from output. (3.49 #7, 3.50 #6)
20. **Sequencing**: purchasing-general first (establishes engine and hooks), then variants by business value; each variant activates per branch/line by its own flag; the first full conformance run gates the second variant. (3.24 #8, 3.51 "What this means")

### Plug manifest, loader, availability
21. **The plug is one manifest of data**, generated from the module declaration (never hand-edited): module ID, version, owner, dependencies, config footprint, migration location, seed packs, screens, reports, contracts, audit-event types, permission seeds, flags, extension hooks, outbox event types. One SemVer version per module = the registry's version. (3.69 #1, #4, 3.70 #1)
22. **The loader is the only registration door.** Discovery from manifests (not classpath scanning); load order from the dependency DAG (cycle or missing dependency refuses the start); staged, fail-closed load: config -> migrations -> seeds -> DI bindings -> registrations -> post-load validation -> availability render; registration atomic per plug. Modules never self-register (`@Observes` handlers or menu constants in module code fail CI; a manifest row with no registration fails the load report). (3.69 #7, 3.71 #1-#5, 3.72 #2)
23. **Three runtime states**: excluded / loaded-disabled / loaded-enabled (per branch). A runtime call into a disabled plug's contract is refused with a named reason. Unplugged modules' data is never deleted. (3.69 #6, 3.71 #6, #9)
24. **Availability = installed + activated + configured + reachable**, per submodule per branch/terminal; anything less is unavailable with a named reason. Startup self-checks, dependency-closure refusal at flag-on, version coherence against the accredited configuration (mismatch blocks startup on that branch), and declared offline availability. The half-enabled state (posting without its control layer) must be structurally impossible. (3.46 #1-#5, #8)
25. **Activation is believed only after output.** After the flip, one real transaction runs through each newly activated submodule; the registry records "activated" after that sweep. (3.46 #7)
26. **Every startup produces an audited load report**, diffed against the previous startup; the profile-to-plug mapping (dev / prod / offline terminal) is a versioned table, never a second loading path. (3.71 #8, 3.72 #6)
27. **Verification is computed, verdicts are four-state**: conforms / conforms-with-registered-deviations / non-conforming (blocks flag-on) / planned (plug coverage) and conforms / with deviations / non-conforming / diverged (variant conformance). Universes derive from the registry; per-submodule verdicts are recorded, never defaulted. (3.51 #3, 3.73 #1-#4)

## How to apply

### Plugging in a module (checklist)
1. Module DoD ticked (rule 1) plus the machine-verified lines: plug line (manifest generated from declaration, all surfaces registered via entrypoint, golden load green, version coherent), EATM line, IAM line.
2. Manifest schema-valid, every citation resolvable; CI pack assembly green (screens linted, reports compile, migrations pass dual-engine parity, seeds validate, contracts pinned).
3. Staging rehearsal green; owners notified; users trained; backout = flag off; BIR amendment filed if it prints BIR documents.
4. Flag-on per branch: dependency closure satisfied, self-check green, availability/EATM/IAM/connection/plug-coverage matrices green from one CI run.
5. Run the availability sweep (one real transaction per submodule), then record activation.
6. Parallel run until totals reconcile; formally retire the old process.

### Writing the entrypoint and manifest
- Keep all registration in one entrypoint class implementing the plug contract; it reads the manifest and calls typed, fail-closed builders. Sketch (names illustrative, under `com.cas`):
  ```java
  public final class JournalPlug implements ModulePlug {
      @Override public void register(PlugRegistrar r, PlugManifest m) {
          r.screens(m.screens());        // from manifest rows only
          r.reports(m.reports());
          r.auditEventTypes(m.auditEventTypes());
          r.permissionSeeds(m.permissionSeeds());
          r.flags(m.flags());
      }
  }
  ```
- Never add a menu item, bean or event type from module code outside this path.
- Manifest changes are audited events; bump the version per SemVer (new plug = MINOR, breaking plug change = MAJOR).
- Prove the loader with the scaffold-stamped test plug before the first real module; the journal module's pack becomes the exemplar.

### Loader tests (3.72 #5)
Golden load: the test plug loads with every registration asserted in order (the load report is the golden output). Negative set, each refused with a named reason: missing migration, broken manifest schema, dependency cycle, unknown engine, flag row without permission seed.

### Adding a variant (3.49 #8)
Trace the variant's transactions -> add the variability-matrix row -> run the four-bucket classifier -> `cas-stamp` -> author config rows -> migrate child tables -> implement hooks (contract-test kit inherited) -> add `goldens/<item-type>.csv` -> register the contract delta (only the delta) -> pass family regression -> activate under the plug-in and availability gates. If any step requires designing something inside the engine, stop: log an extension-point gap as a core ticket.

Variant PR template includes the bucket table:

| Change | Bucket | Evidence |
|---|---|---|
| IMEI pair at receipt | typed child data | `V…__receipt_line_imei.sql` |
| Approval limit | config value | rule-table row id |
| LTO matriculation state | hook | `LifecycleHook` impl |

A change with no bucket blocks review.

### Variant DDL pattern
Core tables carry what every variant needs; each variant owns child tables via its own Flyway set:
```sql
CREATE TABLE purchase_receipt_line_motorcycle (
  receipt_line_id BIGINT PRIMARY KEY REFERENCES purchase_receipt_line(id),
  engine_no  VARCHAR(40) NOT NULL UNIQUE,
  chassis_no VARCHAR(40) NOT NULL UNIQUE
);
```
No nullable "misc"/"notes" columns on core tables doubling as variant fields. For the live parent, migrations are additive only.

### Adding a submodule to a live module
Proposal (value case, owner, boundary statement) -> boundary re-check (is it a family?) -> impact analysis with parent regression green before and after -> additive migrations -> submodule DoD -> MINOR release -> BIR amendment if it prints BIR documents -> per-branch flag -> update module map, submodule inventory and integration calendar.

### Promoting shared code
Confirm rule of three and same-concept triage (CPA for money rules) -> open a core ticket -> land in a named layer with an owner and contract (Javadoc, typed API, golden tests) -> re-run both the origin and new consumer green -> add to the shared-core inventory. Client-side JavaFX pieces (`<fx:include>` components, the peso `moneyCell`) follow the same path into the shared client library.

### Code review checklist
- Variant names or variant imports in engine packages? `if (itemType == MOTORCYCLE)` in shared code?
- Module code self-registering surfaces, or a second loader config per profile?
- Cross-module table reads or internal reaches past a contract?
- Core edits inside a module's feature PR ("while I'm in here")?
- Column surgery on a live module's tables?
- A shared class importing module types?
- A disabled module's menu still reachable (zombie surface)?

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 2–3 (inherits from the module).
- **Baseline rules that bite hardest here:** §7, §23 (DoD), §9 (contracts), §32.2 (status transitions), AI-CODE-004.
- **Note:** Plug states are runtime configuration, not work status (profile §9); flag-on needs gate PASS, not just a DONE label.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.22-incremental-module-delivery-and-plug-in-integration-skills.md` | Module DoD, contract-first, frozen core, flag activation, rehearsal, mini-cutover, parallel run, independence, sequencing | Planning or executing a module plug-in |
| `references/3.24-module-families-and-per-industry-variant-development-skills.md` | Variability matrix, no forks, extension points, generic core + typed children, config as data, family regression, per-variant dossiers | Designing a module family or its schema strategy |
| `references/3.25-submodule-addition-and-module-evolution-skills.md` | Proposal gate, boundary re-check, additive-only changes, submodule DoD, versioning and BIR amendment | Adding a submodule to a live module |
| `references/3.26-shared-code-identification-and-promotion-skills.md` | Rule of three, similarity triage, detection, promotion as core ticket, named layers, dependency rule | Deciding whether and how to promote shared code |
| `references/3.46-submodule-availability-and-activation-verification-skills.md` | Four-state availability, startup self-check, dependency closure, version coherence, offline availability, matrix, activation sweep, half-enabled prevention | Building self-checks, flag-on gates, the health screen |
| `references/3.47-multi-claimant-submodule-placement-skills.md` | Claimant analysis, five-option placement menu, criteria, ownership, consumption contract, placement ADR, drift watch | Deciding where a shared submodule lives |
| `references/3.48-multi-claimant-submodule-identification-skills.md` | Six detectors, evidence standard, corroboration rule, claim register, detection loop, triage outcomes | Detecting that a submodule is claimed by several modules |
| `references/3.49-family-variant-implementation-skills.md` | Family template, four-bucket classifier, hook contract, per-item-type validation packs, purity checks, contract deltas, golden parity | Writing variant code or reviewing a variant |
| `references/3.50-family-variant-implementation-mechanics-skills.md` | Enforcement map, `cas-stamp`, hook framework + contract-test kit, PR bucket table, purity/completeness gates, golden generator, metrics, DoD wiring | Building the family machinery (stamp, gates, matrix job) |
| `references/3.51-family-variant-conformance-verification-skills.md` | Five check classes, data pack, verdict model, family-level verdict, evidence pack, sampling, triggers, routing, trend register | Running or designing variant conformance verification |
| `references/3.69-module-plug-in-specification-and-design-skills.md` | Plug manifest fields, artifact standard, DAG, version contract, flags, three-state model, entrypoint, schema | Designing or editing the manifest schema or entrypoint |
| `references/3.70-module-plug-in-creation-skills.md` | Manifest generated from declaration, scaffold stamp, derivation checks, CI pack assembly, test plug, registry birth, legacy surfaces | Creating a new pluggable module or the loader's test plug |
| `references/3.71-module-plug-in-loading-and-usage-skills.md` | Discovery, load order, staged fail-closed load, registration, degradation, disabled-plug rule, load report, unplug/retire | Implementing or debugging startup and runtime plug behavior |
| `references/3.72-module-plug-in-implementation-mechanics.md` | Loader as only door, schema validator, typed builders, golden/negative pack, profile-to-plug table, version coherence, DoD line | Writing loader code, its tests, or CI checks |
| `references/3.73-module-plug-in-coverage-verification-skills.md` | Registry universe, five plug checks, verdicts, plug matrix beside other lenses, sweep, seam calls, evidence pack | Verifying every module is plugged as specified |

## Related skills

- **cas-backend-architecture**: module contracts, declarations, config-driven design, repo structure, ADRs, module cohesion.
- **cas-audit-trail-iam**: EATM and IAM DoD lines, audited flags and manifest changes, permission seeds, coverage matrices beside the plug matrix.
- **cas-database-data**: Flyway assembly, `db/migration/core/`, dual-engine parity, seed packs, engine selection.
- **cas-business-analysis**: traces, workflow/state machines, CRUDE, module/submodule sets, registry, relationship maps feeding claims and dependency closure.
- **cas-industry-domains**: motorcycle, phone, appliance, commissary specifics behind each variant's validation pack.
- **cas-testing-tdd**: golden and negative test craft, family regression.
- **cas-offline-sync-pos**: terminal subset loading and offline availability.
- **cas-release-cicd**: SemVer, CI gates, staging rehearsal, release tags.
- **cas-ph-tax-bir-compliance**: accreditation amendments per version, accredited configuration.
- **cas-project-governance**: sequencing, owners, integration calendar, standards register, router to other skills.

## Regulatory note

BIR accreditation per-version rules (5.1/5.15), manifest field semantics touching accreditation, and variant-specific compliance details (LTO matriculation timing, principal consignment terms, FDA raw-material receiving rules) change over time. Verify them against current BIR/agency publications at plug-in and at each manifest schema change, and keep them as effective-dated, source-cited data in each variant's dossier rather than hard-coded logic.
