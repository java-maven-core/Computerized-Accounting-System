# CAS Data Classification

How each kind of data in the CAS is classified and handled (COMMON_STANDARDS §1 item 5, §12, §13; ISO/IEC 27001:2022 A.5.12–5.14, A.8.10–8.12, A.8.24, A.8.33; RA 10173 and its IRR).

| Field | Value |
|---|---|
| Version / status | **0.2. §1–§3: OWNER-APPROVED, CONDITIONAL** (APR-0007, 2026-11-20), pending DPO and data-owner sign-off. **§4 retention and the §1.4 I/A ratings: PROPOSED** (Tier 4, need the CPA) |
| What changed from 0.1 | Rebuilt from the research report `reports/PH CAS data classification standards.md` (notes in `research_notes/PH CAS data classification standards/`). The main changes: integrity and availability ratings; field-level personal-data tags; a PROHIBITED category; a 5-year statutory floor for books (not 10); Philippine-located storage; superseded NPC circulars replaced |
| Approvers required | **DPO**: Michael Cuison, sign-off PENDING. **Data owner** (finance head): Rex Adversalo, sign-off PENDING. **Project owner**: Marlon Sayson. **External CPA** for the retention periods and anything touching BIR-registered records (Tier 4): PENDING, not engaged. AI review isn't approval (§29) |
| Legal caveat | Statute text for RA 10173 Sec. 3, RA 11976 Sec. 33 and RR 9-2009 was read from legal databases (LawPhil, Lawyerly). Most circulars and the RRs after 2023 were read only through summaries. Every item still unverified is listed in §7 and must be closed before it drives a Tier 4 control |

---

## 1. Two axes: confidentiality tier, plus integrity and availability

ISO 27002 doesn't prescribe level names. It does require criteria based on confidentiality, integrity and availability, plus legal requirements, with an owner and periodic review (A.5.12). NIST rates accounting data as low-secrecy but integrity-moderate (SP 800-60 Vol. 2: Accounting C=Low, I=Moderate). So the four tiers below are the **confidentiality** axis, and every data class also carries its own **Integrity** and **Availability** rating (LOW / MODERATE / HIGH).

### 1.1 Confidentiality tiers

| Tier | Criteria (any one is enough) | Examples |
|---|---|---|
| **PUBLIC** | Approved for release; disclosure causes no harm. Its **integrity still matters**: changes are approved and logged | Published price lists, store addresses |
| **INTERNAL** | Staff only; disclosure causes minor harm; contains no personal data beyond staff user IDs | Chart-of-accounts structure, item master without costs, help content, system documentation, **rule tables** (the rates are public law; what matters is their integrity) |
| **CONFIDENTIAL** | Disclosure causes financial, legal or competitive harm; or it contains **ordinary personal information** (PI tag) | Journal entries, ledgers, trial balances, statements, costs and margins, supplier terms, audit trail, invoices (buyer name and address carry the PI tag), card token and last 4 digits |
| **RESTRICTED** | Any of these: **sensitive personal information** or **privileged information** (RA 10173 Sec. 3(k), 3(l)); data that **enables identity fraud** (a breach-notification trigger: bank accounts, credit history, salary linked to a name); **secrets** | See §2 |

**Outside the tiers: PROHIBITED.** Data the CAS must never store anywhere, including the offline SQLite store, logs, the sync outbox, exports and backups. See §2.2.

### 1.2 Combination rules
1. **The highest wins:** a record or report takes the highest tier of any field in it (FIPS 199 high-water mark).
2. **Classify by field, not by table.** Each field carries its own tier and personal-data tag (§1.3). This stops one TIN column from turning the whole sales journal RESTRICTED. A screen, report or export takes the highest tier of the fields it **actually shows**.
3. **Aggregation can raise the tier.** A large extract of CONFIDENTIAL personal data (for example, a full customer list with contact details) is treated as RESTRICTED. NIST SP 800-122 says impact isn't lowered just because a set is small, and it can rise because a set is large.

### 1.3 Field tags (stored in the data dictionary)

