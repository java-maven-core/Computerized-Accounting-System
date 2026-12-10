---
name: cas-ui-and-coding-standards
description: Screen design and coding standards for the LEGACY Guanzon CAS jdk21 modules only (appdriver-*, login, cas-app, cas-security, cas-sysmonitor, cas-core, cas-param, cas-clt, cas-fund, cas-invx, cas-invx-whse, cas-poqt, cas-po, cas-porc, cas-disb, cas-sls; groupId ph.com.guanzongroup, 0.3-SNAPSHOT, branch jdk21). Use when building, porting or reviewing a screen, controller, model, validator, pom or module in those repos, or porting integsys/old-module screens into them. Do NOT use for the new CAS build (cas-desktop/, platform/, modules/, apps/, the Quarkus server): use cas-javafx-ui-reports, cas-backend-architecture and cas-testing-tdd there.
---

> **Scope (project record, 2026-12-07).** This skill governs work on the legacy jdk21 module repos listed below and nothing else. It does not apply to the new CAS build under ADR-0002, where the 14 framework `cas-*` skills govern; several rules here (client SQL, JUnit 4, per-module CSS, FX-thread loading, Hungarian naming, `ServiceLoader` self-registration) conflict with them on purpose. The copies of these repos under `legacy/` in this repository are reference snapshots: do not modify them here. See `docs/project-profile.md` §2.

# CAS screen design and coding standards

These are the approved standards of the Guanzon Computerized Accounting System's new modules:
- **appdriver:** `appdriver-constant`, `-iface`, `-base`, `-agent`.
- **Programs:** `login`, `cas-app` (the main program).
- **Modules:** `cas-security`, `cas-sysmonitor`, `cas-core`, `cas-param`, `cas-clt`, `cas-fund`, `cas-invx`, `cas-invx-whse`, `cas-poqt`, `cas-po`, `cas-porc`, `cas-disb`, `cas-sls`.

Apply them to every new or ported screen and class. The details are in `references/`:
- `references/standard-screen.css`: the approved CSS blocks, copied verbatim. Append them to each module's `StyleSheet.css` and `Tables.css`. Copy `search-field.png` beside the CSS file.
- `references/screen-wiring.md`: the screen contract with code (ScreenProvider, access, footer, monitor, signals, close).
- `references/code-patterns.md`: factories, models (lazy references), validators, status changes, hooks, tests and poms.

## 1. Ground rules (always)

- **Old projects stay untouched.** Never edit these; copy from them into the new modules instead:
  - cas-purchasing, cas-parameter, cas-client, cas-inv, cas-inv-warehouse;
  - cas-cashflow, cas-tbjhandler, cas-sales, integsys.
- **Never change the VAT computation.**
- **Never rename or remove a public method or its signature.** Changes are additive.
- **Keep business quirks exactly as found.** Mark each one with a `NOTE` comment and list it in your report.
  Only these may be fixed:
  - a field that is never built (an NPE waiting to happen);
  - a missing cache check;
  - a crash that your own change would introduce.
  Fix anything else only when the user decides.
- **The user handles Git.** Never commit; you may give staging and commit steps.
- **Files on the user's PC:** CRLF line endings. Before writing, check that the PC file is unchanged against your base copy (md5). Delete only what the user names.
- **No invented business rules.** An unknown value or code is a question for the user, not a guess.
- **Module key for user rights:** `ActionAuthManager(poGRider, "cas-purchasing")` keeps the key "cas-purchasing". It is a key in the rights table, not a project.

## 2. Platform

- **Java and Maven:**
  - JDK 21: `maven.compiler.release` 21; maven-compiler-plugin 3.11.0; surefire 3.2.5.
  - groupId `ph.com.guanzongroup`, version `0.3-SNAPSHOT`, branch `jdk21`.
  - Packages `ph.com.guanzongroup.<appdriver|cas>.<module>.*`.
- **JavaFX:**
  - OpenJFX **21.0.5** (`javafx-controls`, `javafx-fxml`, `javafx-swing` only where SwingNode is used). Declared per project; `<optional>true</optional>` in library modules.
  - cas-app starts through `Launcher` (a plain class that calls `Main.main`), so JavaFX can sit on the classpath.
- **JavaFX 8-only libraries are forbidden.** Use these versions:
  - `de.jensd:fontawesomefx-fontawesome:4.7.0-9.1.2` (never `fontawesomefx` 8.9);
  - `com.jfoenix:jfoenix:9.0.10`;
  - `org.controlsfx:controlsfx:11.2.1`.
