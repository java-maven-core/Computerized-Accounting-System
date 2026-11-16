---
name: cas-javafx-ui-reports
description: JavaFX/FXML desktop UI, UX, design system, JasperReports report standards, TestFX UI testing, navigation shell and in-app help for this Computerized Accounting System (CAS) project. Use whenever building or reviewing a screen in cas-desktop (FXML views, controllers, ViewModels, cas-theme.css, AtlantaFX theming, Scene Builder), adding a TableView, money input mask or validation, writing a TestFX test or headless Monocle/xvfb CI job, designing a JRXML template or BIR book layout, registering a report in the report catalogue, building the main menu, role home screens, status strip or navigation register, checking reachability or golden per-role menus, or authoring help topics, tooltips, F1 anchors and walkthroughs. Also use for keystroke-count POS UX, en-PH/Asia/Manila formatting, and keeping screens and reports consistent across all seven businesses.
---

# JavaFX UI, Reports, Navigation & Help

This skill covers everything the CAS user sees: FXML screens, the shared design system, printed/exported reports, the navigation shell, UI tests, and in-app help. The stance: visual consistency is trust ("a screen that looks wrong is assumed to compute wrong"), so the look, the reports, and the menu are owned standards enforced by CI, not by memory. Screens display and send; services compute. Regulated report formats are copied, never improved.

## Core rules

