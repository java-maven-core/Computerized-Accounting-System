# WI-0003 Migration Plan: `cas-desktop/` into the repo-map layout

| Field | Value |
|---|---|
| Work item | WI-0003 (APR-0008), risk tier 2 |
| Status | **PROPOSED**: no file moves until the project owner confirms this plan (work-item record; 3.28 #5) |
| Author / date | Claude Code, 2026-11-20 |
| Inputs inspected | `cas-desktop/` (6 source files, pom, wrapper), `REPO-MAP.md` §1, §2, §4, §7, ADR-0002, `.gitignore`, every live document that mentions `cas-desktop` |

## 1. Outcome
Today's single-app skeleton lives where the approved repo map says. The build runs from the repo root, and two known defects are fixed on the way:
- the missing `GridPane` import (ISS-013);
- the unformatted files (ISS-005, the format part).

After this change:
- The **Journal Entry screen opens**, which has never been observed.
- The **QUICK CHECK gate passes**; today it FAILs.

## 2. Target layout

```
/ (repo root)
├─ pom.xml                         NEW  cas-parent: aggregator + shared versions and plugins
├─ mvnw, mvnw.cmd, .mvn/wrapper/   MOVED from cas-desktop/ (unchanged, mvnw stays executable)
├─ platform/
│  ├─ cas-core-contract/           NEW  plain Java, no JavaFX, no framework
│  │  └─ src/main/java/com/cas/core/contract/gl/Account.java
│  └─ cas-core-client/             NEW  JavaFX shell, design system, core screens
│     ├─ src/main/java/com/cas/core/client/shell/CasShell.java              (from CasApp)
│     ├─ src/main/java/com/cas/core/client/gl/journalentry/
│     │    JournalEntryController.java, JournalEntryLine.java, SampleAccounts.java
│     └─ src/main/resources/com/cas/core/client/
│          gl/journalentry/JournalEntryView.fxml   (beside its controller, 3.28)
│          theme/cas-theme.css                     (design system, 3.29)
└─ apps/
   └─ cas-client-app/              NEW  launcher only
      └─ src/main/java/com/cas/app/client/CasClientLauncher.java   (main → launches CasShell)
```

**Not created now:**
- `platform/cas-core-server` and `apps/cas-server-app`. They arrive with real code in WI-0010. Creating empty server modules now would be placeholders presented as structure (§7, AI-CODE-004).
- `modules/` and `tools/scaffold/`. These are later work.

## 3. File-by-file mapping

Moves use `git mv` so history follows the files.

| Today | Target | Change beyond the move |
|---|---|---|
| `cas-desktop/mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` | repo root | None. Pinned Maven 3.9.16 and its SHA-256 unchanged; executable bit kept |
| `cas-desktop/pom.xml` | split into root `pom.xml` + three module poms | See §4 |
| `com/cas/CasApp.java` | `cas-core-client` `com.cas.core.client.shell.CasShell` | Renamed. Loads the FXML from its new path. Error handler, theme and window behaviour unchanged |
| (new) | `cas-client-app` `com.cas.app.client.CasClientLauncher` | Holds `main()` only, which calls `Application.launch(CasShell.class, args)`. A launcher that doesn't extend `Application` also avoids JavaFX's "runtime components are missing" error when run from the classpath |
| `com/cas/model/Account.java` | `cas-core-contract` `com.cas.core.contract.gl.Account` | **Split**: the contract jar must not depend on JavaFX, so `sampleAccounts()` (it returns an `ObservableList`) moves out. The Javadoc no longer says it's loaded by an `AccountRepository` on the client (ADR-0002) |
| `Account.sampleAccounts()` | `cas-core-client` `...gl.journalentry.SampleAccounts` | Labelled **demo data, removed when the chart-of-accounts API exists (WI-0014)** |
| `com/cas/model/JournalEntryLine.java` | `cas-core-client` `...gl.journalentry.JournalEntryLine` | Package only. JavaFX properties are a client concern |
| `com/cas/controller/JournalEntryController.java` | `cas-core-client` `...gl.journalentry.JournalEntryController` | Package and imports; the **post stub fix** (§5 D1) |
| `com/cas/view/JournalEntryView.fxml` | `cas-core-client` `com/cas/core/client/gl/journalentry/` | `fx:controller` updated; stylesheet path updated; **adds `<?import javafx.scene.layout.GridPane?>`** (ISS-013) |
| `com/cas/css/cas-theme.css` | `cas-core-client` `com/cas/core/client/theme/` | None |
| `cas-desktop/target/` (untracked build output) | deleted | Not in git |

## 4. Build configuration
**Root `pom.xml` (`com.cas:cas-parent`, packaging `pom`).**
- **Build order:** contract → client → app.
- **Versions in one place:**
  - JavaFX 21.0.4, AtlantaFX 2.1.0, ControlsFX 11.2.1, JUnit 5.10.2;
  - javafx-maven-plugin 0.0.8, Surefire 3.2.5.
- **Plugins applied to every module:** toolchains (JDK 21), Spotless (google-java-format 1.19.2, check at `verify`), JaCoCo (agent + report).
- The JaCoCo **check** rule stays as it is today (50% bundle) in this change. Aligning it to NT-03 (80% on service packages) belongs with the first server service (WI-0010/0011), because the client has no service packages. ISS-005 keeps tracking it.
- **Version:** the project version stays `1.0.0-SNAPSHOT` (no release exists; changing it isn't this item's scope).

**Module poms.**

| Module | Depends on | Notes |
|---|---|---|
| `cas-core-contract` | nothing | Plain jar |
| `cas-core-client` | `cas-core-contract`, JavaFX controls + fxml, AtlantaFX, ControlsFX | The H2 test dependency is **dropped**: the client never touches a database (ADR-0002). H2 returns in the server modules |
| `cas-client-app` | `cas-core-client` | javafx-maven-plugin configured here, with `mainClass` = `CasClientLauncher` |

The pom's vague TODO block (PostgreSQL, Flyway, Jasper, TestFX) is replaced by a one-line pointer to the work items that add them (§17: no vague TODOs). PostgreSQL and Flyway go to the server modules in WI-0010; TestFX goes to the client with the first UI test.

## 5. Decisions inside the plan (confirming the plan confirms these)

| ID | Decision | Recommendation and reason |
|---|---|---|
| D1 | The Post button's stub says *"Entry … posted (stub - wire to PostingService)"* and clears the form, but nothing is saved | **Change the message** to: *"Posting is not available yet: the server's posting service arrives in WI-0016. Nothing was saved."* Keep the form filled, and the confirmation dialog shown. A message saying "posted" when nothing was posted is a success-shaped output (AI-CODE-004) |
| D2 | The client keeps its live "Balanced / Out of balance" indicator | **Keep it as display help only.** The server re-validates in WI-0016 (REQ-GL-003), so the client's check is a convenience, not the control (ADR-0002). A code comment says so |
| D3 | Package names | `com.cas.core.contract.*`, `com.cas.core.client.*`, `com.cas.app.client.*`, following `REPO-MAP.md` §7 (`com.cas.core.client.gl.journalentry`) |
| D4 | Controller size (≈260 lines, NT-02 review trigger) | **Not in this change.** Extracting a ViewModel is a behaviour-level refactor; it fits the first real screen work. Recorded as a review finding, not fixed here |
| D5 | Skills that still say `cas-desktop` (5 SKILL.md files: current-state notes and example paths) | **Update those lines** to the new paths. Descriptions (the trigger text) are left unchanged, so the trigger evals stay valid. The verbatim `references/` folders are never edited |

## 6. Documents updated in the same change (3.28 #5)
- **`CLAUDE.md`:** the build line becomes `./mvnw <goals>` from the repo root; the layout notes are updated.
- **`docs/DEVELOPER-SETUP.md`:** first-build commands, expected results and the run command are updated.
- **`docs/project-profile.md`:**
  - §7: gate commands and new results;
  - §12: ISS-012 and ISS-013 closed with evidence; ISS-005 updated (format fixed; the rest remains).
- **`JavaFX Project Structure Template.md`:** §1's tree is replaced by a pointer to `REPO-MAP.md`. The naming and layering conventions stay.
- **`REPO-MAP.md` §7:** marked done, with the commit.
- **`docs/continuity/work-items.md`:** WI-0003's status and evidence.
- **Unchanged:** historical records (checkpoints, PROP-0001 approval records, evidence logs). They describe the past and stay as written.

## 7. Execution order (each step a local commit; nothing pushed)
1. **Move and restructure.**
   - `git mv` the wrapper and sources.
   - Create the root and module poms; delete `cas-desktop/pom.xml` and the then-empty `cas-desktop/`.
   - Apply the package and path edits, D1 and D2, and the GridPane import.
   - Gate: `./mvnw -v` reports Java 21, and `./mvnw compile` passes.
2. **Format.** Run `./mvnw spotless:apply`, then `./mvnw spotless:check compile`, which must PASS. Kept separate from step 1 so the move diff stays readable.
3. **Run the app.**
   - Run `./mvnw install -DskipTests`, then `./mvnw -pl apps/cas-client-app javafx:run`. This exact command sequence is a **prediction**, to be confirmed when run.
   - Observe that the Journal Entry screen opens, a line can be added, and the totals update.
   - Evidence: a screenshot saved under `docs/evidence/WI-0003/`, plus a short note. If I can't capture it on this machine, I'll ask you to run the command and confirm what you see.
4. **Documents.** Make the §6 updates and the D5 skill-line updates.
5. **Close out.**
   - Run `./mvnw test` (expected NOT_RUN: no tests yet) and `./mvnw verify`, and report the actual results.
   - Append a checkpoint and set WI-0003 to DONE only if every acceptance criterion has evidence.

## 8. Acceptance criteria (from APR-0008) and how each is shown

| # | Criterion | Evidence |
|---|---|---|
| 1 | `./mvnw spotless:check compile` PASS from the repo root | Command output in the checkpoint and profile §7 |
| 2 | `javafx:run` shows the Journal Entry screen | Screenshot + note in `docs/evidence/WI-0003/` |
| 3 | No file left in the old layout | `git ls-files cas-desktop` is empty; `cas-desktop/` no longer exists |
| 4 | `DEVELOPER-SETUP.md` and `CLAUDE.md` build lines updated in the same change | The diff |

## 9. Risks and rollback
- **Risks (low, tier 2).** Nothing is deployed and there's no data, so the risk is a broken local build. Possible causes:
  - multi-module plugin inheritance mistakes;
  - the javafx-maven-plugin not resolving from a reactor sub-module.

  Each step has a gate. A failed gate stops the work and is reported with its output; it isn't worked around.
- **Rollback.** Every step is a local commit on `main`, so `git revert` undoes any step. Nothing is pushed, and `legacy/` isn't touched.
- **Out of scope.** Server code, new screens, tests beyond what exists, the ViewModel extraction (D4), the JaCoCo rule change, the TestFX and ArchUnit dependencies.