- **No internal APIs:**
  - no `com.sun.javafx.*` skins/behaviors and no `TableHeaderRow` (use `JFXUtil.keepColumnOrder`);
  - no `com.sun.rowset` (use `RowSetProvider.newFactory().createCachedRowSet()`);
  - no JAXB (`javax.xml.bind`) and no nashorn.
- **Tests:** JUnit 4.13 + `mockito-core` 5.x, with no database. Live-DB tests are `*IT` and are skipped unless a config folder is passed.

## 3. Naming and code style

- **Hungarian prefixes**, as in the existing code:
  - fields: `po` object, `ps` String, `pn` int, `pb` boolean, `pd` date, `px` constant;
  - locals: `lo`, `ls`, `ln`, `lb`;
  - parameters: `fo`, `fs`, `fn`, `fb`.
  Examples: `poGRider`, `psCompanyID`, `pnEditMode`, `poJSON`, `lsSQL`, `loRS`.
- **Results are `JSONObject`** with `"result"` = `"success"` / `"error"` and `"message"`. Use one `utility.Results` helper (`success()`, `error(msg)`, `isSuccess(json)`), not private copies.
- **Errors are never swallowed.** Log SQL errors, return an error JSON, and show it to the user. Model init errors go through `Models.initFailed(...)`, which logs even without a log wrapper.
- **No debug output.** Remove `System.out.println`; use `Logger.getLogger(getClass().getName())`, and never a copy-pasted class name.
- **Comments say why**, in short plain English (e.g. `//JDK 21: com.sun.rowset is not exported`).
- **Small classes.** Split a large controller into same-package helpers (`*Lookups`, `*DuplicateChecks`, `*EntryRules`, `*AddressTab`), keeping the public methods unchanged.

## 4. Screen layout (approved look, applied to every screen)

No header strip: cas-app's tab names the screen. From top to bottom:
1. **Filter or search bar** (`screen-header`), only where the screen has filters: white, with a bottom line #D5D8DD.
2. **Body** (`screen-body`, on the BorderPane center): #F4F5F7, with content in `screen-card` (white, border #C3C8CF, radius 6–8).
3. **Footer** (`HBox.screen-footer`, on the BorderPane bottom): white, with a top line #D5D8DD. It holds, in order:
   - `lblSource` (class `footer-source`): the company;
   - a `<Region HBox.hgrow="ALWAYS"/>` spacer;
   - the process buttons, right-aligned;
   - a `footer-divider`;
   - **Close**.

