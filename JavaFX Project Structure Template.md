# JavaFX Project Structure Template — Computerized Accounting System

**Stack:** Java 21 · JavaFX 21 (FXML) · Maven · AtlantaFX theme · ControlsFX · BigDecimal for all money

This document defines the project layout and naming conventions, and accompanies the runnable skeleton in the **`cas-desktop/`** folder.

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
   │  ├─ service/               # Business rules: posting, balancing, VAT, withholding
   │  ├─ repository/            # JDBC/SQL data access (one class per table/aggregate)
   │  ├─ reporting/             # JasperReports adapters (PDF/XLSX export)
   │  └─ util/                  # Formatters, validators, sequence generators
   └─ resources/com/cas/
      ├─ view/                  # FXML files — one per screen, named <X>View.fxml
      │  └─ JournalEntryView.fxml
      └─ css/
         └─ cas-theme.css       # App-wide stylesheet loaded by FXML
└─ src/test/
   ├─ java/com/cas/             # Test packages mirror src/main package-for-package (3.34 #1)
   │  └─ service/
   │     └─ PostingServiceTest.java   # TDD target #1 — worked example (3.34 #3), first red test
   └─ resources/
      └─ seeds/                 # CSV seed packs loaded into H2 per test run (3.8 #10)
```

> FXML and CSS live under **`src/main/resources`** (not `src/main/java`) so they are processed as classpath resources. The Java package path mirrors the resource path so `getResource("/com/cas/view/...")` works.

> **Planned repo-level artifacts as the build proceeds** (per the skills doc — not shown in the tree above): `docs/` (ADRs, research dossiers, module contracts, contract & module registries, relationship map — 2.9/2.10/3.14/3.32), `docs/dictionary/` (data-dictionary CSVs, central + per-module — 4.4), `docs/schema/` (**CI-generated DDL renders**: `cas-full.sql` + per-module files, regenerated from the migrations, never hand-edited — 3.53), `cas-desktop/src/main/resources/db/migration/core/` and `db/migration/<module>/` (Flyway migrations — the one authoritative home per CREATE statement; shared-core tables in `core/`, module tables in the module's folder, load-order declared in Flyway `locations` — 3.52/3.53), and `test/seeds/central/` (CSV seed packs — 3.8 #10).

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
| Services | `<Domain>Service` | `PostingService`, `VatService` |
| Repositories | `<Entity>Repository` | `JournalEntryRepository` |

---

## 3. Layering Rules (Enterprise Discipline)

1. **Controller is thin.** It reads input, calls a service, and updates the UI. If you can describe it as an accounting rule, it belongs in `service/`.
2. **Service owns business rules.** Posting = validate balance → save entry + lines in ONE transaction → write audit log → generate next sequence number. ACID applies: all lines commit or none do.
3. **Repository owns SQL.** Controllers and services never build SQL strings.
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
| `org.postgresql:postgresql` *(add later)* | Database driver — **production default** (skills doc 3.15) |
| `com.mysql:mysql-connector-j` *(optional, later)* | Alternative engine — 3.15 covers both; PostgreSQL is the house default |
| `org.flywaydb:flyway-core` *(add later)* | Schema migrations — applied by the pipeline, never by hand (3.8/3.12) |
| `net.sf.jasperreports:jasperreports` *(add later)* | BIR-style books & report exports |
| `org.testfx:testfx-junit5` *(add later)* | Automated UI testing |

---

## 6. Build & Run

**Prerequisites (one-time setup per machine):**

1. **JDK 21 (LTS)** — install and set `JAVA_HOME`; verify: `java -version`
2. **Maven** — install and verify: `mvn -version` (or use the Maven Wrapper `./mvnw` once committed)
3. **IDE** — IntelliJ IDEA (Community) or VS Code with Java extensions; open the project via its `pom.xml`
4. **Scene Builder** — install Gluon Scene Builder and set it as the FXML editor in the IDE

```bash
cd cas-desktop
mvn clean javafx:run        # run the app
mvn clean package           # build the JAR
mvn spotless:apply          # auto-format all sources (google-java-format / Google Java Style)
mvn verify                  # format check + tests + JaCoCo coverage report (target/site/jacoco)
```

For distribution, produce a native installer with a bundled JRE:

```bash
mvn clean javafx:jlink      # modular runtime image
jpackage --name CAS --type msi --input target --main-jar cas-desktop-1.0.0-SNAPSHOT.jar
```

---

## 7. Extend the Skeleton — Suggested Order

1. Replace `Account.sampleAccounts()` with `AccountRepository.findAll()` (JDBC).
2. Create `PostingService` and move the posting validation out of the controller.
3. Wrap the post call in a `javafx.concurrent.Task` (background) with a progress indicator.
4. Add `ValidationSupport` (ControlsFX) to the header and line forms.
5. Generate the next entry number from the database sequence — never from the client count.
6. Write the first TestFX smoke test (3.35): app loads, JournalEntry screen shows, Add Line fills the table, totals label updates — with the headless runner (Monocle/xvfb) so it also passes in Linux CI.