| Tag | Values | Why |
|---|---|---|
| Personal-data category | `NONE`, `PI`, `SPI`, `PRIVILEGED` | RA 10173's penalties are higher for SPI, and SPI has no legitimate-interest basis (Sec. 12 vs 13) |
| Breach-assessment flag | yes / no | Yes for SPI and identity-fraud enablers: the fields that make an incident potentially notifiable within 72 hours (IRR Sec. 38) |
| Owning legal entity (PIC) | the group company | Sharing personal data between affiliates is **data sharing** and needs consent (IRR Sec. 20(b)(1)) |
| Integrity / Availability | LOW / MODERATE / HIGH | §1.4 |

### 1.4 Integrity and availability ratings (proposed: Tier 4, data owner and CPA to approve)

| Data class | Conf. tier | I | A | Reason |
|---|---|---|---|---|
| Posted GL, journals, BIR-format books | CONFIDENTIAL | HIGH | MODERATE | Accreditation and BIR examination rely on unaltered books; NIST's Moderate is the floor |
| Audit trail | CONFIDENTIAL | HIGH | MODERATE | It's the evidence for every other control |
| Invoice and receipt number series; issued invoices | CONFIDENTIAL (buyer TIN: RESTRICTED) | HIGH | MODERATE centrally; **HIGH on an offline terminal until synced** | Gap-free numbering; losing unsynced sales means missing BIR records |
| Rule tables (rates, thresholds) | INTERNAL | HIGH | MODERATE | A wrong rate miscomputes every transaction |
| Payroll and contribution data | RESTRICTED | HIGH | MODERATE (HIGH near paydays and remittance deadlines) | SPI plus money computation |
| Customer and installment master | RESTRICTED for SPI fields, else CONFIDENTIAL | MODERATE | MODERATE | A wrong balance or identity harms the customer |
| Supplier and company bank details | CONFIDENTIAL (RESTRICTED if an individual's) | HIGH | LOW | Altered bank details are a classic payment-diversion fraud |
| Chart of accounts structure, item master | INTERNAL | MODERATE | MODERATE | Wrong mapping misposts |
| Public price lists, store addresses | PUBLIC | MODERATE | LOW | FIPS 199 public-information example |
| Secrets and keys | RESTRICTED | HIGH | HIGH | A lost key can make archived records unreadable or unverifiable |

Integrity HIGH maps to controls, not secrecy:
- append-only storage;
- correction by reversal only (profile §13);
- hash chaining or integrity probes on the audit trail;
- segregation of duties in posting;
- logged, controlled restores.

---

## 2. What sits where

### 2.1 RESTRICTED data in the CAS

| Data | Tag | Basis | Where |
|---|---|---|---|
| Government-issued identifiers of individuals: TIN, SSS, PhilHealth, Pag-IBIG, driver's licence | SPI | RA 10173 Sec. 3(l)(3): identifiers "issued by government agencies peculiar to an individual… includes, but not limited to, social security numbers… licenses… tax returns". TIN, PhilHealth and Pag-IBIG aren't named, so placing them here is a strong inference, **not yet confirmed by an NPC opinion** | Customers, suppliers who are individuals, employees, BIR reports and alphalists |
| Individuals' tax returns, 2316, alphalist rows, withholding records | SPI | Sec. 3(l)(3) "tax returns" | Payroll, tax |
| Birth date (age), civil status | SPI | Sec. 3(l)(1) | Employees, credit applications |
| Health data, including PWD status and PWD ID numbers | SPI | Sec. 3(l)(2) | PWD discounts, HR |
| Senior-citizen OSCA ID with name | SPI (reveals age) | Sec. 3(l)(1), inference | Senior discounts (RR 7-2010 requires a separate record with name, OSCA ID, gross sales, discount, date and invoice number) |
| Hotel guest register ID details | SPI | Sec. 3(l)(3) | Hotel. **Store the ID type and number, not an image** (NPC warning on ID photos) |
| Salary, deductions, bank account numbers, credit history, installment payment history linked to a person | PI, breach-flagged | Identity-fraud enablers (Sec. 20(f)); NIST SP 800-122 | Payroll, AR, installment |
| Borrower references and co-maker contacts | PI, breach-flagged | SEC MC 18-2019 (if the company is an SEC-registered lender; adopted as a stricter internal rule either way): only named co-makers or guarantors may be contacted | Collections |
| Privileged information (legal and collection-case files) | PRIVILEGED | Sec. 3(k): same regime as SPI | Collections, legal |
| Secrets: passwords, password hashes, tokens, DB credentials, signing and encryption keys, API keys | — | They defeat every other control | Server configuration and secret store only (ADR-0002) |

**Ordinary personal information** (names, addresses, phone numbers, e-mail) is **CONFIDENTIAL with the PI tag**, unless it's aggregated (§1.2 rule 3) or combined with a RESTRICTED field.

### 2.2 PROHIBITED: never stored

| Data | Basis | What to keep instead |
|---|---|---|
| Card sensitive authentication data: full track, CVV/CVC, PIN | PCI DSS v4.0.1 Req. 3.3.1: not after authorisation, **even encrypted** | Nothing |
| Full card number (PAN) | PCI DSS scope reduction; the payment provider holds it | Processor token, approval code, last 4 digits (CONFIDENTIAL). Display at most BIN plus last 4 |
| SIM buyer's ID images and subscriber registration data | RA 11934: registration and the register belong to the telco; retailers sell SIMs deactivated | SIM as serialised stock: ICCID (and MSISDN if known), plus "activation state at sale" |
| ID card images, by default (hotel, discounts, credit) | NPC warning on photographing IDs; there's no legal duty to keep the image | ID type and number. An exception needs a documented lawful basis approved by the DPO |
| Harvested phone contact lists | NPC Circulars 20-01 / 2022-02 (online lending); SEC MC 18-2019 | Named co-makers and guarantors only |

---

## 3. Handling rules per tier (proposed)

| Rule | PUBLIC | INTERNAL | CONFIDENTIAL | RESTRICTED |
|---|---|---|---|---|
| Access | Read: anyone. **Change: approved and logged** | Authenticated staff | Permission-based (REQ-IAM-001) | Permission-based, least privilege, every access audited. **A password alone isn't enough**: a second factor or equivalent for RESTRICTED screens and exports (NPC Circular 2023-06 FAQ) |
| In transit | TLS for the system | TLS | TLS | TLS. **No fax** (Circular 2023-06). No SMS or chat apps. Physical media by courier or registered mail, encrypted |
| At rest | — | Normal | **Encrypted when it holds PI** (IRR Sec. 28(g)); database access only through the server | Encrypted, always. The offline terminal store is encrypted. Keys managed per ISO A.8.24, never beside the data |
| Location of BIR-relevant records | — | — | **Primary storage and off-site backups in the Philippines** (RR 9-2009). Limits the cloud region for G6 | Same |
| Display | — | — | Normal | **Masked by default**: TIN and IDs partly hidden; card to last 4; shown in full only with a permission, and audited (ISO A.8.11) |
| Logs | Allowed | Allowed | No amounts with personal context | **Never in clear**: masked or redacted (3.85) |
| Test, development and AI tools | Allowed | Allowed | Synthetic or anonymized preferred | **Synthetic only.** Any copy of production data needs written authorisation, logging and deletion afterwards, with pseudonym keys kept outside the test system (ISO A.8.33; NPC Advisory 2024-04 on AI training and testing) |
| Export and BIR submission | Allowed | Allowed | Audited; the report or export carries its tier marking | Audited; minimum fields only. BIR exports in a **non-proprietary format plus the native files** (RR 9-2009); not PDF-only (RMO 9-2021, unverified) |
| Labelling | Optional | Tier in the data dictionary | Tier in the dictionary; marking on report headers and exports (ISO A.5.13) | Same, plus the breach flag |
| Retention | See §4 | See §4 | See §4 | See §4 |
| Disposal | — | Normal | Secure deletion, recorded, including caches and backups (ISO A.8.10) | Same. Improper disposal of SPI is a criminal offence (RA 10173). **Posted accounting data is never hard-deleted** (profile §13): at end of life it is archived or anonymised (Tier 4 decision, §7) |
| Integrity | Changes approved and logged | Normal | Per §1.4 rating | Per §1.4 rating |

---

## 4. Retention (proposed: Tier 4, CPA, counsel and DPO to approve)

**Rules for every row:**
- **Floor vs policy.** The *floor* is the legal minimum found. The *policy* is the proposed period.
- **Legal hold.** Every class carries a **legal-hold flag**. While it's set, disposal is suspended for an audit, a waiver, a protest, a refund claim or a collection suit.
- **Start date.** The clock starts from the event shown, not from when the record was created.
- **No indefinite retention.** Personal data may not be kept forever "in contemplation of a possible future use" (IRR Sec. 19(e)).

| Record type | Tier / tag | Statutory floor | Proposed policy | Clock starts |
|---|---|---|---|---|
| GL, journals, subledgers, BIR-format books, trial balances | CONFIDENTIAL / PI where fields have it | **5 years**: NIRC Sec. 235 as amended by **RA 11976 Sec. 33** (statute text read). Was 10 years under RR 17-2013 | **10 years + legal hold**: the BIR can assess fraud or non-filing up to 10 years after discovery (NIRC Sec. 222) | Day after the filing deadline for the taxable year of the last entry |
| Invoices, e-invoices, EIS acknowledgements | CONFIDENTIAL (buyer TIN RESTRICTED) | As books | 10 years + hold | As books |
| Tax returns, withholding records, 2307/2316, alphalists | RESTRICTED / SPI | As books | 10 years + hold | As books |
| Senior and PWD discount records | RESTRICTED / SPI | As books (RR 7-2010 defers to the Tax Code) | 10 years | As books |
| Audit trail for the above | CONFIDENTIAL / PI | No separate rule found | As long as the records it evidences (10 years) | Per record |
| Payroll registers, time records | RESTRICTED / PI + SPI | **3 years from last entry** (Labor Code IRR Book III Rule X Sec. 12) | 10 years: payroll supports the withholding-tax books | Last entry |
| HR employment (201) files | RESTRICTED / SPI | 3 years from last entry | 3 years after separation; longer only with a documented claim basis | Separation |
| SSS, PhilHealth, Pag-IBIG records | RESTRICTED / SPI | **UNKNOWN**: no primary text found; sources range from 3 to 30 years | **BLOCKED** (counsel); working minimum of 10 years | Separation or last remittance |
| Installment contracts, Truth-in-Lending disclosures, amortization, payment history, repossessions | RESTRICTED / PI + SPI | 10 years for actions on written contracts (Civil Code Art. 1144, secondary source) | 10 years after account closure + hold | Latest of closure, last written demand or acknowledgement (Art. 1155) |
| Rejected credit applications, marketing consents and profiles | RESTRICTED or CONFIDENTIAL by field | None | Short, purpose-based; set by the DPO | Purpose ends |
| Hotel guest register | RESTRICTED / SPI | **UNKNOWN** | **BLOCKED**; don't default to 10 years | — |
| Hotel folios, city ledger | CONFIDENTIAL / PI | As books | 10 years | As books |
| Promo files, DTI permits, winners lists | CONFIDENTIAL / PI | UNVERIFIED (2 years claimed by one source) | **BLOCKED** (DTI text) | Promo end |
| Warranty records | CONFIDENTIAL / PI | UNKNOWN | Warranty period + claims period; counsel to set | Warranty expiry |
| Online orders and complaints (RA 11967, only if selling online) | CONFIDENTIAL / PI | UNKNOWN | **BLOCKED** | — |
| CCTV footage (only if linked to the CAS) | RESTRICTED / PI | None fixed; purpose-based (NPC Circular 2024-02) | Per a CCTV policy | Recording |
| Security incident and breach register | CONFIDENTIAL (may hold SPI) | None found; must support the annual NPC summary (IRR Sec. 41(b)) | DPO to set | Incident close |

---

## 5. Privacy administration (facts from primary text, decisions still open)

**Registration (NPC Circular 2022-04, which supersedes 17-01).**
- Registration is mandatory for an entity that meets any of these:
  - 250 or more employees;
  - SPI of 1,000 or more individuals;
  - processing likely to pose a risk to data subjects.
- **Any system with automated decision-making or profiling must always be registered.** An automated installment credit approval would trigger this.
- Each legal entity registers separately; a common DPO is allowed.
- **Who crosses which threshold is a DPO decision per legal entity** (§7).

**DPO.** Every entity that processes personal data must designate a DPO, registered or not (IRR Sec. 26(a)).

**Security baseline.** NPC Circular **2023-06** replaces 16-01 and covers the private sector (effective 30 March 2024).

**Breach.**
- **Notifiable breaches:** SPI or identity-fraud data, believed acquired by an unauthorised person, with a real risk of serious harm.
- **Timing:** notify the NPC and the affected people within **72 hours** of knowledge (IRR Sec. 38), through the NPC's online system.
- **Records:** **every** security incident is documented, with an annual summary to the NPC (IRR Sec. 41(b)). The CAS needs an incident register that can produce it.

---

## 6. How this binds the build
- **Data dictionary:** every column carries its tier, personal-data tag, breach flag, owning legal entity, and I/A rating (cas-database-data 4.4).
- **Reports and exports:** they print their tier.
- **Payment data:** the PROHIBITED rows become CI checks, so no column, log pattern or outbox field can hold a full card number or CVV.
- **Hosting:** G6 must keep BIR-relevant data and its off-site backups in the Philippines.
- **Test and AI tools:** test seed packs and AI prompts use synthetic data only.

---

## 7. Open items (must stay BLOCKED or UNVERIFIED until closed)

| Item | Status | Who decides |
|---|---|---|
| RR 7-2024 Sec. 4 text: 5 years, electronic copies, pending-case rule, repeal of RR 17-2013 / 5-2014 | UNVERIFIED (secondary; one conflicting source says 10 years) | External CPA |
| 10-year policy over the 5-year floor; archive vs anonymise at end of life, reconciled with "no hard deletes" | DECISION, Tier 4 | Data owner, CPA, DPO |
| TIN, PhilHealth, Pag-IBIG as SPI | Strong inference; no NPC opinion retrieved | DPO |
| Salary as PI (NPC AO 2017-25); severance as SPI (AO 2024-017) | UNVERIFIED | DPO |
| NPC Circular 2023-06 body: encryption standard, MFA, logging, backup, cloud, disposal | UNVERIFIED (FAQ and summaries only) | DPO |
| NPC Circular 16-03 text: 5-day report, 100-person rule; Advisory 2026-02 | UNVERIFIED | DPO |
| Registration thresholds per legal entity; whether installment approval is automated decision-making; privacy impact assessment scope | DECISION | DPO |
| SSS, PhilHealth, Pag-IBIG retention floors | BLOCKED | Counsel, HR, CPA |
| DOLE "records kept at the workplace" vs a central server | Needs interpretation | Counsel |
| Civil Code Arts. 1144, 1155 text; Recto Law (Art. 1484) | UNVERIFIED | Counsel |
| Whether in-house installment selling needs SEC financing or lending registration; CIC submitting-entity status | BLOCKED | Counsel; a written query to the CIC |
| Hotel guest-register retention; LGU and Bureau of Immigration rules | BLOCKED | Counsel, hotel operator |
| DTI promo, warranty and RA 11967 record rules | UNVERIFIED / UNKNOWN | Counsel |
| RR 5-2017, RR 8-2023 (PWD records); RMO 9-2021 Annex B and the PDF rule; RR 11-2025 / RR 26-2025 e-invoice dates | UNVERIFIED | CPA |
| NPC Circular 2024-02 (CCTV) clauses | UNVERIFIED | DPO |
| ISO 27002:2022 normative wording (read only through vendor summaries); PCI DSS v4.0.1 wording | UNVERIFIED | Project owner |
| The I/A ratings in §1.4 | PROPOSAL, Tier 4 | Data owner, CPA |

## 8. Approval record

| Approval | Scope | Status |
|---|---|---|
| **APR-0007**: Marlon Sayson, project owner, 2026-11-20 (chat answer "Owner approval, §1–3 only") | §1.1–§1.3 (tiers, combination rules, field tags), §2 (RESTRICTED and PROHIBITED lists), §3 (handling rules) of version 0.2 | **APPROVED, CONDITIONAL**: becomes final only when the named DPO and data owner sign. Any change they ask for re-opens the approval |
| DPO: Michael Cuison | Whole document | PENDING: named 2026-11-20, not yet reviewed or signed |
| Data owner (finance head): Rex Adversalo | Whole document | PENDING: named 2026-11-20, not yet reviewed or signed |
| External CPA | §4 retention; §1.4 I/A ratings (Tier 4) | PENDING: not engaged. §4 and §1.4 stay **PROPOSED** and must not be built as final |

Building against §1–§3 is allowed now (e.g. data-dictionary tags, PROHIBITED checks), but no control may be described as DPO-approved until the DPO signs.
