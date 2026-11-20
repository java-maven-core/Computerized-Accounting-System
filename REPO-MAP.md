# CAS Repository Map

| Field | Value |
|---|---|
| Status | **ACCEPTED** (APR-0006, owner, 2026-11-20): this is the target structure. Nothing has moved yet; migrating `cas-desktop/` is a separate, planned change (ISS-012) |
| Approved shape | Owner, Marlon Sayson, 2026-11-16: modules are developed one by one and **plugged in after development**; each module folder is split into **`<module>-contract` / `<module>-server` / `<module>-client`** |
| Architecture | **Resolved:** G1 = option A, desktop clients + central Quarkus server (**ADR-0002**, accepted 2026-11-20). The `-server` parts and `apps/cas-server-app` stand as mapped. Option C (per-branch database) is documented as a non-adopted alternative in **ADR-0003** |
| Sources | Framework v2.93: 3.22, 3.26 #7, 3.28, 3.39 #4, 3.49, 3.53, 3.68, 3.69–3.72; ADR-0001 |

This file answers "where does X go?" (3.28 #1).
- **Changing the structure** is a deliberate PR that updates this map in the same change, plus an ADR when the change is architectural (3.28 #5).
- **Moving today's `cas-desktop/`** into this layout is a separate, mapped migration (see the end of this file).

---

## 1. Repository layout
```
cas/                                   repo root: aggregator pom (versions, BOM, build order)
├─ REPO-MAP.md                         this file
├─ platform/                           THE SHARED CORE: "frozen for strangers" (3.22 #3)
│  ├─ cas-core-contract/               what modules are allowed to see
│  ├─ cas-core-server/                 Quarkus implementations of the core
│  └─ cas-core-client/                 JavaFX shell, design system, offline store, client loader
├─ modules/                            ONE FOLDER PER MODULE: developed alone, plugged in when done
│  ├─ purchasing/
│  ├─ sales/
│  └─ …
├─ apps/                               WHERE PLUGGING HAPPENS
│  ├─ cas-server-app/                  Quarkus app = core-server + plugged modules' -server packs
│  └─ cas-client-app/                  JavaFX app  = core-client + plugged modules' -client packs (jpackage)
├─ tools/scaffold/module-template/     stamps a new module "born pluggable" (3.70 #2, 6.8)
└─ docs/
   ├─ adr/  schema/  dictionary/       (3.14, 3.53, 4.4)
   ├─ modules/<module>/                declaration, contract, responsibility, dossier, glossary
   │                                   (3.39, 3.32, 3.31, 2.2, 2.6). The manifest is generated from these
   ├─ continuity/  proposals/  registers/  evidence/
   └─ project-profile.md
```

**Words used in this map:**
- **Core** means only the shared platform under `platform/`.
- A **module** is a business capability developed as a unit under `modules/`.
- A **plug pack** is what a module ships so the core can load it.

---

## 2. The shared core: `platform/`

| Artifact | Contents |
|---|---|
| `cas-core-contract` | The **plug contract** (`ModulePlug`, manifest schema, registrar builders); core service interfaces (posting, audit, permissions, numbering, rule tables, masters); base DTOs |
| `cas-core-server` | `com.cas.core.*` (table below) and `db/migration/core/` |
| `cas-core-client` | Shell and navigation renderer (3.75), design-system components (3.29), offline store and sync agent (3.80), client loader (3.76) |

Packages in `cas-core-server`, built in **ADR-0001 order** (phase 1 has no business modules, per PROP-0001 P3):

| Package | Holds | Source |
|---|---|---|
| `com.cas.core.audit` | `AuditEventWriter`, the only way to write audit events | 3.56; step 2 |
| `com.cas.core.iam` | the permission engine, the only authorization check | 3.61; step 3 |
| `com.cas.core.gl` | posting engine, journal, chart of accounts, periods, trial balance | 3.22 #3, 3.53; step 4 |
| `com.cas.core.config` | effective-dated rule tables | 3.23, 5.12 |
| `com.cas.core.numbering` | gap-free document numbering | 3.63 |
| `com.cas.core.masters` | customers, suppliers, items | 4.2 |
| `com.cas.core.dbengine` | `EngineAdapter` + one class per engine; the only place engine-specific code may live | 3.68 #2 |
| `com.cas.core.sync` | outbox, sync ingest | 3.79–3.82 |
| `com.cas.core.plugin` | manifest loader, load report, plug-set table | 3.71; step 5 |

---

## 3. A module: the three-part plug pack
Every module has the same shape, stamped by the scaffold. Example: `modules/purchasing/`.

```
purchasing/
├─ pom.xml                              builds the three parts together
├─ purchasing-contract/                 PUBLIC FACE: the only part other modules may use (3.22 #2)
│  ├─ src/main/java/com/cas/purchasing/contract/
│  │     DTOs, service interfaces, events, error codes (3.32)
│  └─ src/main/resources/cas-plugins/purchasing/plug-manifest.yaml
│                                       THE MANIFEST: in the contract jar, so server and client
│                                       both plug in from one declaration
├─ purchasing-server/
│  ├─ src/main/java/com/cas/purchasing/
│  │     api/             REST resources, thin (3.10)
│  │     application/     use cases; posting goes through cas-core-contract
│  │     domain/          aggregates, state machines, rules: pure Java, no framework (3.39 #4)
│  │     infrastructure/  repositories, adapters, outbox publishers
│  │     hook/            extension points the module's engine declares (3.49 #3)
│  │     variant/<line>/  general | motorcycle | mobilephone | mcparts | appliance | commissary:
│  │                      hook implementations, child-table mappers, validation pack (3.49 #1, #4)
│  │     plug/PurchasingServerPlug.java   SERVER ENTRYPOINT
│  ├─ src/main/resources/
│  │     db/migration/purchasing/   its own Flyway set, portable DDL (3.53, 3.54)
│  │     seeds/purchasing/          rule-table seed CSVs (3.8 #10)
│  │     reports/purchasing/        JRXML templates (3.30)
│  └─ src/test/java/com/cas/purchasing/   mirrors main; includes the golden plug-load test (3.72 #5)
└─ purchasing-client/
   ├─ src/main/java/com/cas/purchasing/client/
   │     <screen>/   controller + ViewModel
   │     plug/PurchasingClientPlug.java   CLIENT ENTRYPOINT
   ├─ src/main/resources/com/cas/purchasing/client/
   │     <screen>/<Screen>View.fxml   beside its controller (3.28)
   │     messages.properties          the module's own text (3.29)
   │     help/                        help topics, F1 anchors (6.9)
   └─ src/test/…                      ViewModel tests + TestFX smoke per screen (3.35)
```

### 3.1 The manifest: the module declared as data (3.69 #1)
Every field **cites** something another section owns; nothing is copied (2.10 #6).

The sketch below is **illustrative**. The real schema is a versioned, CI-validated artifact, and its first version needs an ADR (3.69 #9).
```yaml
schemaVersion: 1
module: { id: purchasing, version: 1.0.0, owner: <process owner> }   # SemVer, one version (3.69 #4)
dependsOn: [ { core: ">=1.0" }, { inventory: ">=1.0" } ]           # load order from these edges (3.69 #3)
config: [PURCH_APPROVAL_MATRIX, PURCH_COSTING_METHOD]               # rule-table rows read (3.23)
migrations: db/migration/purchasing                                 # 3.53
seeds: [seeds/purchasing/approval-matrix.csv]                       # 3.8
screens:  [ { id: purchasing.po.entry, fxml: po/PurchaseOrderView.fxml, menu: "Purchasing > Purchase Orders" } ]
reports:  [ { id: purchasing.po.print, template: reports/purchasing/po.jrxml, birFormat: false } ]
contracts: [PurchasingService@1]                                    # pinned (3.32)
auditEvents: [PO_CREATED, PO_APPROVED, PO_CANCELLED]                # EATM register (3.55)
permissions: [PURCH_PO_CREATE, PURCH_PO_APPROVE]                    # the only way it gets access (3.69 #8)
flags: { module: purchasing.enabled,
         submodules: [purchasing.variant.motorcycle.enabled, purchasing.variant.mobilephone.enabled] }  # 3.69 #5
hooks: [ { SerialCaptureHook: [motorcycle, mobilephone] } ]         # 3.49 #3
outboxEvents: [PurchaseOrderApproved]                               # 3.10
```

### 3.2 The entrypoint: the only door into the loader (3.69 #7)
- There is one entrypoint per half: `PurchasingServerPlug` and `PurchasingClientPlug`.
- Each implements the plug contract from `cas-core-contract`.
- It registers **everything from the manifest** through typed, fail-closed builders (3.72 #4).
- It holds no business logic, menus or constants.
- Anything that registers itself outside the entrypoint fails the CI structure check (3.72 #2).

Illustrative only; the names are fixed by the plug-contract ADR:
```java
public final class PurchasingServerPlug implements ModulePlug {
  @Override public void register(PlugRegistrar r, PlugManifest m) {
    r.migrations(m).seeds(m).bindings(m).auditEvents(m).permissions(m).flags(m);
  }
  @Override public SelfCheck selfCheck(PlugContext ctx) { /* config rows present, migrations applied (3.46 #2) */ }
}
```

### 3.3 What each pack artifact must pass (3.69 #2, 3.70 #4)
| Artifact | Must pass |
|---|---|
| Manifest | schema-valid; every citation resolves (3.72 #3); every row traces to the declaration (3.70 #3) |
| Migrations | portable DDL with MySQL/PostgreSQL/H2 parity; only in the module's own folder (3.53, 3.54) |
| Seeds | valid against the rule-table schema (3.8) |
| Screens | FXML lint, bundle keys present, TestFX smoke (3.29, 3.35) |
| Reports | JRXML compiles; catalogue row exists (3.30) |
| Contracts | pinned version; generated spec matches (3.32) |
| Permissions / audit events | match the IAM and EATM registers (3.59, 3.55) |

---

## 4. Dependency rules
| From | May depend on | Never on |
|---|---|---|
| `platform/*` | other core artifacts | any module (3.26 #7) |
| `<module>-contract` | `cas-core-contract` | anything else |
| `<module>-server` | `cas-core-contract`, its own and other modules' `-contract` | `cas-core-server` internals, other modules' `-server` / `-client` (3.22 #2) |
| `<module>-client` | `cas-core-client`, its own and other modules' `-contract` | any `-server` |
| `apps/*` | everything that is plugged | — |

Maven turns most of these into **compile errors**.

ArchUnit-style CI rules (3.28 #3) will cover the rest. They need their own dependency decision (AI-CODE-017).
- `domain` is framework-free.
- `api` → `application` → `domain`.
- Controllers never import repositories.
- No variant names in engine code (3.49 #5).
- Engine literals appear only in `core.dbengine` (3.68).
- No `util`/`misc` packages (3.28 #2).

---

## 5. A module's life: develop, then plug in
1. **Scaffold.** The scaffold stamps `modules/<m>/` with its manifest, entrypoint and empty layers, so the module is born pluggable (3.70 #2).
2. **Develop alone.** The module builds and tests only against `cas-core-contract`. CI assembles and verifies the pack, and loads it as a **test plug**:
   - the **golden load** must succeed;
   - every case in the **negative set** must be refused with a named reason (3.70 #4, #5; 3.72 #5).

   **The apps don't include the module yet.**
3. **Module DoD.** Before plugging in, all of these must hold:
   - traces supported;
   - tests and JaCoCo green;
   - UAT sign-off;
   - CPA sign-off on money rules;
   - docs complete;
   - the plug line: manifest generated from the declaration, everything registered through the entrypoint, golden load green, version coherent (3.22 #1, 3.72 #8).
4. **Plug in, as a PR.**
   - Add the `-server` / `-client` artifacts to `apps/*`.
   - Add the module to the **per-profile plug set** (dev / staging / prod / offline terminal), a versioned table, not code branches (3.72 #6).
   - The module ships **loaded-disabled** (flag off) and is rehearsed in staging first (3.22 #4, #5; 3.69 #6).
5. **Load.** At startup the loader:
   - discovers modules from the manifests, never the classpath (3.71 #1);
   - orders them from the dependency graph; a cycle or missing dependency refuses the start (3.71 #2);
   - runs config → migrations → seeds → DI → registrations → self-check → availability, each stage fail-closed, so a half-loaded plug is impossible (3.71 #3, #5);
   - checks the version against the module registry and the **BIR-accredited tag** (3.72 #7);
   - writes an **audited load report**, diffed against the previous startup (3.71 #8).
6. **Activate.** Flags are turned on per branch as an audited operations decision, which makes the module **loaded-enabled**. While a module is disabled, calls into its contract are refused with a reason (3.22 #4, 3.71 #6).
7. **Unplug.** Flag off → disabled → retired. **Data and migration history are never deleted**, because the books are permanent (3.71 #9).

---

## 6. Candidate modules (to be confirmed by the module map, 2.9 / 2.10)
- **Functional families**, with the business-line variants inside them: `purchasing`, `sales` (POS), `inventory`, `ar`, `ap`, `treasury`, `fixedassets`, `payroll`, `tax`, `budgeting`.
- **Line-only modules**, only where a line has its own workflows: `hotel` (folio, night audit), `commissary` (BOM, production), `motorcycle` (financing, LTO).

---

## 7. Moving today's skeleton (a later, separate change)
| Today | Target |
|---|---|
| `cas-desktop/` (`CasApp`) | `platform/cas-core-client` (shell) + `apps/cas-client-app` (launcher) |
| Journal Entry screen, controller, `JournalEntryLine` | `cas-core-client`, `com.cas.core.client.gl.journalentry`; its rules go to `cas-core-server` `com.cas.core.gl.domain` |
| `Account` + `sampleAccounts()` | the `Account` DTO moves to `cas-core-contract`; sample data is removed once the COA repository exists |
