---
name: cas-release-cicd
description: Build, CI/CD, release and deployment discipline for this CAS project (Java 21, Maven, JavaFX jpackage installers, Quarkus server, Flyway). Use whenever the task involves Git branching or commit conventions, pull requests, branch protection, SemVer tags and the bir-accredited tag, hotfix-from-tag flow, GitHub Actions workflows, Checkstyle/SpotBugs, JaCoCo gates, Maven Wrapper, pom dependency management, Maven Enforcer, dependency upgrades or version conflicts, the stack compatibility matrix, SBOM, Authenticode-signed installers, Docker/compose, staging, Flyway migrations in the pipeline, backups and rollback/backout, the terminal updater, fleet version registry, rollout calendar, branch-by-branch rollouts, release notes, or dev environment setup (JDK, IDE, Scene Builder). Trigger even for a quick question about mvn, git tags or deploying.
---

# Release, CI/CD & Build Engineering

This skill covers the path from a developer's blank PC to a signed, accredited build running on every server and branch terminal. BIR accreditation pins a whole configuration, so the stance is **version truth**: the tagged commit, the CI-built artifact, the accredited copy and the deployed binary must be provably the same thing. Releases are typed ceremonies with gates, rollouts are state machines with evidence, and every rule has a mechanism that refuses when the rule is broken.

## Core rules

