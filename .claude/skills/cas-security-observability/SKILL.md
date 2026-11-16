---
name: cas-security-observability
description: Security, secure coding, penetration testing, debugging and logging/observability practice for this CAS project (JavaFX + Quarkus accounting system holding financial records). Use whenever the task involves authentication, role-based authorization or IDOR checks, password hashing (Argon2id/PBKDF2), encryption (AES-GCM, SecureRandom, key storage), secrets handling, SQL injection and input validation, OWASP ASVS / Top 10, NIST SSDF, CWE, FindSecBugs or Semgrep, STRIDE threat models and abuse cases, pentest findings, PCI card-data avoidance, encrypting the offline terminal store, debugging a defect or wrong balance, git bisect, correlation IDs, SLF4J logging, log levels, structured JSON logs, PII/TIN redaction, log retention, health checks, Micrometer metrics, or the helpdesk diagnosis table. Trigger even for a simple add-logging or why-is-this-balance-wrong request.
---

# Security, Debugging & Observability

This skill covers how the CAS defends the books and how engineers find out what went wrong when something does. Security is treated as a build-time property, with registered standards, ASVS-derived acceptance criteria, security lints in CI and pentest findings turned into permanent tests, rather than something discovered on pentest day. Diagnosis starts from the system's own evidence: the audit trail (EATM), correlated with structured, PII-free application logs and metrics.

## Core rules