**Screens and controllers**
- **FXML-first.** Every screen is an FXML file edited in Scene Builder; Java never builds the scene graph except genuinely dynamic pieces (custom cells, generated controls, the navigation renderer's registered cells). Why: designers iterate in Builder and lint can only check what is in FXML. (3.6 #3, 3.29 #3, 3.77 #4)
- **File conventions.** `<X>View.fxml` beside its controller, `fx:controller` matches the package case-exactly (Linux CI), `fx:id` camelCase matching the field, `styleClass` over inline styles, localizable text from resource bundles (`%key`), files stay Scene Builder-clean. (3.29 #3)
- **Thin controllers.** `@FXML` injection, `initialize()` wiring only, `handle<Action>` handlers, no SQL, no accounting rules, no formatting logic; dialogs through one shared helper. Data access sits behind Service/Repository with DI. Why: any developer can read any controller, and rules stay TDD-able in services. (3.6 #1, #9; 3.29 #4)
- **ViewModel when a screen earns it.** A controller past ~150 lines, or carrying logic worth testing without TestFX (balance status, Post-button enablement, mask behavior), gets a ViewModel of JavaFX properties; record the choice as an ADR. (3.6 #9, 3.35 #6)
- **Money is `BigDecimal`, never `double`**; inputs use `TextFormatter` masks (amounts, TIN, dates). (3.6 #6, #7)
- **Never freeze the UI.** DB queries, posting batches and report generation run in `javafx.concurrent.Task`/`Service`; UI updates via `Platform.runLater`; progress indicators for long operations. (3.6 #10)
- **Validate before posting** (e.g. ControlsFX `ValidationSupport`), confirm critical actions, track unsaved changes, enable/disable via bindings; double-entry rules are enforced at the form level too. Posted documents are read-only with a reversal workflow. (3.6 #8, scorecard)
- **Locale fixed deliberately:** `en-PH` formatting (peso sign, thousand separators), `Asia/Manila` everywhere, one shared date formatter for BIR reports; between tiers exchange ISO 8601 (`2026-11-11T14:30:00+08:00`), never locale strings. Why: locale drift between modules is an audit red flag. (3.6 #14)
- **Errors:** friendly, actionable messages that say how to fix; details logged; never raw stack traces; status-bar feedback instead of alert spam; a global exception handler. (3.6 #12, #15; 3.17 #3)
- **Role-aware and offline-aware UI:** role-based menus, session timeout, sensitive-data masking, and offline mode as designed states (offline screen set, visible sync/queue status, recovery path for rejected payloads). (3.6 #15)
- **Large ledgers:** pagination/lazy loading, background fetching; never load a whole year into one `TableView`. (3.6 #17)

**Design system**
- **One theme source.** AtlantaFX base plus `cas-theme.css` tokens are the only styling sources: no per-screen stylesheets, no inline `style="..."`, no hard-coded colors in FXML or Java. A screen with its own CSS is a fork of the design system. (3.29 #2)
- **Color semantics:** red = out of balance, green = balanced, amber = needs attention, as tokens. (3.17 #5, 3.29 #1)
- **Shared components** (money field with validation decoration, styled toolbar, standard error dialog, date picker row, help drawer) live in `com.cas.view.component`, promoted by rule of three, composed via `<fx:include>`. (3.29 #5, 6.9)
- **The design-system screen** renders every standard component; it ships with the first module and is the reviewer's ruler. Visual regression (TestFX + image compare) on it and key screens nightly; pixel drift is a PR blocker. Deviations are registered, not smuggled. (3.17, 3.29 #7, #8, #10)
- **UX for data entry:** keyboard-first flow, mnemonics/accelerators, logical tab order, sensible defaults (today's date, next entry number), minimal keystrokes; POS screens designed against a keystroke-count target. Wireframe with users before FXML; usability test with three users before UAT. (3.6 #14, 3.17)

**Reports**
- **Format-source hierarchy:** BIR books and forms reproduce the official layout exactly; principal/industry formats match the principal's document; only internal reports follow house style. When borrowed format and house style conflict, the borrowed format wins and the conflict is registered. (3.30 #4)
- **Styles live in the shared JRXML style/include library**, not in templates: 2-decimal money, peso sign per locale, negatives in parentheses, right-aligned numerics, one zero-vs-blank policy, distinct subtotal/grand-total treatment. (3.30 #2, #5)
- **Company data (name, address, TIN) reaches templates only via the company-profile config**, never typed in. (3.30 #1, 3.23)
- **Every page:** "Page x of y", period/branch stamp, printed-by and printed-at footer. Ledger page breaks repeat headers and key columns, no orphaned headers. Column totals tie out to their source query. (3.30 #1, #5)
- **Every report is in the report catalogue** (ID, name, format source, template path, parameters, owner, fixture reference). (3.30 #3)
- **JRXML is code:** versioned beside source, parameterized (period, branch), subreports/crosstabs for books, all templates compile in CI, rendered-sample fixture per report (known month to expected PDF). (3.6 #13, 3.30 #6)
- **Print/export parity:** PDF and XLSX from one template, tying out identically; export files named by period, branch, report ID. (3.30 #8)
- **Layout changes to a regulated report are compliance events:** owner review plus CPA sign and amendment-calendar check. (3.30 #9)

**Navigation shell**
- **Navigation is data.** Menus are generated from the navigation register (groups, order, labels, icons, shortcuts) derived from plug manifests and screen inventories; a plug-in adds rows, never shell code. A `MenuItem` built outside the single renderer fails the structure check. (3.74 #1, 3.75 #3, 3.77 #2, #3)
- **One renderer** consumes register + permissions + plug states + availability; the admin "what does this role see?" preview calls the same function. (3.76, 3.77 #3)
- **Only loaded-enabled plugs render**; excluded/disabled modules leave no trace (no grayed ghosts). Offline-unavailable actions are hidden with a named reason. (3.76 #1, #5)
- **Reachability:** every registered screen within two clicks of the shell, money screens within one. (3.74 #3)
- **Grouping is one ADR'd decision** with the process owners; role-scoped rendering filters it from the permission tables and never re-decides permissions. (3.74 #2, #6)
- **Labels from the language system (2.6), one icon per concept from the Ikonli icon map.** (3.74 #4)
- **Accelerators declared in the register and conflict-checked in CI**; a "go to screen" search is first-class. (3.74 #8, 3.77 #6)
- **Per-role home screens:** cashier to POS, accountant to journal + pending postings, owner to KPI dashboard, approver to pending-work tiles backed by live queries (never hardcoded zeros). The status strip (offline/sync, availability, session) is part of the shell. (3.74 #7, 3.75 #4, #5)
- **Degrade, never blank:** a rendering failure shows a named "temporarily unavailable" state. (3.77 #9)
- **Menu changes are audited and diffed per release** (golden per-role menus generated from permission data, never hand-edited). (3.77 #5, #8)

**Help**
- Each screen x role has a recorded help layer (microcopy, tooltip, screen help panel, first-use walkthrough, reference manual, or a documented "none needed"). F1/help opens that screen's topic via anchors. Topics are versioned in the repo, carry owner names, and money-rule topics carry their source citation and worked example. POS stays help-lean (tooltips only). Help currency is part of module DoD. (6.9)

## How to apply

### Adding or changing a screen
1. Start from the screen scaffold shape for its type (entry form / list+detail / POS): FXML skeleton, controller template, theme link, help anchor, TestFX smoke placeholder, ViewModel slot. (3.29 #9, 3.35, 6.9)
2. Lay out in FXML: `BorderPane` for shells, `GridPane` for forms, `TabPane` for module tabs, `TableView`/`TreeTableView` for ledgers and the COA tree. Use existing `com.cas.view.component` pieces before inventing.
3. Follow the starter conventions already in `cas-desktop/src/main/resources/com/cas/view/JournalEntryView.fxml`: `fx:id` prefixes `btn/txt/lbl/tbl/col/cmb/dp`, handlers `handle<Action>`.
4. Keep the controller thin; push computation to a service, push testable screen state to a ViewModel.
5. Run anything slow in a `Task`; bind the button's disabled state to the task's running state.
6. Add the screen to the navigation register (register row, manifest row, icon map, golden menu update) and its help topic anchor. (3.77 #7)
7. Write the TestFX smoke test (below) and check it against the design-system screen.

```xml
<!-- Good: token class, bundle text, fx:id matches field -->
<Label fx:id="lblBalanceStatus" styleClass="status-balanced" text="%journal.status.balanced"/>
<!-- Lint failure: inline style and hard-coded color/text -->
<Label style="-fx-text-fill: #2e7d32;" text="Balanced"/>
```

```java
// ViewModel extracted when logic should be tested headlessly (3.6 #9, 3.35 #6)
public class JournalEntryViewModel {
    private final ObjectProperty<BigDecimal> totalDebit = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final ObjectProperty<BigDecimal> totalCredit = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final BooleanBinding balanced = Bindings.createBooleanBinding(
        () -> totalDebit.get().signum() > 0 && totalDebit.get().compareTo(totalCredit.get()) == 0,
        totalDebit, totalCredit);
    public BooleanBinding postDisabledProperty() { return balanced.not(); }
}
```

### Screen review checklist
- No SQL, rules or formatting in the controller; size under ~150 lines or a ViewModel exists.
- No inline styles, per-screen CSS, hard-coded colors or magic pixel constants; text from bundle.
- `BigDecimal` for money; masks on amount/TIN/date fields; `en-PH` and `Asia/Manila` via the shared formatter.
- Long work off the FX thread; no frozen UI.
- Keyboard: mnemonics, accelerators (registered, no conflicts), tab order, focus states.
- Error messages say how to fix; empty state teaches ("No journal entries yet - post your first entry (F1 for a walkthrough)").
- Role and offline states considered; posted documents read-only.
- Screen registered in navigation, reachable within depth standard, help anchor present.

### Writing TestFX tests (3.35)
- Test layer map: rules headless in services/ViewModels (plain JUnit); screen wiring and interaction in TestFX; look-and-feel in screenshot regression; usability with humans. A UI test never asserts a money computation; it asserts the screen displays what the service computed and sends what the user typed.
- Look up nodes by `fx:id` only, never by visible text or node order. One screen per test class; load the seeded in-memory stack (H2 + seed packs, wired by DI), never a running server or production.
- Wait with TestFX's condition-based `waitUntil` (with timeout); assert disabled-during-run and result-after-complete states for `Task`-based actions; `Thread.sleep` is rejected at review.
- Test both branches of every confirmation dialog: OK posts, CANCEL leaves the entry intact. Drive dialogs from the FX thread (`interact(...)`) or extract the decision behind a seam.
- Headless CI: Gluon Monocle or `xvfb-run`, `FxToolkit.registerPrimaryStage()` in setup, runner config in a versioned CI file. Touched screens per commit, full UI + screenshots nightly.
- Flaky tests are defects: no retry-to-green; ticket and fix or delete within the sprint.
- Priority screens: journal entry, POS (keystroke flows, offline banner), master-data forms (TIN validation, decoration display), login/role menus.

```java
class JournalEntryViewSmokeTest extends ApplicationTest {
    @Override public void start(Stage stage) throws Exception {
        // load JournalEntryView.fxml against the seeded in-memory service stack
    }
    @Test void addLine_updatesTotalsLabel() {
        clickOn("#cmbAccount"); /* choose seeded account */
        clickOn("#txtDebit").write("1000.00");
        clickOn("#btnAddLine");
        verifyThat("#lblTotalDebit", hasText("₱ 1,000.00"));
    }
}
```
Note: `org.testfx:testfx-junit5` is still a TODO in `cas-desktop/pom.xml`; add it (plus Monocle for CI) when writing the first UI test. The skeleton's first smoke test: app boots, JournalEntry screen loads, Add Line fills the table, totals label updates.

### Building or changing a report (3.30)
1. Decide and record the format source (BIR form / USALI line / principal format / house-internal). For BIR or principal formats, obtain the official layout and mimic it exactly.
2. Start from the report scaffold: standard template copy, library styles, catalogue row, fixture stub.
3. Use only library styles; pull company name/TIN/address from config parameters; parameterize period and branch.
4. Apply presentation rules: right-aligned numerics, parentheses for negatives, one zero policy, Page x of y, repeated headers, totals tying to the query.
5. Add the rendered-sample fixture (known month to expected PDF) and confirm the template compiles in CI; check PDF and XLSX tie out.
6. For regulated layouts, route the change through owner review, CPA sign-off and the amendment calendar check before merging.
7. Compare against the reference report.

### Navigation work (3.74-3.78)
- Adding a module or screen: register rows only; the renderer picks them up. Never add `MenuItem`s in code.
- Verify with the navigation test pack: golden per-role menus (generated from permission data), reachability walk within the depth standard, zombie check (disable a module, assert zero traces), "go to screen" search finds every screen, accelerator conflict test.
- Coverage verdict per module and submodule across five checks: reachability, menu truth, role fidelity, icon/label conformance, grouping/order conformance. Non-conforming blocks flag-on; a submodule with no screens is a recorded verdict.
- Help topics and UAT scripts cite menu paths that are checked against the rendered tree.
- Menu-visible changes between accredited versions go in the release note.

### Help topics (6.9)
- Inventory needs per screen x role (what is this process, how does the system process it, what next when stuck, who to ask) before choosing placement.
- Topic template: purpose (two sentences), source documents, how the system processes it (module, statuses, GL postings, reports), exceptions, escalation path, owner name and date. Author with the process owner.
- Money-rule topics: rule-table citation plus worked example, CPA-reviewed.
- Help keys ride the resource bundles; lint for missing and orphan anchors. UAT scripts include help walkthroughs; a failed walkthrough is a defect at functional severity.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 2 for screens; Tier 3 when the screen posts money or gates access; Tier 4 for BIR book/report layouts.
- **Baseline rules that bite hardest here:** §18 (usability, no colour-only status, confirmations), §11, AI-CODE-004 (no hard-coded zeros or fake tiles), AI-CODE-005.
- **Note:** UI numeric rules (≤2 clicks, ~150-line controller) are project targets pending decision (profile §11).
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.06-enterprise-grade-gui-development-with-javafx.md` | JavaFX/FXML skills checklist, layouts, controls, concurrency, theming, i18n/locale, report-engine craft, enterprise-grade scorecard, ecosystem libraries | Building any screen, choosing controls, reviewing a screen against the scorecard |
| `references/3.17-ux-ui-design-skills.md` | User-centered design, wireframing, data-entry UX, tokens, usability testing, accessibility | Designing a new workflow or POS screen before FXML |
| `references/3.29-javafx-ui-standards-and-design-system-skills.md` | UI style guide, theme rules, FXML and controller standards, component library, FXML lint, design-system screen, visual regression, scaffold, governance | Writing/reviewing FXML, CSS, components, CI lint for views |
| `references/3.30-report-format-standards-and-report-design-system-skills.md` | Report style guide, JRXML style library, report catalogue, format-source hierarchy, presentation conventions, CI compile/render, reference report, export parity, change control | Any JasperReports template, BIR book layout, export or report review |
| `references/3.35-javafx-ui-testing-skills.md` | JavaFX test pyramid, TestFX recipe, headless CI, async waits, dialogs, ViewModel extraction, priority screens, seeded data, flakiness | Writing or reviewing UI tests or UI CI jobs |
| `references/3.74-navigation-and-menu-presentation-specification-skills.md` | Navigation register, grouping ADR, depth standard, icons/labels, ordering, role scoping, home screens, shortcuts/search | Specifying menus, grouping, home screens |
| `references/3.75-navigation-shell-creation-skills.md` | Building the shell FXML, register-rendered tree, per-role home tiles, status strip, icons as assets, acceptance gate | Building or changing the main screen |
| `references/3.76-navigation-loading-and-usage-skills.md` | Menus from loaded-enabled plugs, role/branch scoping, deep links, offline navigation, disabled module transition, change flow | Wiring menus to plug states, permissions, offline mode |
| `references/3.77-navigation-implementation-mechanics.md` | Enforcement map, single renderer, both-directions gate, FXML lint at shell, navigation test pack, accelerator checks, DoD line, failure mechanics | Implementing the renderer or its CI checks/tests |
| `references/3.78-navigation-coverage-verification-skills.md` | Coverage universe, five checks, submodule depth, verdict model, coverage matrix, standing sweep, seam E2E, help/UAT path check | Verifying navigation coverage for a module or release |
| `references/6.09-user-help-and-in-app-guidance-skills.md` | Help-needs inventory, placement matrix, F1 anchoring, topic content, citations, versioning, empty states, help testing, onboarding | Writing help, tooltips, walkthroughs, empty/error states |

## Related skills

- `cas-testing-tdd` - unit/TDD discipline, seed packs, builders, JaCoCo; the headless layer under the UI tests.
- `cas-backend-architecture` - services, Quarkus, config-driven design (company profile config), ADRs, repo structure.
- `cas-module-plugins-variants` - plug manifests, loader, activation flags that feed the navigation register.
- `cas-audit-trail-iam` - permission tables and role decisions that menus render; audited register changes.
- `cas-offline-sync-pos` - offline states, sync banner, POS peripherals and thermal receipts.
- `cas-ph-tax-bir-compliance` - BIR books/forms whose layouts reports must mimic; accreditation implications of UI/report changes.
- `cas-database-data` - KPI dashboards behind owner home tiles, data dictionary.
- `cas-release-cicd` - CI gates, jpackage installers, release notes.
- `cas-project-governance` - code review program, technical writing, helpdesk, training, module documentation.

## Regulatory note

BIR book and form layouts, and any statutory content shown in reports or help (rates, thresholds, form numbers), must be verified against the current BIR/agency publication before encoding, and carried as effective-dated, source-cited data or registered templates, not hard-coded. Grouping and labeling of regulated surfaces (Z-report, BIR-format output screens) should be re-verified against accreditation guidance at each spec revision. (3.30 #4, #9; 3.74)
