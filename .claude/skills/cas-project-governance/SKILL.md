---
name: cas-project-governance
description: Governance and router skill for this Computerized Accounting System (CAS) project. Use it first when unsure which CAS skill applies, and whenever the task touches how the project itself is run - risk register, code review and PR templates, typed review checklists, CODEOWNERS, CPA review lane, engineering workflows (story/defect state machines, board config, required checks), module documentation packs and READMEs, the standards register and deviations, reviewing LLM-generated or other-team code (cross-producer cohesion, provenance, prompt dossiers, duplicate detection), Scrum and sprints, technical writing, helpdesk, skills radar and skill-gap register, process owners and the SME network, multi-team coordination, gap checking and coverage burn-downs, templates and scaffolds, skill orchestration and intake, role matrix, roadmap, self-assessment, or the framework changelog.
---

# CAS Project Governance (and skill router)

This skill covers how the CAS project governs *itself*: the registers, gates, workflows, reviews, and documentation discipline that keep a multi-business accounting system coherent across developers, teams, and LLM-generated code. Its stance is the framework's own: the project's processes deserve the same rigor as the client's - explicit state machines, every guard mapped to a mechanism that actually blocks, every register CI-validated, and anything that cannot name the failure it catches gets cut. It is also the **router**: start here when you do not know which CAS skill answers a question.

## Which skill for which question

Read only the skill(s) the question routes to. When a question routes to several, follow them in the order listed.

| Question / task | Skill |
|---|---|
| Posting a journal entry, double-entry rules, chart of accounts, trial balance, period-end close, treasury, fixed assets, budgets, PFRS, effective-dated rule tables, "the system is the accountant" | `cas-posting-engine-accounting` |
| BIR CAS accreditation, books of accounts, VAT / percentage tax / withholding / DST, 2551Q-style forms, e-invoicing, payroll statutory (SSS, PhilHealth, Pag-IBIG), data privacy, retention, ISO/PCI, systems audit, compliance/control registers, CAS/POS machine compliance | `cas-ph-tax-bir-compliance` |
| How a motorcycle / phone / appliance sale, logistics transfer, campaign, hotel folio, commissary production, payroll run, branch day, procurement, internal audit or cutover actually works | `cas-industry-domains` |
| Requirements, BRD/SRS, feasibility, standards and deep research, source maps, terminology, workflow state machines, CRUDE mapping, module relationships and inventory, process cohesion/coverage/completion | `cas-business-analysis` |
| JavaFX/FXML screens, UX, UI design system, `cas-theme.css`, reports (JasperReports) and BIR-format layouts, TestFX, navigation shell and menus, in-app help | `cas-javafx-ui-reports` |
| Core Java/Quarkus services, REST/OpenAPI, architecture and ADRs, performance, craftsmanship, legacy code, config-driven parameters, repo structure, module cohesion, contracts, architecture declarations | `cas-backend-architecture` |
| SQL, DDL authorship, Flyway migrations, schema assembly, PostgreSQL/MySQL/H2/SQLite parity, connections and transactions, engine adapters, BI, MDM, KPI dashboards, data dictionary | `cas-database-data` |
| Unit/instrumentation tests, JaCoCo coverage, TDD, test builders and seed packs, test scenario design | `cas-testing-tdd` |
| Enterprise audit trail (EATM), `AuditEventWriter`, audit coverage; identity, roles, permissions, SoD, sessions | `cas-audit-trail-iam` |
| Incremental module delivery, plug-in gate, module families and per-industry variants, submodule evolution, shared-code promotion, availability/activation, multi-claimant placement, plug manifests and loader | `cas-module-plugins-variants` |
| Branch networking, POS peripherals, offline sync queue, conflicts, gap-free numbering across offline/online | `cas-offline-sync-pos` |
| Quality and deployment, Git and CI/CD, dev environment and Maven build, DevOps, release types and rollouts, fleet versions, dependency compatibility | `cas-release-cicd` |
| Security, pentesting, systematic debugging, logging and observability, secure development standards (ASVS, SSDF) | `cas-security-observability` |
| Risk, review program, engineering workflows, doc packs, standards register, cross-producer/LLM code cohesion, Scrum, writing, helpdesk, skills radar, owners, multi-team, gap checks, tooling factory, skill orchestration/intake, role matrix, roadmap, self-assessment, changelog | `cas-project-governance` (this skill) |

