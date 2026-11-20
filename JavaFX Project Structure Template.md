# JavaFX Project Structure Template — Computerized Accounting System

**Stack:** Java 21 · JavaFX 21 (FXML) · Maven · AtlantaFX theme · ControlsFX · BigDecimal for all money

This document defines the project layout and naming conventions, and accompanies the runnable skeleton in the **`cas-desktop/`** folder.

> **Architecture (ADR-0002, accepted 2026-11-20).** The CAS is **desktop clients + a central Quarkus server**. This desktop app holds **screens only**: no SQL, no database credentials, no business rules.
> - Posting, VAT, withholding, numbering and every repository live in **`cas-server`**, which the client reaches through the REST API.
> - Offline POS terminals use a local SQLite outbox (3.79–3.83).
> - The target repository structure (platform core, modules split into contract / server / client, apps) is in **`REPO-MAP.md`**, which takes precedence over the single-app layout below. The layout below describes today's starter skeleton and its client-side conventions.

---

## 1. Project Directory Layout

```
cas-desktop/
├─ pom.xml                      # Maven build (javafx-maven-plugin)
├─ src/main/
   ├─ java/com/cas/
   │  ├─ CasApp.java            # Application entry point (Stage, theming, exception handler)
   │  ├─ model/                 # Domain objects with JavaFX properties (TableView-ready)
   │  │  ├─ Account.java
   │  │  └─ JournalEntryLine.java
   │  ├─ controller/            # Thin FXML controllers — NO SQL, NO business rules
   │  │  └─ JournalEntryController.java
   │  ├─ (business rules, SQL and repositories are NOT here: they live in cas-server, ADR-0002)
   │  ├─ api/                   # Calls to the cas-server REST API (generated from the -contract, 3.32)
   │  ├─ reporting/             # Viewing/exporting reports produced by the server (JasperReports)
   │  └─ util/                  # Formatters, validators, sequence generators
   └─ resources/com/cas/
      ├─ view/                  # FXML files — one per screen, named <X>View.fxml
      │  └─ JournalEntryView.fxml
      └─ css/
         └─ cas-theme.css       # App-wide stylesheet loaded by FXML
└─ src/test/
   ├─ java/com/cas/             # Test packages mirror src/main package-for-package (3.34 #1)
   │  └─ <screen>/
   │     └─ JournalEntryViewModelTest.java   # client tests: ViewModels headless, screens via TestFX (3.35)
   │                                         # (PostingServiceTest lives in cas-server, ADR-0002)
   └─ resources/
      └─ seeds/                 # CSV seed packs loaded into H2 per test run (3.8 #10)
```

> FXML and CSS live under **`src/main/resources`** (not `src/main/java`) so they are processed as classpath resources. The Java package path mirrors the resource path so `getResource("/com/cas/view/...")` works.

