# PH Sector-Specific Rules Affecting Data Classification and Handling (multi-line enterprise CAS)

Scope: motorcycle / mobile phone / appliance retail (incl. in-house installment), logistics, marketing/promos, hotel and restaurant, commissary. As of 2026-11-20. Research budget was limited (~19 tool calls); several primary texts returned 403/429 and are flagged. Items marked **UNVERIFIED** come from training knowledge or a single secondary source and must be checked against the primary issuance before they become rule-table data (CLAUDE.md: no invented business rules).

Applicability summary (detail below):

| Rule | Verdict for this enterprise |
|---|---|
| SIM Registration Act RA 11934 | Applies narrowly: selling deactivated SIMs only. The retailer does **not** collect or keep subscriber IDs (the PTE/telco does). There is a penalty risk for selling registered or stolen SIMs. |
| RA 9474 Lending / RA 8556 Financing | Applies only if the entity lends money or discounts or buys receivables. Self-financing its own goods on installment is the grey zone. **BLOCKED**: needs legal opinion. |
| SEC MC 18-2019 debt collection | Applies only if SEC-registered LC/FC (or its collection agent). Adopting it anyway is the recommended stricter practice. |
| Truth in Lending Act RA 3765 | Applies to installment sales with a finance charge (§3 definitions verified) |
| NPC Circular 20-01 / 2022-02 (loan-related processing) | Applies to lenders. Its reach to in-house installment sellers was not verified. |
| NPC Circular 2024-02 (CCTV) | Applies wherever CCTV is used. There is no fixed retention period, so set it by documented purpose. |
| CISA RA 9510 / CIC | Applies only if the entity is a financing/lending company, or the CIC treats it under the §3.10 catch-all. The enterprise is not named. UNVERIFIED for a pure retailer. |
| BSP Circ. 982 / 1140 | Does not apply (not a BSP-supervised financial institution). **UNVERIFIED**: not fetched. |
| Hotel Code 1987 / DOT guest register | Applies to the hotel: a guest register with ID details and a guest signature. Retention period UNKNOWN. |
| Consumer Act / DTI sales promo permits | Applies: promos need permits and a winners list with addresses goes to DTI. The 2-year retention figure is UNVERIFIED. |
| Internet Transactions Act RA 11967 | Applies only if selling online (own site, social commerce or marketplace) |
| Senior (RA 9994) / PWD (RA 10754) discounts | Applies to restaurant, hotel and retail: a separate sales record with the name and ID number |
| AMLA (RA 9160 / 11521) | Does not apply to motorcycle, appliance or phone dealers (not covered persons). It applies only if the enterprise does real-estate development or brokerage. |
| PCI DSS | Applies contractually via the acquirer or payment provider if cards are accepted. No BSP rule found that puts it on merchants directly. |

---

## 1. SIM Registration Act (RA 11934) and IRR — retailer obligations

### Takeaway
Registration, the SIM Register and retention of subscriber data belong to the Public Telecommunications Entity (PTE/telco). A phone retailer that resells SIMs must sell them in a **deactivated** state. It has no statutory duty to collect or keep buyer IDs. Its exposure is the penal provisions on selling registered or stolen SIMs, and the DPA if it voluntarily assists with registration.