A question that routes to nothing is a coverage-gap finding: say so and record it rather than improvising an answer (6.10 #2).

## Core rules

**Framework and portability**
- Keep craft separate from application. Project specifics (the seven businesses, the Java/JavaFX/Quarkus/PostgreSQL stack, the PH jurisdiction) belong only in the labeled application layer, in decisions declared as choices with alternatives, or in examples that are instances, never definitions. Swap test: change the company, industries, and country - every core-skill statement must still hold. (0.00, 6.11 #4)
- The company has no in-house accountant: accounting rules are implemented in the system from government specifications, and an external CPA reviews on a scheduled basis. The BA and lead developer own accounting/compliance knowledge; it is not delegable. (0.00, 7.00)

**Risk (2.15)**
- Keep a risk register as data: description, category (people / compliance / technical / schedule / external / financial), likelihood, impact, computed exposure, owner, response, status. A realized risk graduates into a deviation with an owner. Why: a register is to incidents what traces are to requirements. (2.15 #1)
- Seed it at the first sprint - it is never empty at birth. This project's instances: CPA concentration, accreditation timing vs cutover, brownout loss and sync failure, provincial connectivity, hardware lead times vs the compatibility matrix, key-person dependency, scope creep across seven businesses, issuance changes mid-build. (2.15 #2)
- Score likelihood x impact using money exposure x custody x compliance; re-score on triggers, not feel. Responses are avoid/mitigate/transfer/accept per risk; "accept" is recorded with reason, signature, review date. Every high-exposure mitigation names the framework section that discharges it. Contingency triggers are written in daylight. Review monthly beside the existing ops review. Lifecycle: identified -> scored -> responding -> closed. (2.15 #3-#9)

**Code review (3.27)**
- Three depths: self-review always, peer PR review always, milestone/architecture review per module milestone. Never zero. (3.27 #1)
- Use typed checklists per change type: money rules (BigDecimal with `HALF_UP`, effective-dated config never literals, source citation, golden fixtures), UI/FXML (FXML-first, thin controller with no SQL or rules, `fx:id`/`handle<Action>` conventions), SQL/schema (additive migration, `DECIMAL(19,2)`, hot-path indexes, no logic in triggers), API (OpenAPI annotated, server-side DTO validation, idempotency/locking on posting endpoints). (3.27 #2)
- Reviewer assignment is a rule in CODEOWNERS: money-rule changes need a developer plus the external CPA; shared-core/contract changes need a reviewer from outside the authoring team. (3.27 #3)
- Read tests first, then the service layer, then the controller, then FXML - money bugs hide behind pretty screens. (3.27 #4)
- Findings: blocker (money error, data loss, security) before merge; major before the story closes; minor at author discretion. Every comment answered. Missing-scope findings go to the gap register. Money-rule findings are logged like audit evidence. (3.27 #5)
- Solo adaptation: mandatory recorded self-review, CPA on every money-rule PR, automated gates for the mechanical half, milestone reviews with the process owner. Static analysis (Spotless, linters) runs before human review. (3.27 #7)

**Engineering workflows (3.37, 3.38)**
- Every engineering process is a state machine with a transition table (state -> event -> guard -> next state -> who checks). If it cannot be written that way, it is a memory, not a process. (3.37 #1)
- Story states: backlog -> ready -> in-progress -> in-review -> in-test -> done. Ready = DoR (trace cited, rule source linked, acceptance criteria, scenario rows agreed with the owner); in-review = CI green + typed checklist; in-test = mapped scenarios executed; done = DoD, CPA-signed for money rules. (3.37 #3)
- Defect states: new -> triaged -> in-fix -> retest -> closed, with deferred and rejected as designed exits; money defects take the fast lane (CPA notified, fix + retest + golden regression in one PR, affected accredited-version check). (3.37 #7)
- Every guard names its enforcing mechanism: automation rule, required check, template field, CODEOWNERS, or human gate with checklist. A guard with no mechanism is a wish. Board columns equal register states exactly. Config lives in the repo, is changed by PR, and is CI-validated; when tool and register disagree, the tool is wrong. (3.38 #1, #2, #9)
- Metrics (cycle time, WIP, review latency, defect escape rate) are scripted extractions from tool history, never hand-kept. (3.38 #7)
- A gate nobody reads is theater: if you cannot name the failure a gate catches, cut it. (3.37 warning)

**Module documentation (3.41, 3.42)**
- Each module has a documentation pack registered as data: responsibility statement, architecture declaration + ADRs, contract, research dossier + rules catalog, glossary, module data-dictionary CSV, screen and report inventories, runbook, README, onboarding pages, help-topic set. Documented means every row present and current. (3.41 #1)
- Generate whatever can be generated (OpenAPI, dictionary, contract spec, report catalogue); hand-write only judgment text. Cross-reference, never copy: a fact in two places needs one edit path. (3.41 #2, #3)
- The doc changes in the same PR as the thing it documents; completeness is a DoD gate checked both ways (no orphan docs, no missing artifacts). (3.41 #4, #5)
- Machinery: one CI doc job with five stages (existence, placement, links, staleness, conformance/sync); a freshness dependency table pairing artifacts with docs; regeneration-diff failing hand-edits to generated files; scaffold placeholders count as failing rows. (3.42 #1-#7)

**Standards (3.43)**
- Every house standard is a register row: name, path, owner, scope, enforcement mechanism (mechanical / review-gated / sign-off / scaffold-borne), verification artifact, deviation linkage, last audited. "Custom and discipline" means it is a guideline. (3.43 #1, #2)
- Deviations everywhere use one shape: what differs, why, who approved (owner + CPA where money), re-examination date. Undocumented deviation = defect. Standard changes need an impact scan and are effective-dated. Prefer fewer enforced standards over many aspirational ones. (3.43 #5, #6, #9)

**Cross-producer and LLM-generated code (3.44, 3.45)**
- Review code against its declaration, responsibility statement, contract, and standards register - not its author. (3.44 #4)
- LLM-generated code is reviewed harder: hunt hallucinated behavior, speculative utilities, invented synonyms, and invented tax/PFRS interpretations. Money rules must cite rule-table rows and carry the CPA's confirmation regardless of author. No producer discount in either direction. (3.44 #5)
- One engine per shared problem: before writing a new utility or computation, ask "is there already one?"; sharing is only via promotion (rule of three, core ticket). Two VAT computations is a compliance incident waiting to happen. Consume the shared core via contract only, never copy it. (3.44 #3, #8)
- Vocabulary conforms to the word register; new terms enter only by register PR. Provenance (developer / team / tool+model+prompt-dossier) is recorded per PR. A generated-code finding updates the prompt dossier in the same PR as the fix. (3.44 #2, #6; 3.45 #2, #4, #8)
- Duplicate-scanner findings are triaged to copy / parallel evolution / coincidence / false positive. (3.45 #3)

**People and cadence (6.x)**
- Scrum: two-week sprints, sprint 1 a walking skeleton of the posting engine, reviews demo real transactions to the accountant and a branch manager, posting engine before payroll, mid-sprint changes go to the backlog. (6.1)
- Write for the audience (cashier card vs accountant manual vs admin runbook); an unclear document is a defect. (6.2)
- Every helpdesk issue is a ticket with severity and SLA; recurring fixes become KB articles; recurring tickets trigger a source fix. (6.3)
- Every module has one named process owner plus a deputy and a technical owner; posting, VAT and withholding are owned by the external CPA. Owners decide rules, priorities, UAT sign-off. (6.5)
- Skill gaps and coverage gaps share one repo register with a type field; critical gaps block DoD. Run milestone gap reviews, event-driven gap hunts, the silent-scope check, and a pre-DoD rehearsal. (6.4, 6.7)
- Multi-team: teams own whole modules, the shared core has one owning team, contract-first interfaces, short-lived branches with feature flags, same-day escalation. (6.6)
- Tooling factory: every Tooling line is an inventory row; templates and scripts are repo-versioned at `/templates` and `/scripts`, idempotent, CI-run on Windows + Linux; watch CRLF, path separators, the executable bit, case-sensitive FXML paths, UTF-8 without BOM. (6.8)
- Orchestration: a skill register, question router, lifecycle chains, cadence map, and one composed quarterly audit season. New skills enter through a proposal gate with an anti-inflation test and land fully wired in one PR via a wiring manifest; a CI validator and monthly drift sweep keep it honest; skills can be demoted or retired. (6.10, 6.11)

## How to apply

**Reviewing a PR (including your own or LLM-generated code)**
1. Identify the change type(s) and open the matching typed checklist (money / UI / SQL / API; security page for money paths is owned by `cas-security-observability`).
2. Read tests first: do they assert the requirement, and do money tests cite their rule source?
3. Check the code against the module's declaration, contract, and standards register; scan for duplicate engines, synonyms, speculative utilities, and literals where effective-dated config belongs.
4. Confirm docs paired with the touched artifacts changed in the same PR.
5. Classify each finding blocker / major / minor; route missing scope to the gap register; flag money-rule changes for the CPA lane.
6. Record provenance (producer field) and, for generated code, any dossier update.

**When you (Claude) generate code for this project** - you are an LLM producer under 3.44/3.45. Concretely:
- Never encode a tax, PFRS, or BIR rule from memory; read it from the effective-dated rule table and cite the row, or leave a pending-cpa marker and say so.
- Reuse existing engines and core classes; do not invent a module-local `Money`, result type, error envelope, or validator.
- Use the project's vocabulary (check the word register/glossary); do not introduce synonyms.
- Do not add utilities no requirement asked for.
- Update the paired documentation rows in the same change and state that the PR needs CPA review if money paths are touched.

**Designing or changing an engineering workflow**
1. Write the transition table (state, event, guard, role, side effects) in the workflow register.
2. For each guard, name its mechanism in the guard-to-enforcement map (template field, required check, automation, CODEOWNERS, human checklist).
3. Change board config, templates, labels, and required checks in the same PR; add a CI cross-check.
4. Name the failure each gate catches; drop gates that catch none.

**Adding a module (governance side)**
- Stamp the module from the scaffold so its doc-pack register, README, placeholders, and test tree are born together.
- Name the process owner, deputy, and technical owner; add CODEOWNERS entries.
- Add risk rows if the module introduces new exposures; add standards rows for any new artifact type at design time.
- Keep the three coverage burn-downs live (traces -> requirements -> tests; dossier -> fixtures) and run the pre-DoD rehearsal before the plug-in gate (gate mechanics: `cas-module-plugins-variants`).

**Adding a house standard or a new skill**
- Standard: register row with enforcement mechanism, verification artifact, checklist row citing the register, impact scan, effective date.
- Skill (framework section or `.claude/skills` entry): proposal with the anti-inflation test ("section, or paragraph in an existing one?"), then a wiring manifest covering TOC, matrix, roadmap, checklist, changelog, register, router, chains, cadence. Update this skill's router table when a skill's scope changes.

**Answering "where do I start?"** use the lifecycle chains (6.10 #3):
- Module chain: 2.1 -> 2.2 -> 2.7 -> 2.8 -> 2.9 -> 3.14 -> 3.39 -> 3.36 -> 3.33 -> 3.40 -> 3.41 -> 3.42 -> 3.43 -> 3.22 -> 3.46 -> 2.12 -> 2.13
- Family chain: 3.24 -> 3.49 -> 3.50 -> 3.51 -> 3.46
- Submodule chain: 2.14 -> 3.48 -> 3.47 -> 3.25 -> 2.12 -> 3.46 -> 2.13
- Compliance chain: 5.13 -> 5.12 -> 5.14 -> 2.3 -> 5.1
- Audit season order: 2.3 -> 3.43 -> 3.31 -> 3.47 -> 2.14 -> 3.51 -> 5.14
- Role entry maps: analyst 2.1 -> 2.2 -> 2.7 -> 2.8 -> 3.36; developer 3.40 -> 3.33 -> 3.34 -> 3.38 -> 3.42; process owner 6.5 -> 2.3 -> UAT -> help; auditor 5.10 -> 3.43 -> 2.3 -> conformance packs.

**First-sprint starter pack** (2.15, 3.38, 3.42, 3.43, 3.45, 6.8, 6.10, 6.11): PR template + typed checklists + CODEOWNERS, ADR and dossier templates, risk register (seeded), gap/debt registers, module registry, repo map, module scaffold, workflow register + guard map + board config + labels + required checks, doc-pack machinery, standards register, cross-producer scanner/provenance/dossier template, skill register and wiring validator. The journal-entry module in `cas-desktop` is the worked exemplar for doc pack, dialect, and chain walk.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Project level: Tier 4.
- **Baseline rules that bite hardest here:** §1–§5, §21 (report format), §22 (conformance suite), §28–§30, §35, §37.
- **Note:** This skill's registers are parts of the single continuity system in docs/project-profile.md §10, not parallel ledgers (§4.1).
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/0.00-framework-purpose-toc-interconnect.md` | Company profile, portability charter, full TOC (1.x-10), domain interconnect diagram | Locating any section number; checking portability; orienting on the seven businesses |
| `references/2.15-project-risk-management-skills.md` | Risk register, seed list, scoring, responses, contingency, monthly review | Creating/reviewing risks, gate sign-offs with open exposures |
| `references/3.27-code-review-program-and-review-craft-skills.md` | Layered review, typed checklists, reviewer rules, severity, SLAs, solo mode, metrics | Reviewing PRs, writing PR templates or CODEOWNERS |
| `references/3.37-engineering-workflow-design-skills.md` | Workflow inventory; story, planning, dev, test, defect flows; metrics | Designing or changing how work flows |
| `references/3.38-engineering-workflow-implementation-skills.md` | Guard-to-enforcement map, board, labels, templates, required checks, metric scripts, config-as-code | Configuring GitHub Projects/Issues, branch protection, templates |
| `references/3.41-module-and-submodule-documentation-skills.md` | Doc pack, generated-not-written, cross-reference, freshness, README, audience faces | Writing or auditing module docs/READMEs |
| `references/3.42-module-documentation-implementation-skills.md` | Five-stage doc job, register schema, freshness tracker, link validator, export assembly | Building doc CI checks or export scripts |
| `references/3.43-standards-implementation-and-conformance-skills.md` | Standards register, enforcement mechanisms, deviations, audits, status board | Adding/changing a house standard, conformance audits |
| `references/3.44-cross-producer-cohesion-and-consistency-skills.md` | Dialect test, vocabulary, duplicate logic, LLM-code review craft, provenance, seam traces | Reviewing other-team or LLM-generated code |
| `references/3.45-cross-producer-cohesion-implementation-skills.md` | Conformance scoring, provenance capture, duplicate scanner triage, pattern rules, prompt-dossier loop | Building cohesion tooling, ArchUnit/CPD config |
| `references/6.00-soft-skills.md` | Soft-skills table | Stakeholder communication, ethics framing |
| `references/6.01-scrum-master-and-agile-facilitation-skills.md` | Scrum, sprints, backlog, DoR/DoD, metrics | Sprint planning, backlog ordering |
| `references/6.02-technical-writing-training-and-knowledge-management.md` | Audience-first writing, SOPs, training dataset | Manuals, SOPs, training material |
| `references/6.03-it-helpdesk-and-support-craft.md` | Tickets, SLAs, KB, escalation, "copy support info" | Support process or support features |
| `references/6.04-domain-knowledge-monitoring-and-skill-creation.md` | Skills radar, skill-gap register, skill-creation format | A knowledge gap surfaces; drafting a new skill |
| `references/6.05-module-process-ownership-and-the-sme-network.md` | Process owners, ownership map, UAT and go-live ownership | Who decides a rule; sign-offs |
| `references/6.06-multi-team-development-and-coordination-skills.md` | Team partitioning, contract-first, trunk-based, escalation | Parallel teams or shared-core changes |
| `references/6.07-in-flight-gap-checking-and-coverage-review-skills.md` | Burn-downs, milestone gap reviews, event-driven hunts, silent scope, pre-DoD rehearsal | Checking a module for holes before DoD |
| `references/6.08-internal-tooling-and-template-factory-skills.md` | Tooling inventory, templates, scripts, scaffolds, starter pack, OS matrix, portability traps | Writing templates, scripts, or scaffolds |
| `references/6.10-skill-orchestration-skills.md` | Skill register, router, chains, rhythm, audit season, entry maps | Routing questions; planning cadences or audits |
| `references/6.11-skill-intake-and-wiring-enforcement-skills.md` | Proposal gate, wiring manifest, validator, drift sweep, demotion | Adding, changing, or retiring a skill |
| `references/7.00-skills-matrix-by-project-role.md` | Role x skill matrix | Deciding who needs which skill; staffing |
| `references/8.00-suggested-learning-roadmap.md` | Four-phase ~30-week plan with section-by-section deliverables | Sequencing work; what ships in which phase |
| `references/9.00-quick-self-assessment-checklist.md` | Per-section readiness checklist | Self-checking a module or a person's readiness; DoD sanity check |
| `references/10.00-document-changelog-and-version-history.md` | Framework version history (~189KB, append-only) | Only to find when a section changed; read the last rows, never the whole file |

## Related skills

All 14 are listed in the router table above. Most adjacent to this one:
- `cas-business-analysis` - process/workflow design (2.7), registers, BRD/SRS (2.16) that this skill's gates consume.
- `cas-backend-architecture` - architecture declarations, contracts, repo map (3.28), cohesion (3.31) that reviews measure against.
- `cas-release-cicd` - Git/CI pipeline (3.9) where required checks and doc jobs run.
- `cas-testing-tdd` - scenarios and TDD behind the in-test and DoD gates.
- `cas-module-plugins-variants` - the plug-in gate (3.22) and shared-code promotion (3.26).
- `cas-ph-tax-bir-compliance` - CPA confirmation loop (5.12) and accreditation pack the docs and standards feed.

## Regulatory note

Where governance artifacts touch PH law (accreditation timing, CPA sign-offs, privacy for remote assist, BIR documentation), the rates, forms, thresholds and procedures themselves live in `cas-ph-tax-bir-compliance` and must be verified against the current BIR/agency publication and carried as effective-dated, source-cited data - never restated from memory here.