1. **`main` is always releasable and protected.** No direct pushes. PRs require green CI (build, unit tests, JaCoCo gate, contract tests). Changes touching posting, VAT or withholding also need accountant/CPA review. Configure this the day the repo exists, because process that depends on memory fails the day someone is tired. (3.9 Git #2, #4, #9)
2. **Small, Conventional Commits** (`feat:`, `fix:`, `test:`). Reference the ticket and, for money changes, the rule-table row touched. The log doubles as an audit trail. (3.9 Git #3, #7)
3. **Shared history is reverted, never rewritten.** No `git push --force` on shared branches. Hunt shipped bugs with `git bisect` driven by the golden tests, so the bisect is evidence. (3.9 Git #7)
4. **SemVer carries compliance meaning.** MAJOR is a breaking change to books/reports (re-accreditation likely). MINOR is an additive module/feature (plug-in). PATCH is a fix that doesn't alter output formats. The accredited revision is tagged, e.g. `v1.0.0-bir-accredited`, and the `*-bir-accredited` namespace is reserved for configurations the accreditation covers. (3.9 Git #6, 3.89 #3)
5. **Hotfixes ship from the accreditation tag, never from `main`.** Branch `hotfix/v1.0.1` from the tag, fix narrowly, re-run `mvn verify`, tag the PATCH, then merge back to `main`. `main` may already hold unreleased module code the BIR never accredited. (3.9 Git #8)
6. **Every build follows the same pipeline:** build → unit tests → JaCoCo gate → package. A red build means no merge. Static analysis (Checkstyle/SpotBugs/PMD) catches hazards like `double` where `BigDecimal` belongs. (3.9 CI #1, #3)
7. **The accredited copy equals the deployed binary.** Tag the commit, build in CI, sign the jpackage installers with Authenticode, publish checksums, keep artifacts per tag, and record provenance (source revision ↔ artifact). Each release produces an SBOM (CycloneDX/SPDX). (3.9 CI #4, 3.12 #6, 3.87 #1, #3)
8. **Only the pipeline applies Flyway migrations**, with an explicit, recorded approval step. Nobody runs them by hand on a live DB. Staging comes first (real-engine parity), then production. (3.9 CI #5, 3.12 #7, 3.87 #6)
9. **Secrets live only in CI secret stores and runtime injection.** Never in Git or images (no DB passwords, JWT keys or local H2 data files). Rotate DB credentials and signing keys. (3.9, 3.12 #4)
10. **Builds are reproducible.** Commit the Maven Wrapper (`mvnw`), pin JDK 21 LTS, Maven and Quarkus LTS. Enforce formatting in the build (Spotless + google-java-format). Environment differences live only in config profiles: dev on H2, staging on the production engine. Money rules are never tested only on dev. (3.11 #1, #5, #6, #11)
11. **Releases are typed (3.86 #1).** Each type names its gate set, rollout shape, backout plan and communication list:

    | Type | What it is | Rollout |
    |---|---|---|
    | PATCH | Hotfix from the tag | Fleet-fast: before the next business day |
    | MINOR | Module plug-in | Branch by branch; flag-on follows the rollout, never precedes it |
    | MAJOR | Breaking change to books | Only after re-accreditation |

12. **Deployment happens at two altitudes.** The server (Quarkus container/JVM artifact) and the branch terminals (jpackage + SQLite store) move together under version coherence. A server upgraded while its terminals were not is a configuration nobody accredited. (3.86 #2)
13. **Rollouts happen in windows.** Avoid month-end close, peak season and payday peaks. Each branch rollout is a dated event with an owner and a checklist. A rollout outside its window is refused. (3.86 #3, 3.89 #1)
14. **The updater is pull-based and fail-closed.** It works only in the maintenance window and never mid-shift. It verifies checksum and signature before install, starts with a canary terminal per branch, logs every decision as an audit event with a correlation ID, and reports its version to the fleet registry. A USB-carried installer with checksum check is the documented fallback for truly offline branches. (3.86 #4, 3.87 #4, 3.89 #4)
15. **Backout is decided before deployment.** Flyway does not down-migrate. The backout is either forward-fix (a corrective PATCH) or restore-from-backup (a tested restore with the RPO named). Keep the previous installer per tag. Re-rolling after a backout is a new release, never a re-run. (3.86 #6, 3.89 #7)
16. **The rollout gate refuses with named reasons.** It requires checks green at the tag, the staging soak passed, the target state computed, the backout runbook present and the window scheduled. Example: "cannot roll out: soak incomplete, backout plan missing for MINOR." No "just this once." (3.89 #2)
17. **The stack is a declared, gated configuration.** A compatibility matrix row per component (JDK, Quarkus BOM, JavaFX, Maven plugins, JDBC drivers, Flyway, JasperReports, TestFX/JUnit, scanners) records version, floor, ceiling, "verified on vX.Y, date, by" evidence and source. Maven Enforcer gates the build. The app checks its JDK at boot and refuses loudly. A stack change is evaluated as a compliance-relevant change. (3.92 #1-#5)
18. **The release train comes before the first module.** Signing certs, staging, updater, fleet registry and runbooks exist before any module plugs in. The skeleton's own first release exercises the whole train. (3.87 #8, #9)

## How to apply

### Setting up or fixing the dev environment (3.11)
Follow the README checklist: JDK 21 + `JAVA_HOME` → `mvn -v` (or `./mvnw -v`) → `mvn javafx:run`. A new developer should reach a running app in under an hour. Read build output top-down for the first failing phase (`clean → compile → test → package → verify → install`). Use `mvn dependency:tree` for conflicts and the right scopes (`compile` vs `test`). When cas-desktop splits into `cas-client` / `cas-server` / `cas-shared`, manage inter-module order in a parent pom. Configure Scene Builder for FXML.

### Writing or editing the pom
Add Enforcer to the parent pom at skeleton era (3.92 #3):

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-enforcer-plugin</artifactId>
  <executions><execution><id>enforce</id><goals><goal>enforce</goal></goals>
    <configuration><rules>
      <requireJavaVersion><version>[21,)</version></requireJavaVersion>
      <dependencyConvergence/>
      <requireUpperBoundDeps/>
      <!-- bannedDependencies: matrix floors / known-broken versions -->
    </rules></configuration>
  </execution></executions>
</plugin>
```

Take the plugin version, and the exact JDK range, from the stack matrix rather than guessing. Move Quarkus through its platform BOM, so one migration point covers the whole family.

### Upgrading a dependency (3.92 #4, #6, #7)
1. Read the release notes and run a binary-compatibility check (japicmp/revapi class).
2. On an upgrade branch, run the full suite, golden tests, visual regression and the engine parity matrix.
3. Re-verify engine-sensitive facts against the actual driver/engine versions: SQLite WAL/pragma behavior, MySQL CHECK enforcement at 8.0.16 or later, H2 timeout semantics.
4. Update the matrix row's version, verified-at line and history.
5. Turn any surprise into a permanent test or gate.
6. Schedule outside accreditation freeze windows, and record the amendment-vs-re-accreditation assessment in the PR.

Never use blind `versions:update`. Review the `versions:display-dependency-updates` report on a cadence, and don't freeze forever either.

### Writing the CI workflow (GitHub Actions)
- **Per push/PR:** `mvn verify` with tests, JaCoCo gate, Checkstyle/SpotBugs (plus security analyzers per cas-security-observability), Spotless check and Enforcer.
- **Dependency scanning:** OWASP dependency-check or Dependabot.
- **Release job (3.87 #1):** tag → build → unit/contract/golden gates → jpackage → Authenticode sign → checksums → SBOM → staging deploy → retained artifacts with provenance → auto-assembled release note (3.89 #3).
- **The release note covers:** menu diffs, load-report diffs, migration list and config-table changes. It is generated, not hand-written.
- **Migration gate (3.87 #6):** pipeline-only Flyway with approval, the empty-DB rebuild test at release candidacy, and per-engine migration sets checked against the parity matrix. After deploy, diff the deployed schema against the rendered schema (3.89 #5). A half-applied migration must stop loudly and run the pre-agreed backout.

### Server operations (3.12)
- Package the Quarkus fast-jar as a container. Provide `docker-compose.yml` for app + production-engine DB parity.
- Serve behind Nginx/Caddy with Let's Encrypt TLS, 443 inbound only.
- Script the environment in versioned files. The only manual steps are secret injection and migration approval.
- Run automated backups with tested restores (RPO/RTO from 1.10).
- Wire `/q/health` to an uptime monitor. Treat an expired certificate as downtime.
- Watch capacity: CPU, disk and DB growth.

### Planning and executing a rollout (3.86-3.88)
- **Pick the release type.** Instantiate the checklist variant (pre-flight with all module lenses green → migration window → install → smoke → post-verification → training/comms) and confirm the backout runbook exists.
- **State machine:** built → staged → soaking → rolling → verified → closed.
- **Staging** runs on the real engine with a year of realistic volume and JFR evidence (3.87 #2).
- **Per branch:**
  1. Pre-flight.
  2. Migration window.
  3. Update terminals one lane at a time. Mixed versions last minutes, not days.
  4. Smoke test per terminal.
  5. Owner sign-off.
  6. Soak for N days.
  7. Trial-balance tie-out: books after equal books before.
  8. Move to the next branch.
- **Terminals:** an offline terminal is refused until it syncs. Check SQLite store and payload-schema compatibility before upgrading.
- **Communication:**
  - branch managers: their window
  - owner: progress and rollback posture
  - CPA: money-relevant releases
  - BIR contact: accredited-version changes
  - helpdesk: briefed before each branch
- **Evidence pack per rollout:** checklist verdicts, smoke results, soak metrics and tie-out, filed against the tag (3.88 #9).

### Verifying delivery (3.90)
- **Universe:** release tag × node (server, branch, terminal), born when the rollout is scheduled.
- **Five checks:**
  - (a) version coherence
  - (b) migration integrity
  - (c) smoke conformance
  - (d) evidence completeness
  - (e) fleet convergence
- **Per-terminal depth check:** updater-reported version ↔ SQLite store schema ↔ accepted payload schema.
- **Verdicts:** verified / verified-with-registered-deviation / unverified / planned. **Unverified blocks release close.**
- **Daily reconciliation:** an off-target terminal past its window becomes a finding with an owner (3.89 #6).
- **Post-upgrade:** re-run the brownout E2E before the terminal returns to service (3.90 #7).

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 3; Tier 4 for the accredited release.
- **Baseline rules that bite hardest here:** §10 (gates), §15 (reproducibility, pinning), §33 (go/no-go record), §30 (emergency changes), AI-CODE-014/017.
- **Note:** Release states map to the §5 release dimension (profile §9); ready-for-approval is not approval.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.05-quality-and-deployment-skills.md` | Short list: testing incl. UAT with accountants, VCS, user manuals, support | Scoping QA/deployment responsibilities |
| `references/3.09-git-and-ci-cd-pipeline-skills.md` | Git branching, commits, PR rule, SemVer + accredited tag, history hygiene, hotfix-from-tag, branch protection, CI pipeline, signing, Flyway in pipeline, rollback | Any Git/CI/tagging/hotfix work |
| `references/3.11-development-environment-and-project-build-skills.md` | JDK 21, Maven + wrapper, lifecycle, dependency tree, IDE, Scene Builder, Spotless, multi-module, H2 dev profile, onboarding README | Setting up builds, poms, onboarding docs |
| `references/3.12-devops-and-deployment-operations-skills.md` | Docker/compose, TLS hosting, light IaC, secrets, health/metrics, DevSecOps + SBOM, backups, incidents, capacity | Server deployment, ops scripts, backups |
| `references/3.86-release-and-deployment-specification-and-design-skills.md` | Release-type table, two-altitude topology, rollout calendar, distribution/updater ADR, fleet registry, backout design, checklist, comms, deployment footprint | Designing release process or a module's deployment footprint |
| `references/3.87-release-and-deployment-creation-skills.md` | CI release workflow, staging rig, signed installers, updater, fleet registry build, migration gate, runbook library, bootstrap order, acceptance | Building the release train components |
| `references/3.88-release-and-deployment-loading-and-usage-skills.md` | Rollout state machine, per-branch procedure, terminal upgrade realities, mixed state, soak and tie-out, hotfix and plug-in deployment, evidence | Executing or scripting a rollout |
| `references/3.89-release-and-deployment-implementation-mechanics.md` | Enforcement map, rollout gate, tag mechanics + note generator, updater mechanics, migration verification, fleet reconciliation, backout, release metrics | Implementing gates, updater, reconciliation jobs |
| `references/3.90-release-and-deployment-coverage-verification-skills.md` | Release x node universe, five checks, terminal depth check, verdicts, delivery matrix, sweeps, post-upgrade brownout E2E, BIR tie-in | Verifying a release reached the fleet; audit evidence |
| `references/3.92-dependency-and-technology-compatibility-implementation-skill.md` | Stack compatibility matrix, stack declaration, Enforcer, upgrade craft, floors/ceilings, driver/engine verification, compatibility regression | Adding/upgrading dependencies, pom governance |

## Related skills
- **cas-testing-tdd**: JaCoCo gate, golden tests, engine-real/Testcontainers suites used as release gates.
- **cas-database-data**: Flyway authorship, dual-engine DDL, parity matrix, schema render/diff.
- **cas-security-observability**: security analyzers in CI, secrets/crypto, logging/metrics, debugging via bisect.
- **cas-offline-sync-pos**: terminal sync windows, payload version coherence, brownout E2E.
- **cas-module-plugins-variants**: MINOR plug-in ceremony, flag-on, module version coherence and manifests.
- **cas-ph-tax-bir-compliance**: accreditation version trail, amendment vs. re-accreditation.
- **cas-backend-architecture**: Quarkus config profiles, ADRs, repo structure.
- **cas-project-governance**: code review program, engineering workflow, starter pack, drift sweeps.

> Regulatory note: what counts as an amendment vs. a re-accreditation, and what the BIR expects for accredited-version changes, must be verified against current BIR publications (5.1/5.15). Carry those mappings as effective-dated, source-cited data, not assumptions baked into scripts.