### Cited Findings
- End-users "shall be required to register their SIMs with PTEs as a pre-requisite to the activation thereof." Registration is with the PTE, not the seller (§4) — [RA 11934, LawPhil](https://lawphil.net/statutes/repacts/ra2022/ra_11934_2022.html)
- SIMs sold by "the PTEs, its agents, resellers, or any entity shall be in a deactivated state" (§4). The Act mentions no seller-side buyer registry; the only database is the PTE's SIM Register (§6) — [RA 11934, LawPhil](https://lawphil.net/statutes/repacts/ra2022/ra_11934_2022.html)
- Registration data is "absolutely confidential", with exceptions for disclosure required by law, a court order, or the subscriber's written consent (§9) — [RA 11934, LawPhil](https://lawphil.net/statutes/repacts/ra2022/ra_11934_2022.html)
- The PTE retains data for 10 years after the end-user deactivates (§10) — [RA 11934, LawPhil](https://lawphil.net/statutes/repacts/ra2022/ra_11934_2022.html)
- Penalties, from the same source ([RA 11934, LawPhil](https://lawphil.net/statutes/repacts/ra2022/ra_11934_2022.html)):
  - **§11(b)/(c):** PTEs, their agents or employees who disclose data: P500,000–P4,000,000. The same applies to disclosure through negligence.
  - **§11(f):** sale of stolen SIMs by "PTEs, its agents, resellers, or any entity": 6 months–2 years and/or P100,000–P300,000. For corporations, the penalty falls on responsible officers.
  - **§11(g):** selling or transferring a registered SIM without complying with registration: 6 months–6 years and/or P100,000–P300,000.
- The IRR is NTC MC 001-12-2022. It requires PTEs to submit a verified list of authorized dealers and agents to the NTC quarterly (secondary summary) — [Mondaq](https://mondaq.com/telecoms-mobile-cable-communications/1319388/registration-of-sim-cards-mandated-under-2022-law); [Manila Bulletin](https://mb.com.ph/2022/12/12/ntc-releases-rules-and-regulations-of-sim-registration-law)
- The NPC warned that registration should not be left to retailers who may lack the capacity to secure data (secondary) — [Mondaq](https://mondaq.com/telecoms-mobile-cable-communications/1319388/registration-of-sim-cards-mandated-under-2022-law)

### Inferences
- **CAS impact:**
  - Classify SIMs as serialized inventory. Record the ICCID/serial, and the MSISDN if known, with an "activation state at sale" attribute, to evidence compliance with §4 and §11(g).
  - Do **not** design a field that captures SIM subscriber ID images. Capturing them would make the retailer a PIC for data it has no legal basis to hold.
  - If the enterprise is an authorized dealer or agent of a telco, its dealer agreement may impose extra duties. Treat those as contractual: they are not covered here.
- If staff "assist" customers to register in-store, they handle §9-confidential data as an agent. The §11(b) penalty expressly reaches "agents". Treat any such workflow as Tier-4 / NPC-sensitive.

### Gaps
- IRR (NTC MC 001-12-2022) full text not fetched (jur.ph returned 429); retailer/dealer duties in the IRR are UNVERIFIED.
- **Court challenge:** the Supreme Court denied a TRO in April 2023 against RA 11934. Petitioners included the National Union of Journalists, raising free-speech and privacy grounds. The SC required respondents (government and telcos) to comment instead of halting enforcement — [Inquirer](https://newsinfo.inquirer.net/1760892/sc-junks-plea-to-stop-implementation-of-sim-registration-act); [Philstar](https://www.philstar.com/headlines/2023/04/25/2261552/sc-rejects-request-pause-sim-registration)
- **Deadline:** the government extended the registration deadline by 90 days in April 2023 — [Inquirer](https://newsinfo.inquirer.net/1757857/as-sim-card-registration-deadline-nears-what-happens-next)
- **Merits decision:** none was found as of Nov 2026.
- **Amendments:** none were confirmed. The PNP-ACG has pushed for amendments (ownership limits, mandatory National ID), but enactment is not confirmed — [Batas Natin news](https://batasnatin.com/news/the-pnp-acgs-push-for-legislative-amendments-highlights-the-widening-gap-between)

---

## 2. In-house installment sales vs lending/financing company registration; SEC MC 18-2019, MC 10-2019; Truth in Lending; CISA/CIC

### Takeaway
A retailer selling its **own** goods on installment is not expressly made a lending or financing company. But the Supreme Court has held that a seller without SEC authority could not "self-finance" installment accounts as a financing company. Whether in-house financing needs RA 8556 or RA 9474 registration is therefore a legal question to escalate (BLOCKED for the CPA/counsel). If the entity is SEC-registered as an LC/FC, SEC MC 18-2019 (no contacting the contact list beyond co-makers/guarantors) and CIC submission duties apply directly. The Truth in Lending disclosure records likely apply in any case.

### Cited Findings
- **Financing company (RA 8556):** a corporation "primarily organized" to extend credit facilities to consumers and enterprises by direct lending, discounting or factoring commercial papers or receivables, or by financial leasing — [RA 8556, ChanRobles](https://laws.chanrobles.com/republicacts/86_republicacts.php?id=8414); [SEC copy](https://appointment.sec.gov.ph/wp-content/uploads/2019/11/1998Law_RA8556.pdf)
- **Lending company (RA 9474):** a corporation granting loans from its own capital funds or from funds sourced from regulated credit institutions. RA 9474 states that RA 3765 (Truth in Lending) and RA 7394 (Consumer Act) apply where not in conflict (secondary summary; the primary PDF returned 403) — [jur.ph summary](https://jur.ph/law/summary/lending-companies-establishment-operation-regulation-act)
- **IHMI SC decision (G.R. L-53623, 1990):** the seller "had no authority and power to self-finance the accounts resulting from its sales in installment of its product since it is not a financing company and had no authority from the Securities and Exchange Commission." The "financing charge" was held to be interest on the deferred price — [ChanRobles](https://chanrobles.com/scdecisions/jurisprudence1990/mar1990/gr_l_53623_1990.php)
- The SC has recharacterized purported financial leases as installment sales of movables or as simple loans with security, so a contract's label does not control — [ACCRALAW](https://accralaw.com/?p=17775)
- **SEC MC 18-2019 (unfair debt collection, FCs/LCs):**
  - It prohibits contacting persons in the borrower's contact list other than named guarantors or co-makers, "notwithstanding the borrower's consent". It also prohibits threats, profanity, false representation and contact before 6 a.m. or after 10 p.m. (unless the account is more than 15 days past due or the borrower consents) — [Grant Thornton](https://www.grantthornton.com.ph/insights/articles-and-updates1/tax-notes/prohibition-on-unfair-debt-collection-practices-of-financing-companies-lending-companies/); [SunStar](https://www.sunstar.com.ph/cebu/business/prohibition-on-unfair-debt-collection-practices-of-financing-companies-lending-companies)
  - It extends to third-party collection service providers, and the FC/LC remains ultimately responsible — [BusinessWorld](https://www.bworldonline.com/?p=249677)
  - Effectivity is reported as 7 or 8 Sept 2019 (sources differ) — [Grant Thornton](https://www.grantthornton.com.ph/insights/articles-and-updates1/tax-notes/prohibition-on-unfair-debt-collection-practices-of-financing-companies-lending-companies/); [BusinessWorld](https://www.bworldonline.com/?p=249677)
  - Enforcement: Familyhan Credit's certificate of authority was revoked. HC Consumer Finance was fined P50,000, with the report also citing **SEC MC 5 s.2023**, which treats the same conduct as abusive — [Inquirer](https://business.inquirer.net/?p=595807); [ACCRALAW](https://accralaw.com/?p=7221)
- **CISA (RA 9510) / CIC Circular 2015-01 §3** covers "entities providing credit facilities":
  - banks and quasi-banks;
  - IC-supervised insurers and MBAs;
  - credit card companies;
  - **financing companies**;
  - trust entities;
  - investment houses;
  - microfinance NGOs;
  - government lending institutions;
  - lending cooperatives;
  - **§3.10 "other entities providing credit facilities"**.

  Retailers and installment sellers are **not named**. "Credit facility" covers "any loan, credit line, guarantee, ... or other form of financial accommodation or credit." — [CIC Circular 2015-01, Lawyerly](https://dev.lawyerly.ph/laws/69819)
- CIC 2015-01 obligations, from the same source ([Lawyerly](https://dev.lawyerly.ph/laws/69819)):
  - **§4.1:** a Submitting Entity must inform its borrowers in writing that it submits their credit data.
  - **§4.6:** it must submit basic credit data of all borrowers monthly, no later than the 5th day of the month.
- Installment data is the largest category in the CIC database: 72.4M installment records vs 23.3M credit card records (2021 figure, secondary) — [BusinessWorld](https://www.bworldonline.com/banking-finance/2021/08/23/390714/cic-streamlines-registration-process-for-databases-submitting-entities)
- **Truth in Lending Act (RA 3765):**
  - **§3(4) "Creditor":** "any person engaged in the business of extending credit" who, as a regular practice, sells property "on a time, credit, or installment basis" and requires a finance charge.
  - **§3(2) "Credit":** includes "any conditional sales contract" and any sale "where part or all of the price is payable subsequent to the making of such sale."
  - **§4:** requires a "clear statement in writing" "prior to the consummation of the transaction", covering cash price, down payment, amount financed, and the finance charge in pesos and centavos and as a simple annual rate on the outstanding balance.
  - **§6 penalties:** civil, the greater of P100 or twice the finance charge, capped at P2,000 per transaction, with suit within 1 year. Criminal, a fine and 6 months–1 year imprisonment for willful violation.
  - **Conclusion:** RA 3765 **applies** to in-house installment sales that carry a finance charge, whether or not the seller is an LC/FC.

  Source: [RA 3765, LawPhil](https://lawphil.net/statutes/repacts/ra1963/ra_3765_1963.html)
- **SEC MC numbering:**
  - The task's "SEC MC 10-2019" appears to be mis-cited. SEC **MC 10 s.2021** is the moratorium on new online lending platforms (from 5 Nov 2021). **MC 19 s.2019** covers OLP registration and disclosure. **MC 18 s.2019** is the debt-collection rule.
  - The SEC issued a draft circular (12 March 2026) proposing to bar online lenders from scraping contact lists and social-media contacts, and moved to lift the OLP moratorium. Finalization is not confirmed.

  Sources: [Respicio commentary](https://www.respicio.ph/commentaries/sec-registration-of-online-lending-apps-in-the-philippines); [Newsbytes 2026-03-14](https://newsbytes.ph/2026/03/14/sec-moves-to-lift-moratorium-on-online-lending-platforms/); [Manila Times](https://manilatimes.net/2021/11/10/business/top-business/sec-halts-registration-of-online-lending-platforms/1821617)
- **NPC Circular 20-01** (Guidelines on processing personal data for loan-related transactions, amended by **NPC Circular 2022-02**) bars online lenders from harvesting borrowers' phone and social-media contact lists. The NPC press page returned 403 and was not read; the circular PDF is linked — [NPC Circular 2022-02 PDF](https://privacy.gov.ph/wp-content/uploads/2023/05/NPC-Circular-No.-2022-%E2%80%93-02-Amending-20-01-Loan-Related-Transactions.pdf); [Manila Bulletin](https://mb.com.ph/2020/10/20/online-lenders-barred-from-harvesting-borrowers-info); [FinTech Alliance repost of NPC release](https://fintechalliance.ph/online-lenders-barred-from-harvesting-borrowers-phone-and-social-media-contact-list-says-privacy-commission/)
- CIC Circular 2023-04 sets compliance guidelines for all submitting entities, with extensions in Circular 2024-01 — [CIC 2024-01 PDF](https://www.creditinfo.gov.ph/sites/default/files/CIC%20Circular%20No.%202024-01_Further%20Extension%20of%20the%20period%20to%20Comply%20with%20the%20Initial%20Compliance%20Stages%20in%20Accordance%20with%20CIC%20Circular%20No.%202023-04%20or%20the%20Implementing%20Guidelines%20for%20the%20Compliance%20of%20All%20Subm.pdf)

### Inferences
- **Decision fork for the CAS (do not guess, record as BLOCKED):**
  - **(a) Pure in-house installment of own goods, no cash loans, receivables not sold:** the SEC registration risk is uncertain under IHMI. Counsel must confirm.
  - **(b) The group has, or forms, an SEC-registered FC/LC (e.g., a captive motorcycle financing arm):** RA 8556/9474, SEC MC 18-2019, SEC online-lending circulars (MC 19-2019, MC 10-2021, if online), NPC Circular 20-01/2022-02, and CIC submission all apply to that entity's data.
  - **(c) Receivables are discounted or sold to a third-party financing company:** the financier, not the retailer, is the CIC submitting entity. The retailer must still share borrower data under a DPA-compliant data-sharing agreement.
- **Data classification consequences, regardless of fork:**
  - customer contact lists and references/co-makers are Restricted;
  - the CAS collections module should store only designated co-makers/guarantors as contactable parties;
  - collection-contact timestamps should be logged, so the 6 a.m.–10 p.m. rule can be evidenced. Adopt this as a stricter internal rule even if MC 18-2019 does not bind.
- **Truth in Lending, now verified:**
  - Each installment contract needs a retained §4 disclosure statement with peso finance charge and simple annual rate, produced before signing.
  - The CAS should generate it from the amortization engine (Tier 3 money computation) and keep it immutable.
  - RA 3765 states no retention period. The civil suit period is 1 year; the 10-year BIR books retention is the practical floor for contract and receivable records (BLOCKED for CPA/counsel confirmation).
- **NPC Circular 20-01/2022-02** is a DPA rule, not an SEC rule. Whether it reaches only lending/financing companies or any entity in "loan-related transactions" (possibly including in-house installment credit) was **not verified**: read the circular's scope clause.
- CIC §4.1 borrower notice plus monthly submission would require the CAS to export credit data in the CIC format. Build this only if fork (b) applies or CIC confirms §3.10 coverage.

### Gaps
- RA 9474 primary text (exclusions, penalties) was not retrieved (Senate PDF returned 403). I could not confirm whether it excludes sellers financing their own goods.
- No "SEC MC 10-2019" on OLPs was found; see the numbering note above. Online lending rules are relevant only if loans are offered via an app.
- The status of the March 2026 SEC draft OLP circular is unknown.
- No CIC ruling found on whether retail installment sellers fall under §3.10. Recommend a written query to the CIC.

---

## 3. BSP Circular 982 (IT risk) / BSP Circular 1140

### Takeaway
These circulars bind BSP-Supervised Financial Institutions (BSFIs). A retailer, hotel or SEC-registered lending/financing company is not a BSFI. **Does not apply.** Scope for Circular 982 is confirmed by secondary sources; Circular 1140 is UNVERIFIED. They are useful only as voluntary benchmarks.

### Cited Findings
- Circular 982 (2017) sets enhanced information-security guidelines for **BSP-Supervised Financial Institutions (BSFIs)**. It requires BSFIs to establish robust IT governance and cybersecurity controls — [ACCRALAW](https://accralaw.com/?p=1308); [ADB LPR summary](https://lpr.adb.org/resource/enhanced-guidelines-information-security-management-bangko-sentral-ng-pilipinas-circular); [ADB copy of C982](https://lpr.adb.org/sites/default/files/2024-05/philippines-c982.pdf)
- Circular 808 is the companion technology-risk framework; 982 covers information security — [BusinessWorld](https://www.bworldonline.com/?p=184209)
- Circular 1140 (2022, IT risk management): no source retrieved. Its scope is assumed to be BSFIs as well (UNVERIFIED).

### Inferences
- An SEC-registered financing company is regulated by the SEC, not the BSP, unless it holds a quasi-banking licence (in which case CIC §3.1 already treats it like a bank, per [CIC 2015-01](https://dev.lawyerly.ph/laws/69819)). So even fork 2(b) would not trigger BSP 982/1140. UNVERIFIED.
- If the enterprise accepts e-wallet or bank payments, the BSP rules bind the partner bank or EMI. They may flow down contractually, so check merchant agreements.

### Gaps
- BSP Circ. 982 (2017) and 1140 (2022) scope clauses not verified. Confirm "applies to BSFIs" on bsp.gov.ph.

---

## 4. Hotel guest registration

### Takeaway
**Applies to the hotel.** The 1987 Hotel Code (DOT) requires a guest register recording identity details, including an ID, signed by the guest or authenticated by thumbprint. The NPC cautions against photographing IDs without a lawful basis. I found no national PNP rule; local ordinances may add requirements. The retention period was not found.

### Cited Findings
- **Hotel Code 1987:** each registration entry must be signed by the guest, or authenticated by the right thumbprint if the guest cannot write. Data to record (secondary summary):
  - full name;
  - ID;
  - origin;
  - address;
  - stay duration;
  - occupation;
  - nationality;
  - arrival time.

  Sources: [jur.ph summary](https://jur.ph/law/summary/hotel-code-1987-guidelines-and-regulations); [jur.ph facts](https://jur.ph/law/facts/hotel-code-1987-guidelines-and-regulations)
- DOT accreditation rules for motels require a registry with full name, address, and residence certificate or valid ID details — [jur.ph, accreditation rules](https://jur.ph/law/summary/rules-and-regulations-to-govern-the-accreditation-of-tourism-related-establishments)
- **Penalty (Hotel Code, secondary):** P75 per day of delay, capped at P1,500, after which the DOT may suspend the registration certificate and licence — [jur.ph](https://jur.ph/law/summary/hotel-code-1987-guidelines-and-regulations)
- The NPC warned that establishments photographing clients' IDs pose breach risks, and that collection generally requires consent or another DPA basis — [Philstar](https://philstar.com/headlines/2023/08/06/2286615/businesses-taking-photos-clients-ids-endangers-data-npc)
- Current DOT accreditation standards: DOT AO 2021-004 — [UP Law PDF](https://law.upd.edu.ph/wp-content/uploads/2022/06/DOT-Administrative-Order-No-2021-004.pdf) (not read in detail)

### Inferences
- **CAS classification:**
  - Store the guest register as Confidential personal data: ID type and number, not an image, unless a specific rule requires a copy.
  - The legal basis is "compliance with legal obligation" (DPA §12(c)) for the Hotel Code fields only.
  - Folio and city-ledger data are separate, financial-record data, and fall under the 10-year BIR retention.
- **Guest register retention:** UNKNOWN. Record it as BLOCKED until the DOT rule or LGU ordinance is identified. Do not default to the folio's 10 years without a basis.

### Gaps
- No PNP or national rule found. LGU ordinances (e.g., Manila, Cebu) were not searched.
- The 1987 Hotel Code primary text and any later DOT amendment of the register requirement were not verified.
- Foreign-guest reporting to the Bureau of Immigration was not researched.

---

## 5. Consumer Act (RA 7394), DTI sales promos, warranties; Internet Transactions Act (RA 11967)

### Takeaway
**Promos apply:** DTI (or FDA/BFAD for food, drugs and cosmetics) permits are needed for sales promotions. Permits require submitting the final winners list with addresses and proof of prize award. The often-cited 2-year promo-file retention is UNVERIFIED. **RA 11967 applies only if the enterprise sells online.** It has been fully enforceable since 20 June 2025 and puts primary liability on online merchants and e-retailers, who must make disclosures and provide redress.

### Cited Findings
- DTI Fair Trade lists the promotion types that need permits — [DTI FTG](https://fairtrade.dti.gov.ph/?p=3803)
- **DAO 02-10:** the sponsor must provide a winners list with contact details. The DTI representative verifies participants and winners (law-firm summary) — [jur.ph, addenda to DAO 2 s.1993](https://jur.ph/law/summary/addenda-to-department-administrative-order-no-2-series-of-1993-or-the-rules-and-regulations-implementing-republic-act-no-7394-otherwise-known-as-the-consumer-act-of-the-philippines-particularly-chapter-vi-thereof-on-sales-promoti)
- Actual 2026 DTI permit conditions require that the "final list of winners and proof of awarding of prize/s shall be submitted to DTI-FTEB", and a "list of winners and their corresponding addresses and prizes" — [Samsung PH DTI permit (2026)](https://images.samsung.com/is/content/samsung/assets/ph/offer/2026/promo-mechanics/q4-2026-trade-up-dti.pdf); [Samsung Rewards DTI](https://images.samsung.com/is/content/samsung/assets/ph/offer/2026/promo-mechanics/compiled-samsung-rewards-dti.pdf)
- A blog commentary claims the promo file should be kept for 2 years: mechanics, permit, winners list, claim forms, tax filings and proof of prize release. **UNVERIFIED secondary** — [Respicio](https://www.respicio.ph/commentaries/prize-claim-rules-for-promotional-lucky-spin-philippines)
- **RA 11967 IRR:**
  - The IRR is JAO 24-03 (2024), adopted 24 May 2024 — [Baker McKenzie](https://insightplus.bakermckenzie.com/bm/consumer-goods-retail_1/philippines-implementing-rules-of-the-internet-transactions-act-issued); [Digital Policy Alert](https://digitalpolicyalert.org/event/23485-adopted-implementing-rules-and-regulations-of-the-internet-transactions-act-of-2023-republic-act-no-11967)
  - The transitory period ended 20 June 2025, after which the Act became fully enforced — [SunStar](https://www.sunstar.com.ph/davao/dti-begins-full-enforcement-of-e-commerce-law-liability-rules-2); [Tribune](https://tribune.net.ph/2025/06/29/dti-starts-e-commerce-laws-full-enforcement)
- **RA 11967 merchant duties:**
  - online merchants must disclose price, brand, description, condition and seller contact details;
  - they must ensure delivery per the transaction terms;
  - they must maintain internal redress mechanisms;
  - primary liability rests with e-retailers and online merchants;
  - an Online Business Database lists platforms and merchants;
  - the E-Commerce Bureau receives complaints.

  Sources: [NDV Law](https://ndvlaw.com/regulations-affecting-e-marketplaces-online-or-digital-retailers-and-stores-under-the-internet-transactions-act-of-2023/); [Forvis Mazars](https://www.forvismazars.com/ph/en/insights/corporate-secretarial-alerts/internet-transactions-act-of-2023)

### Inferences
- **Promo participant data** (entry forms, raffle coupons, customer lists) is personal data collected for a specific purpose. Reusing it for marketing needs a separate DPA consent. The winners list (name, address, prize) must be producible to the DTI.
- Prizes may also carry tax: 20% final tax on prizes above P10,000 is a common rule (UNVERIFIED here). Route that to cas-ph-tax-bir-compliance.
- **Warranty records** (serial/IMEI/engine-chassis number, buyer, sale date, claim history) support RA 7394 warranty obligations. The specific warranty-record retention period was not found (gap).
- **If selling online:** keep order, disclosure and complaint/redress records per transaction. The retention period under JAO 24-03 is UNKNOWN.

### Gaps
- DAO 10-02 s.2010 and RA 7394 IRR primary texts were not fetched. The promo retention period and the warranty card/record rules are unverified.
- The JAO 24-03 record-keeping clause was not found.

---

## 6. Senior citizen (RA 9994) and PWD (RA 10754) discount records

### Takeaway
**Applies to every outlet granting the discount:** restaurant, hotel, and retail where the item qualifies. BIR rules require a **separate and accurate record of sales** with the beneficiary's name and ID number, gross sales, discount, date and invoice number. Without it, the discount is not deductible. RR 7-2010 lists no TIN or signature. Signatures for online purchases (RR 10-2015) were replaced by ID numbers (RR 8-2023, secondary).

### Cited Findings
- **RR 7-2010 §7(6):** the record must include:
  - the name of the senior citizen;
  - OSCA ID;
  - gross sales/receipts;
  - sales discount granted;
  - dates of transactions;
  - invoice numbers.

  §7(2) requires the gross price and discount to be shown separately on the OR/SI. §10 requires the POS machine tape to segregate exempt from taxable sales. TIN, signature and retention period are **not** stated (retention defers to the Tax Code) — [RR 7-2010, Lawyerly](https://dev.lawyerly.ph/laws/55830)
- RMC 38-2012 Q&A confirms the separate record of sales, and that the invoicing requirements of RR 16-2005 §4.113-1 still apply — [Davao City OSCA reproduction of RMC 38-2012](https://seniorcitizen.davaocity.gov.ph/index.php/republic-act-9994-page-4)
- **RR 5-2017 (PWD):** the PWD's name and PWD ID card must appear in the required record of sales for the discount to be deductible (secondary) — [Philstar](https://www.philstar.com/business/2017/07/03/1716081/persons-disability-tax-benefits-and-privileges/amp/)
- **RR 8-2023:** for online and app purchases, the signature requirement from RR 10-2015 is replaced by the SC/PWD ID card number (secondary) — [QNE](https://www.qne.com.ph/?p=12802); RR 10-2015 — [Lawyerly](https://dev.lawyerly.ph/laws/91865)
- The DSWD says failure to present the OSCA ID alone is not a ground to deny the discount; other government IDs showing age are accepted — [DSWD](https://old.dswd.gov.ph/?p=6657); [Inquirer](https://newsinfo.inquirer.net/256716/senior-citizens-law-clarified)

### Inferences
- **CAS data elements** for the discount sub-ledger:
  - beneficiary type (SC/PWD);
  - full name;
  - ID type and number;
  - issuing LGU (optional);
  - invoice number;
  - date;
  - gross amount;
  - VAT-exempt amount;
  - discount;
  - net.
- Do not store ID images by default (NPC caution in §4).
- **Retention:** these are part of the books and supporting records. Use the general BIR retention of 10 years, citing RR 17-2013 as amended (owned by the cas-ph-tax-bir-compliance research, not verified here).
- **Classification:** Confidential personal data. A PWD record **implies a disability**, which is health-related **sensitive personal information** under DPA §3(l), so use stricter access control. This inference was not verified with the NPC.

### Gaps
- RR 5-2017 and RR 8-2023 primary texts were not fetched.
- Whether in-store purchases still require a signature on a log was not confirmed (some LGU/DTI joint guidelines on basic necessities purchase booklets exist; UNVERIFIED).

---

## 7. AMLA (RA 9160 as amended by RA 11521) — are vehicle dealers covered?

### Takeaway
RA 11521 (2021) added **real estate developers and brokers** and **POGOs and their service providers** as covered persons. Motor vehicle dealers appear only in a 2023 House bill (HB 8729), which I could not confirm as enacted. **Does not apply** to a motorcycle, appliance or phone dealer, absent a new law. It would apply only if the group develops or brokers real estate.

### Cited Findings
- RA 11521 §3(a), as amended: item (9) "Real estate developers and brokers"; item (10) "Offshore gaming operators, as well as their service providers ..." — [RA 11521, LawPhil](https://lawphil.net/statutes/repacts/ra2021/ra_11521_2021.html)
- Secondary summaries confirm the additions of real estate developers/brokers and POGOs — [World Law Group](https://theworldlawgroup.com/amendments-to-the-anti-money-laundering-act); [Batas Natin](https://batasnatin.com/doctrine/commercial-amla-RA-11521-2021-amendments)
- **RA 10365 (2013) §3(a) lists:**
  - BSP-supervised institutions;
  - IC-supervised entities;
  - SEC-supervised securities and investment entities, in item (3), including "(iii) other entities administering or otherwise dealing in currency, commodities or financial derivatives";
  - **jewelry dealers in precious metals and in precious stones, for transactions above P1,000,000** (items 4–5);
  - company service providers;
  - persons managing client money or assets.

  **Motor vehicle and appliance dealers are not listed.** Financing or lending companies are not named expressly. Whether they fall under the SEC item is not stated on that page — [RA 10365, LawPhil](https://lawphil.net/statutes/repacts/ra2013/ra_10365_2013.html)
- RA 10365 also requires covered persons to report covered and suspicious transactions to the AMLC within 5 working days — [RA 10365, LawPhil](https://lawphil.net/statutes/repacts/ra2013/ra_10365_2013.html)
- HB 8729 (19th Congress) proposed adding motor vehicle dealers, art dealers and others as covered persons. Enactment was not confirmed — [HB 8729](https://docs.congress.hrep.online/legisdocs/basic_19/HB08729.pdf)

### Inferences
- With no coverage, there is no AMLC CTR/STR or 5-year AMLA record-keeping duty for the dealerships. KYC on installment buyers is a credit-risk choice, not an AMLA duty.
- If a financing arm under fork 2(b) exists, check whether SEC-supervised FCs/LCs are covered persons. My UNVERIFIED recollection is that RA 10365 lists entities "supervised or regulated by the SEC". If so, AMLA KYC and 5-year retention would apply to that entity.

### Gaps
- Items (1)–(8) of §3(a) were not visible on the fetched page. The 5-year record-keeping rule (§9(b)) was not verified in this pass.
- HB 8729 status as of Nov 2026: unknown.

---

## 8. CCTV and payment cards (PCI DSS; BSP merchant rules)

### Takeaway
**CCTV applies** to stores, the hotel, restaurant, commissary and warehouses. NPC Circular 2024-02 (effective 27 Aug 2024) updates NPC Advisory 2020-04. There is no fixed retention period: keep footage only as long as the documented purpose needs it, and not based on storage capacity. **PCI DSS applies contractually** via the acquirer or payment provider. No BSP rule found imposes PCI DSS directly on merchants. BSP Circular 1198 (2024) regulates merchant *acquirers* (OPS licensing), not merchants.

### Cited Findings
- **NPC Advisory 2020-04** (16 Nov 2020): "There is no specific or fixed minimum or maximum retention periods for CCTV footage". Retention runs only as long as necessary for the purpose. It must not be based on storage capacity, and must be documented in the CCTV policy — [Baker McKenzie](https://insightplus.bakermckenzie.com/bm/data-technology/philippines-ctv-use-guidelines-issued-by-the-philippine-national-privacy-commission); [NPC release](https://privacy.gov.ph/?p=11593)
- **NPC Circular 2024-02** (CCTV Systems) modifies Advisory 2020-04, effective 27 Aug 2024. One analysis says it did not expressly repeal the advisory — [NPC Circular 2024-02 PDF](https://privacy.gov.ph/wp-content/uploads/2024/08/NPC-Circular-No.-2024-02-CCTV-Systems.pdf); [Baker McKenzie](https://insightplus.bakermckenzie.com/bm/data-technology/philippines-updated-framework-issued-on-the-use-of-closed-circuit-television-systems); [Global Compliance News](https://www.globalcompliancenews.com/2024/09/03/philippines-updated-framework-issued-on-the-use-of-closed-circuit-television-systems)
- **BSP Circular 1198 (2024):** an OPS engaged in merchant acquisition must obtain a BSP licence — [Grant Thornton](https://www.grantthornton.com.ph/technical-alerts/accounting-alert/2024/regulatory-framework-for-merchant-payment-acceptance-activities/); [BusinessWorld](https://www.bworldonline.com/banking-finance/2024/07/22/609277/central-bank-approves-framework-for-merchant-payment-acceptance)
- **Payment provider (Maya) merchant guideline:** "all merchants that accept cards and/or are involved with the processing, transmitting, or storing of card data must comply with PCI DSS" — [Maya developers](https://developers.maya.ph/docs/pci-dss-merchants-guideline)
- **BSP Circular 1003** (under RA 10870, the Credit Card Industry Regulation Law) governs bank credit card issuers and acquirers, not merchants — [jur.ph](https://jur.ph/law/summary/guidelines-on-the-establishment-and-operations-of-credit-card-issuers-to-implement-republic-act-no-10870-or-the-philippine-credit-card-industry-regulations-law)

### Inferences
- Design principle, consistent with the cas-security-observability skill: the CAS should never store a PAN, CVV or track data. It should keep only the terminal approval code, masked last-4 digits and acquirer reference. That removes most PCI scope from the CAS.

### Gaps
- I did not read NPC Circular 2024-02's specific retention, signage or access-request clauses directly. Read the PDF before encoding CCTV retention rules.
- I could not confirm whether BSP Circular 1198 imposes card-data security obligations that acquirers flow down to merchants.
- The CAS would be in scope only if it links CCTV to transactions (e.g., cashier-session evidence). CCTV footage itself is normally outside the CAS.