> **Planned repo-level artifacts as the build proceeds** (per the skills doc — not shown in the tree above): `docs/` (ADRs, research dossiers, module contracts, contract & module registries, relationship map — 2.9/2.10/3.14/3.32), `docs/dictionary/` (data-dictionary CSVs, central + per-module — 4.4), `docs/schema/` (**CI-generated DDL renders**: `cas-full.sql` + per-module files, regenerated from the migrations, never hand-edited — 3.53), the **server's** `src/main/resources/db/migration/core/` and `db/migration/<module>/` (ADR-0002, `REPO-MAP.md`) (Flyway migrations — the one authoritative home per CREATE statement; shared-core tables in `core/`, module tables in the module's folder, load-order declared in Flyway `locations` — 3.52/3.53), and `test/seeds/central/` (CSV seed packs — 3.8 #10).

---

## 2. Naming Conventions

| Item | Convention | Example |
|---|---|---|
| FXML views | `<Purpose>View.fxml` | `JournalEntryView.fxml`, `ChartOfAccountsView.fxml` |
| Controllers | Same name + `Controller` | `JournalEntryController.java` |
| `fx:id` prefixes | `btn`, `txt`, `lbl`, `tbl`, `col`, `cmb`, `dp`, `chk`, `menu` | `txtReference`, `colDebit`, `tblLines` |
| Event handlers | `handle<Action>` | `handleAddLine()`, `handlePost()` |
| Money fields | `BigDecimal` only (never `double`/`float`) | `ObjectProperty<BigDecimal>` |
| View models (later) | `<Purpose>ViewModel` | `JournalEntryViewModel` |
| Services (**server only**, ADR-0002) | `<Domain>Service` | `PostingService`, `VatService` |
| Repositories (**server only**, ADR-0002) | `<Entity>Repository` | `JournalEntryRepository` |
| API clients (client side) | `<Domain>Api` | `JournalEntryApi` *(illustrative; fixed by the module contract, 3.32)* |

---

## 3. Layering Rules (Enterprise Discipline)

1. **Controller is thin.** It reads input, calls the server API (through a ViewModel when the screen earns one), and updates the UI. If you can describe it as an accounting rule, it belongs in **`cas-server`**, not in the client (ADR-0002).
2. **The server's service owns business rules.** Posting = validate balance → save entry + lines in ONE transaction → write audit log → generate next sequence number, all inside `cas-server`. ACID applies: all lines commit or none do.
3. **The server's repository owns SQL.** The client never builds SQL and holds no database credentials.
4. **Money is `BigDecimal`.** Currency display formatting happens at the view layer only.
5. **Long work runs on `Task`/`Service`.** The UI thread never waits on the database.
6. **Posted is immutable.** After posting, the screen switches to read-only with a *Reversal* workflow — never delete.

---

## 4. Planned Screens (one FXML + controller each)

| Module | View | Notes |
|---|---|---|
| Login / role check | `LoginView.fxml` | Role determines visible menus |
| Dashboard | `DashboardView.fxml` | Balances, receivables aging snapshot |
| Chart of accounts | `ChartOfAccountsView.fxml` | `TreeTableView` (account hierarchy) |
| **Journal entry** | `JournalEntryView.fxml` | ✅ Starter skeleton included |
| POS / cashiering | `POSView.fxml` | Fast-key selling, offline-first (1.10), X/Z reports — **core for all three retail lines (1.1–1.3)** |
| General ledger / trial balance | `LedgerView.fxml` | Read-only, paginated tables |
| Customers / vendors | `CustomerView.fxml`, `VendorView.fxml` | Master data: TIN, address, tax codes (BIR) |
| AR / AP documents | `SalesInvoiceView.fxml`, `PurchaseBillView.fxml` | Gap-free sequential numbering |
| Payroll | `PayrollView.fxml` | SSS/PhilHealth/Pag-IBIG + withholding tax |
| Reports | `ReportsView.fxml` | FS outputs aligned to PFRS groupings |
| Admin | `UserAdminView.fxml`, `AuditLogView.fxml` | Roles, immutable audit trail |

---

## 5. Dependencies (see `pom.xml`)

| Library | Purpose |
|---|---|
| `org.openjfx:javafx-controls`, `javafx-fxml` | UI toolkit |
| `io.github.mkpaz:atlantafx-base` | Enterprise-grade CSS theme |
| `org.controlsfx:controlsfx` | Validation support, decorations |
| `org.postgresql:postgresql` *(add later, **server only**)* | Database driver — **production default** (skills doc 3.15). Never a client dependency (ADR-0002) |
| `com.mysql:mysql-connector-j` *(optional, later, **server only**)* | Alternative engine — 3.15 covers both; PostgreSQL is the house default |
| `org.flywaydb:flyway-core` *(add later, **server only**)* | Schema migrations — applied by the pipeline, never by hand (3.8/3.12) |
| `net.sf.jasperreports:jasperreports` *(add later)* | BIR-style books & report exports, filled on the server; the client views and exports them |
| `org.xerial:sqlite-jdbc` *(later, **offline POS terminals only**)* | Local outbox store for offline selling (3.67, 3.80) |
| `org.testfx:testfx-junit5` *(add later)* | Automated UI testing |

---

## 6. Build & Run

**Prerequisites (one-time setup per machine):**

The full, tested setup is in **`docs/DEVELOPER-SETUP.md`**, which takes precedence over this summary.

1. **JDK 21 (LTS)**: point `JAVA_HOME` at JDK 21 and verify with `./mvnw -v`, which must report Java 21. `java -version` may show another JDK on PATH (on the reference machine it shows 25 by design), so it isn't the check.
2. **Maven**: no separate install. The Maven Wrapper (`./mvnw`, `.\mvnw.cmd` in PowerShell) is committed and downloads the pinned Maven 3.9.16.
3. **IDE**: IntelliJ IDEA (Community) or VS Code with Java extensions; open the project via its `pom.xml`.
4. **Scene Builder**: install Gluon Scene Builder and set it as the FXML editor in the IDE.

```bash
cd cas-desktop
./mvnw clean javafx:run     # run the app (see ISS-013: the starter screen may fail to load)
./mvnw clean package        # build the JAR
./mvnw spotless:apply       # auto-format all sources (google-java-format / Google Java Style)
./mvnw verify               # format check + tests + JaCoCo coverage report (target/site/jacoco)
```

For distribution, produce a native installer with a bundled JRE. This step is **not yet tested** on this project; installer signing and packaging are owned by cas-release-cicd (3.87).

```bash
./mvnw clean javafx:jlink   # modular runtime image
jpackage --name CAS --type msi --input target --main-jar cas-desktop-1.0.0-SNAPSHOT.jar
```

---

## 7. Extend the Skeleton — Suggested Order

1. Replace `Account.sampleAccounts()` with a call to the **cas-server** chart-of-accounts API (`AccountRepository` lives on the server, ADR-0002).
2. Create `PostingService` **in cas-server** and move the posting validation out of the controller. The client keeps only display logic, in a ViewModel.
3. Wrap the post call in a `javafx.concurrent.Task` (background) with a progress indicator.
4. Add `ValidationSupport` (ControlsFX) to the header and line forms.
5. The **server** allocates the next entry number, never the client. **Caution:** a plain database sequence is *not* gap-free (it skips numbers on rollback). The allocation method is PROP-0001 **G2** (a locked counter row, 3.63, plus reserved ranges for offline terminals), still to be decided.
6. Write the first TestFX smoke test (3.35): app loads, JournalEntry screen shows, Add Line fills the table, totals label updates — with the headless runner (Monocle/xvfb) so it also passes in Linux CI.