Fields and grids:
- Labels are 12 px, right-aligned in one column (about 130 px), two label/field pairs per row.
- Section titles use `section-title` (#EEF0F2, orange #FF8201 left edge, bold, normal case). Status boxes use `status-box`.

**Compact sizes** (approved 2026-11-29):
- fields 24 px in 28 px rows (4 px gap), column gaps 8;
- card padding 6 / 8, gaps 6;
- footer 40 px, buttons 28 px (`button_process`, icon left of the text);
- table rows 24 px, table header 26 px.

**Colours:**
- outlines #A9AFB8, focus #FF8201;
- tables: grid #A9AFB8, header #E6E9ED; separators #A3A9B2;
- Save / Confirm / Approve / Okay buttons are outlined orange (by id).
- Use the CSS classes, never inline `style` colours: inline styles beat the stylesheet.

**Fonts:** the system font (Segoe UI). **Never set a font on `.root`:** `FontAwesomeIconView` carries the `root` style class, so its icons turn into boxes.

**Tabs:**
- An **Attachments** tab is two cards: list 30% (attachment no., type, table, Add/Remove) and preview 70% (`stackPane1`).
- A side list next to the fields is 60/40 or 70/30 and never wider than its pane. Set a root `minWidth`; cas-app scales the screen down to 80%, then scrolls.

**FXML hygiene:**
- Every element used has its `<?import ...?>`, including `Region`.
- Keep every `fx:id` and handler when restyling, and check them file by file.
- Make no node-level `stylesheets=` that would override `Form.css`.

**Pop-up forms** (client windows) keep a white body with their own header: logo, title and close button.

## 5. Keyboard and behaviour

- **Search fields:**
  - Enter or F3 searches the typed text; F4 is a second search on barcode/description.
  - Enter on a field that still shows its loaded record moves on.
  - Tab always moves to the next field and never opens a search.
  - Search fields have the `search-field` class (magnifier) and the tooltip "Enter or F3: search".
- **Shortcuts** work only while the button is shown and enabled; tooltips show them.

  | Key | Action |
  |---|---|
  | Ctrl+N | New |
  | Ctrl+O | Browse |
  | Ctrl+E | Update |
  | Ctrl+S | Save |
  | Esc | Cancel |
  | Ctrl+P | Print |
  | Ctrl+R | Retrieve |
  | F10 | Confirm / Approve |

- **Remarks:** Enter goes to the next field and Ctrl+Enter makes a new line. Tab / Shift+Tab leave the area.
- **Auto-suggest:** starts after 2 characters, 300 ms after the last key, top 15 rows. Codes match from the start, names anywhere. Up/Down move, Enter or click picks, Esc closes. A pick loads the record through the same code as the search.
- **Window keys** act only while the screen's tab is showing. F12 belongs to cas-app; it is a hidden feature, so screens show no F12 hints.
- **Tables load on the JavaFX thread** (small, LIMITed queries). Never use background threads that share controller models.
- **Status label** shows the mode: NEW, "OPEN (EDITING)", OPEN.
- **Message boxes:** use `ShowMessageFX` (appdriver-agent) for all messages.

## 6. Screen contract checklist (every new transaction screen)

1. **Footer company:** call `ScreenFooter.showCompany(lblSource, poApp, psCompanyID)` with the company from `setCompanyID`.
2. **System monitor:**
   - if a monitor lists the screen's transactions, claim it in the module's provider with `.withMonitors("<monitor name or code>")`;
   - add `public void retrieveBySystemMonitor(String transNo)`, which opens the transaction like Browse inside `Platform.runLater`;
   - wrap every Save / Confirm / Approve / Return / Cancel / Void / Post / Verify / Certify / Close call: `poJSON = ScreenSignals.changed(poController.ConfirmTransaction(""));`.
3. **User access:**
   - declare the buttons in the provider with `.withActions(...)`;
   - hide them in `initialize()` with `ScreenAccess.of(poApp, this).action("KEY", btn...).apply()`;
   - use the same keys in both places; a test checks they match.
4. **Layout:** as in section 4: footer buttons, no header strip, Attachments 30/70, compact sizes, and both CSS blocks appended.
5. **No visible F12 or switching hints.**
6. **Unsaved changes and Close:**
   - `hasUnsavedChanges()` returns true in ADDNEW / UPDATE;
   - Close runs `setOnClose` (cas-app removes the tab), otherwise it closes the window.
7. **Registration:**
   - add the screen to the module's `ScreenProvider` (in `META-INF/services/ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider`) under the integsys menu object key (`ph.com.guanzongroup.integsys.views.<Name>Controller`);
   - add a test: registered, FXML packaged, access keys match.

## 7. Porting integsys / old-module screens and objects

- Copy the screen (read only) into `ph.com.guanzongroup.cas.<module>.ui`, with its FXML under `/ph/com/guanzongroup/cas/<module>/ui`.
- Rewire it to the new module's factories and the agent's `ScreenInterface`. Set `JFXUtil.setApplicationDriver` in `setGRider`. Remove the integsys `GUI.oApp`, `unloadForm` and F12 code.
- **Industry copies:**
  - when they differ only in layout or search, use one shared screen with a profile (`*Profile`, `*ProfileView`, small subclasses per profile) registered under every industry's menu key;
  - port real forks separately; copies that are the same share one class.
- **Identical industry validators** become one shared validator. The factory keeps the same industries and returns the shared rules for an unknown code.
- **Breaking module cycles:** use a hook interface in the lower module, found with `ServiceLoader` and implemented in the higher one. Examples: `ClientAccreditationListener` → cas-fund, `PaymentRequestWriter` → cas-app bridge.

## 8. Reporting work

- Say what changed, file by file.
- Give the exact build and test commands and their actual results (counts). Label anything not run, e.g. "not run on screen".
- List the quirks kept and the leftovers the user should delete.
- Give the build order:
  appdriver-constant, appdriver-iface, appdriver-base, appdriver-agent, login, cas-security, cas-sysmonitor, cas-core, cas-param, cas-clt, cas-fund, cas-invx, cas-invx-whse, cas-poqt, cas-po, cas-porc, cas-disb, cas-sls, cas-app.
