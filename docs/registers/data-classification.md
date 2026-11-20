# CAS Data Classification

How each kind of data in the CAS is classified and handled (COMMON_STANDARDS §1 item 5, §12, §13; framework 5.6, 5.7; Data Privacy Act RA 10173).

| Field | Value |
|---|---|
| Status | **DRAFT, PROPOSED** (WI-0002, 2026-11-20). Written by Claude Code. Not in force until approved |
| Approvers required | **DPO** (privacy owner, profile §5): PENDING, not named. **Data owner** (finance head): PENDING, not named. Project owner: Marlon Sayson. Final approval is blocked until the DPO is named (§29) |
| Legal caveat | The RA 10173 notes below are Claude's reading of the law. They are **secondary** and must be checked against the Act, its implementing rules and NPC issuances before they drive any control (profile §2) |

## 1. Classes

| Class | Meaning | Examples |
|---|---|---|
| **PUBLIC** | Approved for anyone | Published store addresses, public price lists |
| **INTERNAL** | Staff only; little harm if leaked | Chart of accounts structure, item master without costs, help content, system documentation |
| **CONFIDENTIAL** | Business-sensitive; leaking or altering it causes financial, legal or competitive harm | Journal entries, ledgers, trial balances, financial statements, costs and margins, supplier terms, bank details of the company, the audit trail, rule tables |
| **RESTRICTED** | The highest class: personal data, sensitive personal information, and secrets | See section 2 |

Where data falls in two classes, the higher one wins.

## 2. RESTRICTED data in the CAS

| Data | Why restricted | Where it appears |
|---|---|---|
| Employee records: names, addresses, birth dates, salary, deductions | Personal information (RA 10173) | Payroll (phase 2) |
| **Government-issued identifiers:** TIN, SSS, PhilHealth and Pag-IBIG numbers | Believed to be *sensitive personal information* under RA 10173 when they belong to an individual (**verify**) | Customers, suppliers who are individuals, employees; BIR reports and alphalists |
| Customer personal data: names, addresses, contact details, IDs captured for installment sales or SIM registration | Personal information | Sales, financing, mobile-phone lines (phase 2) |
| Health, civil-status and similar data, if ever captured (e.g. PWD or senior-citizen ID for discounts) | Sensitive personal information | POS discounts (phase 2) |
| **Secrets:** passwords, password hashes, tokens, database credentials, signing keys, API keys | Compromise defeats every other control | Server configuration and secret store only (ADR-0002) |
| Payment card numbers | PCI DSS scope | **Must not be stored at all**: card data stays with the payment provider (cas-security-observability) |

## 3. Handling rules per class (proposed)

| Rule | INTERNAL | CONFIDENTIAL | RESTRICTED |
|---|---|---|---|
| Access | Authenticated staff | Permission-based (REQ-IAM-001) | Permission-based, least privilege, access audited |
| In transit | TLS | TLS | TLS |
| At rest | Normal | Database access only through the server | Encrypted at rest where the platform allows; offline terminal store encrypted (cas-security-observability) |
| Logs | Allowed | No amounts with personal context | **Never logged in clear**: TIN and IDs masked or redacted (3.85) |
| Test and development data | Allowed | Synthetic or anonymized preferred | **Synthetic only.** Real personal data never in dev, test, seed packs, screenshots, or AI prompts (§12, §34.2) |
| Copies and exports | Allowed | Audited exports | Audited exports; minimum fields only |
| Retention | As needed | Books and records: **10 years** (5.7, verify) | Only as long as the purpose and the law require; then disposed of per the retention schedule (not yet written) |
| Integrity | Normal | Posted records immutable; corrections by reversal (profile §13) | Same, plus change history in the audit trail |

## 4. Open items
- Name the DPO and the data owner (profile §5).
- Confirm with the DPO whether a privacy impact assessment and DPO registration with the NPC apply to this company (5.6 says they do "for larger organizations": **verify the thresholds**).
- Write the retention schedule per data type. It depends on G6 (hosting and archive method).
- The 72-hour breach-notification procedure (5.6) belongs in `docs/operations/procedures.md` once the DPO is named.
