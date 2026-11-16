---
name: cas-business-analysis
description: Business analysis craft for this CAS project - requirements discovery (transaction tracing, document archaeology, business rules catalog), BRD/SRS with REQ-module-nnn IDs and feasibility, domain standards research (USALI, PFRS for SMEs, principal formats), conformance and deviation registers, deep research notes with source credibility grading, the topic-to-source map, terminology/word register and action-verb palette (Save/Post/Cancel/Void/Remove), workflow state machines and transition tables, CRUDE state-by-data matrices, module/submodule relationship maps, module registry and lifecycle states, process cohesion, process-submodule maps, process completion gates, and submodule-set derivation. Use when writing specs, user stories, acceptance criteria, state tables, glossaries, UI message text, research on PH rules, module inventories, or reviewing whether a process or module is complete.
---

# CAS Business Analysis

This skill turns what owners, branch staff and the external CPA need into things developers can build and auditors can check. Because the project has no in-house accountant, requirements are excavated from real transactions, documents and people, not handed over clean. The stance throughout: every analysis result is a versioned, ID'd, traceable artifact in the repo (catalog, register, matrix, map), derived from evidence rather than authored from memory, and money-touching conclusions route through the external CPA.

## Core rules

**Discovery and requirements**
- Discover modules by tracing one real transaction per business line end to end, first document to GL posting; modules and build order come from traced transactions, not org charts (2.1 #1, 2.1 design).
- Every document is a requirement in disguise: fields are data, signatures are approvals, copies are distribution (2.1 #3).
- Requirements come from the as-is -> to-be delta, not stakeholder wish lists; state the need beneath the want (2.1 #6, #7).
- Business rules live in one catalog, each with source, owner and a testable statement; versioned in the repo and feeding effective-dated rule tables and worked-example tests (2.1 #8).
- Requirements are testable, unambiguous, one per statement; no "fast" or "user-friendly" without a number; INVEST stories with acceptance criteria (2.1 #9, 2.16 #4).
- Prioritize with MoSCoW plus dependency order (posting engine before payroll); regulatory and go-live dates are non-negotiable (2.1 #10).
- Traceability from day one: requirement -> design -> code -> tests -> UAT. It doubles as BIR accreditation and systems-audit evidence (2.1 #11).

**Documents and feasibility**
- Two documents: BRD (business needs, owner-signed) and SRS (functional + non-functional). Every SRS requirement traces to a BRD need, every BRD need to a traced transaction (2.16 #1).
- Requirement IDs follow `REQ-<module>-<nnn>`, with MoSCoW priority and status; the scheme is chosen once because everything downstream inherits it (2.16 #3, design).
- NFRs carry IDs and measurable targets (e.g. "POS checkout < 1 s at year-end volume"); check presence of each NFR class: performance, security, availability/offline, usability, maintainability, compliance (2.16 #4, #5).
- Feasibility walks four lenses in order (technical, economic, operational, schedule) and records the verdict with reasons (2.16 #2).
- Sign-offs: owner signs BRD, CPA signs money requirements row by row, QA signs testability; a changed requirement re-signs. Changes go through a PR with impact analysis (2.16 #6, #8).
- A requirement with no scenario and no test is flagged; CI checks every requirement has at least one scenario or a recorded waiver (2.16 #7, tooling).

**Standards, research and sources**
- Research order: regulator requirements -> industry-standard practice -> company habit (change only with reason) (2.2 #7).
- Triangulate three source classes (regulators, industry bodies, practitioner literature); a single-source "standard" is a hypothesis marked with a warning flag until the CPA confirms (2.2 #2).
- Each module spec opens with a "Domain standards" section citing sources; findings live in a per-module research dossier (2.2 #8, design).
- Adopted standards become testable acceptance criteria and golden conformance fixtures; untestable means not adopted (2.3 #1, #2).
- Deviations from the standard are documented (what, why, who approved, re-examine date); an undocumented deviation is a defect (2.3 #4).
- GL-to-standard mappings (account -> USALI line, account -> VAT/2550Q field) are effective-dated configuration (2.3 #6, design).
- Deep research is framed around a decision, planned with timeboxed sub-questions, breadth first then depth, and ends in a written note with the executive answer up front (2.4 #1-#5, #7).
- Credibility grade: primary regulation > association standard > practitioner literature > vendor documentation > forum anecdote. Conflicts are recorded as conflicts, never averaged (2.4 #4).
- AI-assisted search is for breadth; every spec-bound fact (rates, thresholds, dates, legal requirements) is re-verified at the primary source (2.4 #6).
- Classify a question before searching: company policy -> named process owner; regulation -> agency source map; technical -> docs/ADRs/repo (2.5 #2). Specs cite source-map rows; rows carry last-verified dates (2.5 design).

**Language**
- Action-verb palette, one meaning per verb: Save (persist draft), Post (commit to books), Cancel (abandon entry), Void (retract a posted/released document), Remove (delete a line, pre-post) (2.6 #1).
- Word register: one concept, one word project-wide; accounting words ruled by the CPA, domain words by the process owner, technical words by architecture (2.6 #2).
- Messages state what happened + why + how to fix ("Insufficient stock - 3 units available at Main Branch", never "Error 4023") (2.6 #3).
- Required statements (BIR receipt/invoice statements, DOLE payslip notices, privacy notices) are written once, versioned, effective-dated, and referenced by templates; regulator wording is used verbatim (2.6 #4, #5).
- All user-facing text lives in resource bundles or config tables, never as string literals in controllers; `en-PH` is the baseline; BIR forms are not localized (2.6 #7, #8, design).

**Workflows and data**
- Every workflow document is a finite state machine with states named from the owner's vocabulary (2.7 #2).
- Transitions are specified as data (event, guard, required role, side effects, destination); transitions not in the table are impossible by construction, enforced at the service layer and covered by negative tests; every transition is logged with actor, timestamp, from/to (2.7 #3).
- Exception paths (rejection, return, cancellation, timeout, escalation, delegation) are drawn as states with owner and SLA (2.7 #4).
- Gates (e.g. 3-way match before AP posting) trace to a control-register row (2.7 #5).
- State tables, guards and routing are effective-dated config with owner sign-off, not compiled code (2.7 #6).
- Review each workflow's role x transition matrix against SoD conflicts; nobody approves their own document (2.7 warning).
- For each workflow build the CRUDE matrix (states x fields: Create, Read, Update, Disable/derive, required, Entity-locked, blind). Blind cells (cost to cashiers) are controls (2.8 #2, warning).
- No field without a source document or a cited computation rule; fields with no matrix cell are dead (2.8 #3, #4).
- Each gate's data prerequisites are listed from the matrix, proving the workflow feeds its own gates (2.8 #6).

**Modules, processes, completion**
- Every business entity has exactly one owning module; others consume it via contract, never its tables; any cross-module SQL is a finding (2.9 #2, #7).
- Name every module-pair relationship (shared kernel, customer-supplier, conformist, anti-corruption layer); every event lists its consumers; the GL/COA kernel's change control is the CPA's signature (2.9 #1, #4, warning).
- Module registry: one row per module/submodule with ID, name, industry line, owner, state, activation, repo path, version. States: planned, in-design, in-build, in-staging, live, blocked/suspended, retired - no ad-hoc states. Activation is per branch (2.10 #1, #2, #4).
- One process, one purpose: a responsibility sentence per process; run the vocabulary, change-reason and name tests; watch for kitchen-sink, vocabulary split, orphan step, eternal exception, handoff to nowhere, shadow process (2.11 #1-#3). Split only on observed harm, weighing coordination cost (2.11 warning).
- Process-submodule map per process (step -> submodule -> screen -> implemented/stub/missing) is derived from registers, never hand-maintained; coverage is checked both ways; a state machine lives in exactly one submodule (2.12 #1, #2, #4, warning).
- A process is complete only when all six hold: all mapped submodules DoD-complete, zero stub/missing rows, assembled-whole E2E green, full scenario set passed, owner process-level sign-off, CPA confirmation of its money rules. Otherwise it is "partially operational" and cannot activate on a branch without a registered deviation (2.13 #1, #7).
- Submodule sets are derived from grouped process steps, admitted by granularity tests, and verified as a partition (disjoint and exhaustive). No "misc" submodule; a module may have none (2.14 #1-#3, #5, design).
- The first worked example for maps, completion and set derivation is the journal-entry/posting module (2.12, 2.13, 2.14 design).

## How to apply

**Writing a spec or user story for a feature**
1. Find or create the traced transaction it serves; cite it.
2. Assign `REQ-<module>-<nnn>`, MoSCoW, status; write one testable statement plus acceptance criteria. Add NFRs with numbers.
3. Pull business rules into the rules catalog (source, owner, testable statement); mark money rules "CPA confirmation pending" until signed.
4. Add a "Domain standards" section citing sources and source-map rows; list open warning-flagged items separately.
5. Link the requirement to at least one scenario/test ID.

**Designing a workflow (e.g. credit application, PO, job order, cashier session)**
1. Draw the to-be swimlane (one lane per role, incl. system and external party), review with the owner.
2. Write the state table as data. Suggested shape:
```sql
CREATE TABLE wf_transition (
  workflow_code  VARCHAR(40) NOT NULL,
  from_state     VARCHAR(30) NOT NULL,
  event          VARCHAR(40) NOT NULL,
  to_state       VARCHAR(30) NOT NULL,
  required_role  VARCHAR(40) NOT NULL,
  guard_code     VARCHAR(60),          -- e.g. DOWNPAYMENT_RECEIVED
  side_effect    VARCHAR(60),          -- e.g. POST_SALE, NOTIFY_APPROVER
  effective_from DATE NOT NULL,
  effective_to   DATE,
  PRIMARY KEY (workflow_code, from_state, event, effective_from)
);
```
3. In Java, the service looks up the transition; if none matches, it throws. Screens render buttons only for transitions allowed to the current role. Log every transition (actor, timestamp, from/to).
4. Draw exception paths as states with SLAs; check the role x transition matrix for SoD conflicts.
5. Build the CRUDE matrix; derive required-at fields, blind cells and gate prerequisites; feed seed data so every state is exercisable.
6. Write negative tests for forbidden transitions and register the workflow in the process register.

**Writing UI text (FXML, controllers, reports)**
- Put labels and messages in resource bundles; use palette verbs; error = what + why + fix; reference required statements from versioned config, not retyped. In FXML use `%key` text references rather than literals.

**Researching a PH rule or industry standard**
- Frame the decision; classify the question (policy/regulation/technical); go to the source-map row; grade each source; record conflicts; write a research note (executive answer, evidence, open items, citations with access dates). Never put an unverified rate or threshold into a rule table.

**Module / process reviews**
- Module inventory question: answer from the module registry; a missing row is the most dangerous finding.
- Cross-module change: cite the impact-matrix row and confirm listed consumers are re-tested.
- "Is process X done?": evaluate the six-condition completion gate; report "complete / partially operational / in-progress" with stub rows listed.
- New submodule proposal: re-run derivation, granularity tests and the partition check; record the verdict in an ADR.
- Process extension request ("add it to order processing"): re-run the cohesion tests before agreeing.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier of the module being specified.
- **Baseline rules that bite hardest here:** §1, §7 (stable work-item IDs, acceptance criteria), §8 (change control), §17 (glossary), AI-CODE-002, §36.4 (research/content profile).
- **Note:** REQ- IDs (2.16) are the work items' acceptance-criteria anchors; an unresolved ambiguity becomes BLOCKED, not a guess.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/2.00-business-analysis-skills.md` | Overview of BA techniques: elicitation, BRD/SRS, process mapping, DFD, ERD, use cases, business rules, feasibility, stakeholders, fit-gap, migration planning | Orienting on which BA technique applies |
| `references/2.01-process-analysis-and-requirements-discovery.md` | Transaction tracing, observation, document archaeology, interviews, root cause, as-is/to-be, rules catalog, requirement quality, prioritization, traceability | Eliciting or writing requirements, rules catalog work |
| `references/2.02-domain-standards-and-industry-benchmark-research.md` | Standards-scan per module, triangulation, benchmarking, de facto data model, terminology harvesting, KPI/report formats, research dossier | Starting a new module or domain spec |
| `references/2.03-domain-standard-conformance-and-enforcement-skills.md` | Standards as acceptance criteria, conformance fixtures, expert sign-off, deviation register, GL-to-standard mapping, re-conformance | Making a standard binding, conformance tests, deviations |
| `references/2.04-deep-research-and-investigation-skills.md` | Decision framing, research plan, credibility grading, synthesis note, primary-source verification, timeboxing | Any multi-source investigation |
| `references/2.05-source-mapping-and-reference-navigation-skills.md` | Topic-to-source map (BIR, LTO, NTC, DOE, DTI, FDA, DOT, DOLE, SSS/PhilHealth/Pag-IBIG, FRSC/PICPA, SEC), routing, fallback chain, portal hygiene | Finding the authoritative source for a fact |
| `references/2.06-terminology-and-language-consistency-skills.md` | Language guide, action-verb palette, word register, message writing, required statements, locale, label linting | Writing labels, messages, document statements, glossaries |
| `references/2.07-workflow-and-process-flow-design-skills.md` | Swimlanes, state machines, transition tables, exceptions, gates, workflow-as-config, handoffs, workflow metrics, process register | Designing any status workflow |
| `references/2.08-workflow-to-data-mapping-skills.md` | Step inventory, CRUDE matrix, field lifecycle, source-document mapping, role x state x field visibility, gate data prerequisites, gap analysis | Deriving schema/screens/permissions from a workflow |
| `references/2.09-module-and-submodule-relationship-analysis-skills.md` | Relationship types, data ownership, cross-module traces, event flows, impact matrix, shared kernel rules, sequencing | Cross-module design or change impact |
| `references/2.10-module-and-submodule-inventory-and-status-skills.md` | Module registry, lifecycle states, DoD completeness, per-branch activation, discovery view, retirement | Module inventory/status questions, registry changes |
| `references/2.11-process-cohesion-analysis-skills.md` | Responsibility statement, process smells, cohesion tests and metrics, split/merge/relocate, quarterly review | Reviewing or extending a process design |
| `references/2.12-process-submodule-alignment-and-coverage-skills.md` | Process-submodule map, two-way coverage, alignment smells, straddle rule, per-process burn-down, UAT from map | Checking which submodules implement a process |
| `references/2.13-process-completion-verification-skills.md` | Six-condition completion gate, assembled E2E, scenario set, sign-off reconciliation, evidence pack, partial completion | Declaring a process done or go-live readiness |
| `references/2.14-module-submodule-set-identification-and-verification-skills.md` | Deriving the submodule set, granularity admission tests, partition check, set-level smells, re-derivation triggers | Defining or changing a module's submodules |
| `references/2.16-requirements-documentation-and-feasibility-writing-skills.md` | BRD/SRS model, four-lens feasibility, REQ IDs, NFR classes, sign-offs, liveness, compliance interface | Writing BRD/SRS or a feasibility study |

## Related skills

- cas-industry-domains - the domain content (documents, states, KPIs) per business line that analysis works on.
- cas-posting-engine-accounting - effective-dated rule tables and posting rules that the rules catalog feeds.
- cas-ph-tax-bir-compliance - regulatory content, control register, accreditation pack the requirements feed.
- cas-backend-architecture - module map, ADRs, architecture declarations, module contracts.
- cas-module-plugins-variants - plug-in DoD, submodule addition, module families and variants.
- cas-database-data - data dictionary, provenance, KPI dictionary, ERDs.
- cas-testing-tdd - scenario register, seed packs, golden fixtures, E2E.
- cas-javafx-ui-reports - resource bundles, report catalogue, screen inventory.
- cas-audit-trail-iam - transition logs, SoD and field-level permissions.
- cas-project-governance - ownership map, gap register, roadmap, and the routing table for all skills.

## Regulatory note

Facts that enter specifications (tax rates, forms such as 2551Q, thresholds, required statements, agency rules, standard editions such as USALI) must be verified against the current BIR or agency publication, recorded with source and last-verified date, carried as effective-dated data, and confirmed by the external CPA or compliance officer for anything touching money.