### Security
1. **Authorization is enforced server-side on every endpoint through the permission engine.** Roles are separated (clerk ≠ approver ≠ auditor) and fail closed. Hiding something in the UI is not access control. (3.4, 3.91 #4)
2. **Treat IDOR as the priority attack class.** Ask whether cashier A can read cashier B's postings by changing an ID, and cover it with parametrized test families, not one example. (3.19 #2, 3.91 #7)
3. **Parameterize all SQL and validate all input.** This prevents SQL injection and fraud. String-built SQL is a review failure. (3.4, 3.91 #4)
4. **Keep card data out of the CAS entirely.** Never store card numbers or CVV. Use tokenized terminal/gateway integration, which removes the scariest attack class and keeps PCI scope small. (3.4, 3.19)
5. **Use only the house crypto choices.** Hash passwords with Argon2id or PBKDF2 using declared parameters, salted per user. Encrypt with AES-GCM, with nonce discipline and key rotation. Draw randomness only from `SecureRandom`. Inject keys like other secrets, never from config files or code. No home-rolled crypto. (3.91 #5)
6. **Keep secrets out of code, logs and repos.** Inject them at runtime from CI secret stores or prod profiles. (3.91 #4, 3.12 #4 via 3.91)
7. **Protect data at rest on the edge.** Offline terminals encrypt the local store and cache as little as possible. A stolen terminal is a data-privacy (5.6) incident with its own response steps. (3.4)
8. **Audit every create/update/delete.** Each state change writes an audit event. (3.4, 3.91 #4)
9. **Register the standards that bind the build.**
   - OWASP ASVS: L1 everywhere, **L2 for money paths**.
   - NIST SSDF (SP 800-218): process baseline.
   - CWE Top 25 / SEI CERT: secure-coding rule source.
   - ISO 27001 blueprint and PCI scope avoidance: design constraints.

   A registered standard needs a mapped enforcement mechanism. (3.91 #1)
10. **Security analysis runs in CI.** FindSecBugs and/or Semgrep rules are mapped to CWE rows, and findings fail the build naming the weakness class. A linter that isn't there is a standard that isn't enforced. (3.91 #3)
11. **Threat models end in tests.** Each STRIDE threat becomes an abuse case in the scenario register and a negative security test. Each mitigation becomes a control-register row. (3.91 #6)
12. **A finding cannot be fixed without a failing test first.** Every pentest finding reproduces as an automated test before the fix, then joins the regression suite. (3.91 #7, 3.84 #1)

### Debugging
13. **Write the reproducing test before the fix.** The workflow runs: reproduce on the seeded stack → isolate (bisect) → root cause → fix → regression → close. A bug fixed without a test is a bug deferred. (3.84 #1)
14. **Read the trail before the code.** Follow the user's correlation ID → event chain → exact transaction, and read the before/after snapshots before stepping through code. (3.84 #3)
15. **Money bugs take the fast lane.** Reproduce, then measure the blast radius by querying the audit trail for documents posted under the bad rule. Choose fix-forward or reversal entries, and **the CPA decides reversals**. A regression test proves the fix. (3.84 #5)
16. **Do not:**
    - commit print-statement debugging
    - push debugging changes to a branch terminal
    - poke the production DB outside the read route
    - merge a fix without its test

    (3.84 #9)

### Logging & observability
17. **Logs and the audit trail serve different purposes.** Who did what to money or custody belongs in the tamper-evident trail. What the system did while doing it (retries, timeouts, stack traces) belongs in app logs. A business decision only in logs is an audit gap. A stack trace in the trail is evidence pollution. (3.85 #1)
18. **Use the declared level policy:**

    | Level | Meaning | Example |
    |---|---|---|
    | ERROR | Needs action now | Sync failure after retries, posting refusal |
    | WARN | Degraded but operating | Fallback used, reserve low |
    | INFO | State transitions support should know | Logins, batch start/end |
    | DEBUG | Dev-only detail | Off in production by default |

    Level changes are ADR'd. (3.85 #2)
19. **Write structured JSON lines.** Each line has a UTC timestamp, level, module, **correlation ID** (the same one the audit trail uses), message and context fields. No prose blobs. (3.85 #3)
20. **Never log PII at any level.** That covers customer names, TINs, addresses, bulk amounts and credentials. A deny-list serializer in the formatter enforces it, and a CI negative test proves it. DEBUG captures use masked seed data only. (3.85 #4)
21. **All logging goes through the shared, injected logger facade.** `System.out.println` or a second logging framework fails the structure check. (3.85 #5)
22. **Never log and swallow.** Errors propagate to the error envelope. A logged-then-eaten exception hides a posting failure from the user and the trail. (3.85 #9)
23. **Logs are operational, not archival.** Rotate by size or day, with retention per class and disk budgets on terminals. The audit trail's retention is separate and longer. (3.85 #6)

## How to apply

### Writing a money-path feature or endpoint
- Add acceptance criteria citing the applicable ASVS items with `SEC-<chapter>-<nnn>` IDs, verified in the DoD (3.91 #2). Relevant chapters: authentication, access control, validation, storage/crypto, session, errors/logging, configuration.
- Check the permission engine server-side in the resource/service, not only by disabling the FXML control.
- Use prepared statements or the ORM's parameter binding only.
- Write the audit event for each state change, carrying the correlation ID.
- Add negative tests:
  - IDOR (another user's ID)
  - role escalation (clerk → approver)
  - tampered token
  - injection input

### Security review page (3.91 #4)
Apply it to every money-path PR; without a pass the PR is not approved.
- **Authorization:** the permission engine is checked at every endpoint.
- **Injection:** parameterized everywhere.
- **Crypto:** house choices only.
- **Secrets:** none in code, logs or repo.
- **Session/authn:** token rules followed.
- **Audit completeness:** an event for every state change.

### Crypto code
```java
// Randomness: SecureRandom only (weak-random use is a grep/lint finding)
private static final SecureRandom RNG = new SecureRandom();
byte[] nonce = new byte[12]; RNG.nextBytes(nonce);           // fresh nonce per AES-GCM encryption
Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, nonce)); // key injected, never in config/code
```
Ship a golden-vector and negative test pack: tampered ciphertext refused, wrong MAC refused, weak-hash migration path exercised (3.91 #5).

### Adding logging
```java
// Through the shared facade (SLF4J), structured fields, no PII
log.atWarn().addKeyValue("correlationId", corrId)
   .addKeyValue("terminalId", terminalId)
   .addKeyValue("reserveRemaining", remaining)
   .log("numbering reserve low");
// NOT: log.info("Sale for " + customer.getName() + " TIN " + tin + " amount " + total);
```
- Choose the level from the policy table.
- Put identifiers (document IDs, terminal IDs) in context fields. Never put names, TINs or bulk amounts there.
- Rethrow or map to the error envelope; never catch-log-continue.
- Add or extend the CI redaction test: log a seeded PII payload and assert it comes out redacted.

### Debugging a reported defect (3.84)
1. Get the correlation ID or the document number. Query the audit events and the correlated logs first.
2. Reproduce on the right rig:
   - H2 fast loop for logic
   - Testcontainers for engine-real behavior
   - the offline-terminal profile / brownout rehearsal harness for sync bugs
3. Write the failing test.
4. If the bug was introduced at an unknown point, run `git bisect run` against the golden suite. A failing rule test localizes the layer (unit/contract/integration).
5. **Sync bugs:** trace one payload terminal outbox → transport → ingest → posting, using the idempotency key as the search key.
6. **UI bugs:** decide whether the cause is ViewModel state or FXML wiring.
7. **Concurrency:** replay the two-cashier scenario from the trail.
8. **Engine differences:** run the adapter contract test per engine before reading code.
9. **Branch terminals:** diagnose remotely from what the terminal reports (sync-health page, load report, fleet view, banner) plus a log pull or screen-share. Don't debug by guesswork over a shared keyboard.
10. **Close the loop:**
    - add the bug class to the failure-scenario register
    - add a helpdesk diagnosis-table row
    - update the prompt dossier if generated code was involved

### Observability floor (3.85 #7, 3.12)
- Wire Quarkus `/q/health` to an uptime monitor.
- Add Micrometer counters for the named failure modes: sync failures, pool exhaustion and timeouts.
- **Helpdesk diagnosis table:** symptom → first log query → first metric → escalation path.
- **Weekly:** sample ERROR/WARN trends. A recurring error class goes to the debugging loop.

### Pentest and vulnerability work (3.19)
Get written authorization and scope first, and never abuse production data. Work through:
- the OWASP Top 10 against the API
- auth attacks: role escalation, token tampering, sessions, brute force and rate limits
- network exposure: only 443 open (nmap), TLS grading (testssl.sh), default credentials on routers, printers and cameras
- client-side leaks: secrets in desktop config files, logs or memory dumps
- phishing awareness

Grade findings against ASVS. Route them by severity into the same backlog as audit findings and retest to confirm closure. Repeat annually and after major changes, with an external tester for the annual test. Tools: OWASP ZAP, Burp (community), nmap, testssl.sh.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 3.
- **Baseline rules that bite hardest here:** §12, §34.1 (untrusted input), §34.2, AI-CODE-008 (no swallowed errors), AI-CODE-011.
- **Note:** Never claim compliance or certification (ASVS, PCI, ISO) without an authorized assessment (§12).
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/3.04-security-skills.md` | Fundamentals: authn/RBAC, hashing/encryption, audit logging, input validation, PCI card-data avoidance, edge data at rest | Quick baseline for any security-touching feature |
| `references/3.19-penetration-testing-and-vulnerability-assessment-skills.md` | Pentest method, OWASP Top 10/IDOR, ASVS grading, auth attacks, network/client checks, remediation tracking | Planning or running a pentest, triaging findings |
| `references/3.84-systematic-debugging-and-diagnosis-skills.md` | Debug workflow, reproduction rigs, EATM-first diagnosis, bisect with golden anchors, money-bug fast lane, cross-boundary and remote diagnosis, do-not list | Investigating any defect, especially money, sync or branch issues |
| `references/3.85-application-logging-and-observability-discipline.md` | Log-vs-trail boundary, level policy, JSON schema + correlation ID, PII redaction, logger facade, retention, metrics floor, review cadence, do-not list | Adding/reviewing logging, metrics, log config, diagnosis tables |
| `references/3.91-secure-development-and-security-standards-implementation-ski.md` | Security-standards register (ASVS/SSDF/CWE), SEC- acceptance criteria, FindSecBugs/Semgrep, security review page, crypto house choices, STRIDE-to-tests, pentest regression, security workbook | Building secure features, CI security config, crypto, threat modeling |

## Related skills
- **cas-audit-trail-iam**: EATM events, correlation ID minting, IAM/permission engine, session/token rules, offline identity.
- **cas-ph-tax-bir-compliance**: Data Privacy Act (5.6), PCI/ISO alignment (5.9), systems audit (5.10), control engineering (5.14).
- **cas-release-cicd**: CI analysis set, dependency/CVE scanning, SBOM, secrets in pipelines, TLS hosting.
- **cas-testing-tdd**: scenario register (abuse cases), golden tests used for bisect, test infrastructure.
- **cas-offline-sync-pos**: outbox encryption and integrity, sync-bug rig, network posture at branches.
- **cas-backend-architecture**: error envelope, Quarkus health/config, STRIDE threat models (3.14).
- **cas-project-governance**: code review checklists (3.27), standards register (3.43), helpdesk (6.3).

> Regulatory note: data-privacy obligations, PCI scope and BIR accreditation security expectations change over time. Verify them against the current data-privacy (5.6), PCI DSS (5.9) and BIR (5.1) publications and record them as effective-dated, source-cited requirements rather than hard-coded assumptions.
