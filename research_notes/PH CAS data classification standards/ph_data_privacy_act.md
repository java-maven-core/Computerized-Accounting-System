# Philippine Data Privacy Act (RA 10173), 2016 IRR and NPC Circulars: personal-data inputs for the CAS data-classification scheme

Research date: 2026-11-20. Primary texts actually read: RA 10173 (Lawphil copy), 2016 IRR (privacy.gov.ph HTML), NPC Circular 2022-04 (NPC PDF), NPC FAQ on Circular 2023-06 (NPC PDF), NPC breach-management infographic (NPC PDF), NPC Advisory 2024-04 on AI (NPC PDF). privacy.gov.ph blocks automated fetches (HTTP 403) on HTML pages. PDFs were retrieved with curl. **Not read in full text: NPC Circular 16-03, NPC Circular 2023-06 body, any advisory opinion.** Anything that depends on them is marked UNVERIFIED.

## Q1. Statutory definitions (RA 10173 Sec. 3) and SPI status of specific CAS data items

### Takeaway
RA 10173 Sec. 3(l) makes **marital status (civil status) and age** SPI under (l)(1), **health data** (including PWD-related health information) SPI under (l)(2), and **government-issued identifiers peculiar to an individual** ("social security numbers ... and tax returns") SPI under (l)(3). The statute does not name TIN, PhilHealth or Pag-IBIG numbers, but the "includes, but not limited to" wording places them in (l)(3). The statute does **not** list salary as SPI, so salary is ordinary personal information unless context makes it SPI.

### Cited Findings
- Sec. 3(g), verbatim: "*Personal information* refers to any information whether recorded in a material form or not, from which the identity of an individual is apparent or can be reasonably and directly ascertained by the entity holding the information, or when put together with other information would directly and certainly identify an individual." — [RA 10173, Lawphil](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- Sec. 3(k), verbatim: "*Privileged information* refers to any and all forms of data which under the Rules of Court and other pertinent laws constitute privileged communication." The Lawphil copy misprints "Rules" as "Rides". The IRR Sec. 3(q) reads "Rules of Court". — [RA 10173, Lawphil](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html); [IRR, NPC](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- Sec. 3(l), verbatim: "*Sensitive personal information* refers to personal information:
  (1) About an individual's race, ethnic origin, marital status, age, color, and religious, philosophical or political affiliations;
  (2) About an individual's health, education, genetic or sexual life of a person, or to any proceeding for any offense committed or alleged to have been committed by such person, the disposal of such proceedings, or the sentence of any court in such proceedings;
  (3) Issued by government agencies peculiar to an individual which includes, but not limited to, social security numbers, previous or current health records, licenses or its denials, suspension or revocation, and tax returns; and
  (4) Specifically established by an executive order or an act of Congress to be kept classified."
  The Lawphil copy reads "cm-rent", an OCR error for "current". — [RA 10173, Lawphil](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- IRR Sec. 3 defines "personal data" as covering personal information, SPI and privileged information. It defines "personal data breach" as "a breach of security leading to the accidental or unlawful destruction, loss, alteration, unauthorized disclosure of, or access to, personal data transmitted, stored, or otherwise processed." — [IRR, NPC](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- Sec. 4 exclusions, abridged: the Act does not apply to information about current or former government officers and employees that relates to their position, such as "The title, business address and office telephone number of the individual". This is Sec. 4(a)(1)-(2), not 4(b). It has little relevance to a private-sector CAS. — [RA 10173, Lawphil](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- Salary and compensation: a law-firm summary of NPC opinions says compensation data of identifiable officers is personal information, and not SPI by that fact alone. A secondary article cites NPC Advisory Opinion 2017-25: salary is personal information, and disclosing it to co-workers without a lawful basis may be punishable. **AO 2017-25 text UNVERIFIED.** — [Conventus Law / Cruz Marcelo summary](https://conventuslaw.com/report/philippines-when-stockholder-inspection-rights-meet-data-privacy-npc-advisory-opinions-clarify-how-corporations-should-handle-inspection-requests-involving-personal-data/); [lawyer-philippines.com (secondary, low credibility)](https://www.lawyer-philippines.com/articles/payslip-confidentiality-under-data-privacy-act-philippines)
- A search snippet says NPC Advisory Opinion 2024-017 treats employment severance details as SPI. **UNVERIFIED: only the search snippet was seen, not the opinion.** — [NPC AO 2024-017 PDF](https://privacy.gov.ph/wp-content/uploads/2024/12/NPC-Advisory-Opinion-No.-2024-017-Anover-Anover-San-Diego-Primavera-Law-Offices_Redacted.pdf)

### Inferences (mapping to the CAS data items; these are analysis, not quotations)
| Data item | Classification under Sec. 3 | Clause |
|---|---|---|
| TIN | SPI. A government-issued identifier peculiar to an individual; the statute lists SSS numbers as an example. | (l)(3) |
| SSS, PhilHealth, Pag-IBIG/HDMF numbers | SPI. SSS numbers are named in the text; PhilHealth and Pag-IBIG numbers are analogous. | (l)(3) |
| Tax returns | SPI, named expressly. BIR 2316 certificates and withholding records of individuals likely fall here, or at least carry the TIN, which is SPI. | (l)(3) |
| Civil status | SPI ("marital status"). | (l)(1) |
| Age and birth date | SPI ("age"). A birth date reveals age. | (l)(1) |
| Health data, including PWD disability details and medical certificates | SPI ("health", "previous or current health records"). | (l)(2) and (l)(3) |
| PWD ID number and senior-citizen (OSCA) ID number | SPI. Both are issued by government (LGU/NCDA or OSCA) and peculiar to the individual. PWD status also reveals health, and senior status reveals age. | (l)(1)-(3) |
| Driver's licence (e.g. motorcycle buyers) | SPI ("licenses"). | (l)(3) |
| Criminal case or court data | SPI. | (l)(2) |
| Education | SPI. Relevant to HR files. | (l)(2) |
| Salary, bank account, customer credit history, address, phone | Personal information, not SPI per se. Still treat as high-risk; some practitioners treat account numbers as identity-fraud enablers (Sec. 20(f)). | Sec. 3(g) |

- Draft-scheme implication: every item in the SPI rows should map to the highest tier (RESTRICTED). Salary and credit data should be at least CONFIDENTIAL, and arguably RESTRICTED because they enable identity fraud and their disclosure carries Sec. 32 penalties.
- Privileged information (for example lawyer-client communications in collection or legal files) gets the same Sec. 13 regime as SPI.

### Gaps
- No primary NPC advisory opinion that expressly calls the TIN SPI was retrieved. The (l)(3) reading is the standard interpretation, but citing a specific AO would strengthen it. **UNVERIFIED.**
- No NPC opinion was found on whether a senior-citizen or PWD ID number is SPI in a retail-discount context. The analysis above is an inference.

## Q2. Lawful processing: Sec. 12 (personal information) vs Sec. 13 (SPI), and what it means for payroll and customer credit

### Takeaway
Ordinary personal information may be processed on any one of six grounds in Sec. 12, including contract, legal obligation and legitimate interest. SPI is **prohibited** unless one of the Sec. 13 exceptions applies, and Sec. 13 has **no legitimate-interest ground**. Payroll government IDs can rest on "provided for by existing laws" (Sec. 13(b)), because tax, SSS, PhilHealth and HDMF laws require them. Customer SPI in credit files, such as age, civil status and ID numbers, generally needs a statutory basis or specific consent.

### Cited Findings
- Sec. 12 (summary of the Lawphil text): processing of personal information is allowed "unless prohibited by law", and only if at least one condition applies:
  - (a) consent;
  - (b) necessary for a contract with the data subject, or for pre-contract steps the data subject requested;
  - (c) necessary for the controller's legal obligation;
  - (d) vital interests, including life and health;
  - (e) national emergency, public order and safety, or public-authority functions;
  - (f) legitimate interests of the controller or a third party, unless overridden by fundamental rights.

  IRR Sec. 21 restates these, splitting (e) into two items so that legitimate interests becomes (g). It adds that consent must be given "prior to the collection, or as soon as practicable and reasonable". — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html); [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 22 (implementing RA Sec. 13), verbatim in part: "The processing of sensitive personal and privileged information is prohibited, except in any of the following cases: a. Consent is given by data subject ... prior to the processing ...; b. The processing ... is provided for by existing laws and regulations: Provided, that said laws and regulations do not require the consent of the data subject for the processing, and guarantee the protection of personal data; c. ... necessary to protect the life and health of the data subject or another person, and the data subject is not legally or physically able to express his or her consent ...; d. ... lawful and noncommercial objectives of public organizations ...; e. ... medical treatment ...; f. ... necessary for the protection of lawful rights and interests of natural or legal persons in court proceedings, or the establishment, exercise, or defense of legal claims, or when provided to government or public authority pursuant to a constitutional or statutory mandate." — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 20(b)(1): in the private sector, data sharing needs consent "even when the data is to be shared with an affiliate or mother company". — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)

### Inferences
- **Payroll.** TIN, SSS, PhilHealth and HDMF numbers, and compensation tax data, are processed under Sec. 13(b) or 13(f), because statutes require them. Salary is processed under Sec. 12(b) (employment contract) and 12(c) (legal obligation). Employee health or PWD data used for benefits needs a statutory basis or specific consent.
- **Customer credit (installment sales).** Contract (Sec. 12(b)) covers ordinary personal information. SPI collected for credit checks, such as age, civil status and ID numbers, does **not** have a legitimate-interest route. Each SPI field needs either a specific statute or specific, prior, purpose-bound consent. Collections and repossession files may rely on Sec. 13(f) (establishment or defense of legal claims).
- **Multi-company group.** Sharing customer or employee data across the group's legal entities (retail, hotel, logistics) is "data sharing" under IRR Sec. 20 and needs consent or a lawful basis. The scheme should tag personal data by owning legal entity (PIC).

### Gaps
- The specific statutes that supply the Sec. 13(b) basis (NIRC/BIR rules, SSS Law RA 11199, UHC Act, HDMF Law, RA 9994 for seniors, RA 10754 for PWDs) were not verified in this pass.

## Q3. Required security measures: IRR Rule VI, NPC Circular 16-01 and NPC Circular 2023-06

### Takeaway
IRR Rule VI (Secs. 25-29) requires organizational, physical and technical measures, and Sec. 28(g) expressly lists "Encryption of personal data during storage and while in transit". **NPC Circular 16-01 applied only to government agencies and has been repealed by NPC Circular 2023-06**, which covers the government and the private sector. Circular 2023-06 took effect **30 March 2024**, with a one-year compliance window per secondary sources.

### Cited Findings
- IRR Sec. 25: PICs and PIPs "shall implement reasonable and appropriate organizational, physical, and technical security measures". The measures shall aim to maintain "the availability, integrity, and confidentiality of personal data". — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 26 (organizational measures):
  - (a) designate a DPO or compliance officer;
  - (b) data protection policies, including privacy by design and by default, and policies that determine "the period of their storage, and their accessibility";
  - (c) **records of processing activities**, covering purpose, categories of data subjects, personal data and recipients, data flow "including the time limits for disposal or erasure", and the security measures in place;
  - the rest of Sec. 26 (processing management, training, confidentiality) was not fully extracted.
  — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 27 (physical measures): monitor and limit access to rooms and workstations; an office layout that provides privacy; clearly defined duties and schedules; policies on "transfer, removal, disposal, and re-use of electronic media"; and protection against disasters and power disturbances. — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 28 (technical measures):
  - (a) a security policy;
  - (b) network safeguards;
  - (c) confidentiality, integrity, availability and resilience;
  - (d) regular monitoring for breaches and vulnerability management;
  - (e) timely restoration of availability;
  - (f) regular testing of the controls;
  - (g) "Encryption of personal data during storage and while in transit, authentication process, and other technical security measures that control and limit access."
  — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 29: the appropriate level of security considers the nature of the data, the risk, the size and complexity of the organization, best practice and cost. — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- RA Sec. 20(e): employees and agents must "operate and hold personal information under strict confidentiality", and the duty survives separation. — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- NPC FAQ on Circular 2023-06, verbatim: "Circular No. 2016-01 pertains to the security of personal data in government agencies and is limited to government agencies ... Circular No. 2023-06 applies to all natural or juridical persons engaged in the processing of personal data within and outside of the Philippines ... Thus, it covers both the government and the private sectors." The FAQ also says: "Circular 2023-06 repeals Circular 16-01 ... adding new sections such as privacy-by-design, privacy-by-default, and business continuity." — [NPC FAQ on Circular 2023-06](https://privacy.gov.ph/wp-content/uploads/2024/12/v12-19-2024_FAQ-NPC-Circular-2023-06_NNJ_JDN.pdf)
- Same FAQ:
  - the Circular was published in the Daily Tribune on 15 March 2024 and "took effect on March 30, 2024" (Sec. 40);
  - access covers both physical and online access (Rule IV);
  - "Merely having a username, password, and approver may not be sufficient";
  - **Sec. 26 "explicitly prohibits the use of fax machines"**;
  - Sec. 27 requires registered mail or courier for physical media;
  - Sec. 4(f) makes personnel training a PIC/PIP responsibility;
  - there is no definition of "high volume of data", and the Circular 2022-04 Sec. 5 thresholds serve as a baseline.
  — [NPC FAQ](https://privacy.gov.ph/wp-content/uploads/2024/12/v12-19-2024_FAQ-NPC-Circular-2023-06_NNJ_JDN.pdf)
- Secondary sources (Baker McKenzie) say Circular 2023-06 requires:
  - a periodically reviewed **Retention Policy** disclosed to data subjects;
  - disposal policies that consider the retention period, the law and contracts;
  - a **Password Policy**;
  - compliance by 30 March 2025. One source says 31 March.
  — [Baker McKenzie via Global Compliance News](https://www.globalcompliancenews.com/2024/04/19/https-insightplus-bakermckenzie-com-bm-data-technology-philippines-minimum-requirements-for-security-of-personal-data-issued-by-the-national-privacy-commission_04032024/)
- A vendor summary says Circular 2023-06 covers acceptable-use policies, secure authentication, mobile-device data deletion, and storage limited to the necessary duration. This is secondary and vendor-sourced. — [Digital Policy Alert](https://digitalpolicyalert.org/change/9243-national-privacy-commission-npc-circular-2023-06-on-security-of-personal-data-in-the-government-and-private-sector); [Thales brief (vendor)](https://cpl.thalesgroup.com/compliance/apac/data-security-compliance-npc-circular-2023-06)
- Related: NPC Circular 2023-05 (Philippine Privacy Mark) references ISO/IEC 27001 and 27701. This is from a search summary only. — [Digital Policy Alert](https://digitalpolicyalert.org/change/9243-national-privacy-commission-npc-circular-2023-06-on-security-of-personal-data-in-the-government-and-private-sector)

### Inferences
- The draft scheme must treat **NPC Circular 16-01 as superseded** and not cite it for the private sector. Cite IRR Rule VI plus NPC Circular 2023-06.
- The IRR's encryption-at-rest and in-transit requirement (Sec. 28(g)) is a baseline for every tier that holds personal data, not only RESTRICTED.
- The fax prohibition, and the rule that a password alone is not sufficient access control, should appear in handling rules for CONFIDENTIAL and RESTRICTED.

### Gaps
- **The Circular 2023-06 body was not read.** Its section-level rules on encryption standards, MFA, logging, backups, cloud, retention and disposal are **UNVERIFIED**.
- A search snippet says the old Circular 16-01 recommended AES-256. That is not verified from the primary text, and it is repealed in any case. Whether Circular 2023-06 names an algorithm is UNVERIFIED.
- The exact compliance-transition date (30 vs 31 March 2025) is UNVERIFIED from primary text.

## Q4. Breach management (NPC Circular 16-03)

### Takeaway
NPC Circular 16-03 (15 December 2016) is still the operative breach circular. NPC Advisory 2026-02 of 11 May 2026 refers to obligations "under NPC Circular No. 16-03", which indicates it has not been replaced. A notifiable breach requires all three of the following, and then the NPC and affected data subjects must be notified **within 72 hours** of knowledge or reasonable belief:
1. SPI, or information that could enable identity fraud, is involved;
2. it is reasonably believed acquired by an unauthorized person;
3. the acquisition is likely to give rise to a real risk of serious harm.

A full report is due within 5 days. **All** incidents must be documented, and an annual summary goes to the NPC.

### Cited Findings
- RA Sec. 20(f): the PIC "shall promptly notify the Commission and affected data subjects when sensitive personal information or other information that may, under the circumstances, be used to enable identity fraud are reasonably believed to have been acquired by an unauthorized person, and ... such unauthorized acquisition is likely to give rise to a real risk of serious harm to any affected data subject." Delay is allowed only to determine scope, prevent further disclosure or restore integrity. — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- IRR Sec. 38(a): "The Commission and affected data subjects shall be notified by the personal information controller within seventy-two (72) hours upon knowledge of, or when there is reasonable belief ... that, a personal data breach requiring notification has occurred." Sec. 38(b) repeats the three-part test. Sec. 39 sets the contents: nature of the breach, data involved, measures taken, measures to reduce harm, contact persons, and assistance offered. Sec. 40 covers delay and exemption. — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 41(b): "All security incidents and personal data breaches shall be documented through written reports, including those not covered by the notification requirements ... A general summary of the reports shall be submitted to the Commission annually." — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- NPC infographic on Circular 16-03:
  - breach types are availability, integrity and confidentiality;
  - the NPC must be notified within 72 hours, based on available information even before the full extent is known, if the breach "involves at least 100 data subjects or the disclosure of sensitive personal information will harm data subjects";
  - the **full report is due within 5 days** unless the NPC grants more time;
  - data-subject notices must be individual and written or electronic;
  - when in doubt, consider national security, whether **at least 100 individuals** are involved, legal confidentiality, and vulnerable groups;
  - security incidents go into an annual report.
  — [NPC "Data Breach Management" PDF](https://www.privacy.gov.ph/wp-content/uploads/2017/08/05-Data-Breach-Management.pdf)
- NPC Advisory 2026-02 (issued 11 May 2026, published 18 May 2026) clarifies submissions through the **Data Breach Notification Management System (DBNMS)**:
  - mutually exclusive requests (for example exemption and postponement together) must not be filed;
  - a DBNMS request "shall not relieve the PIC of its obligation";
  - NPC inaction is not approval.

  This is from DivinaLaw's summary; the NPC PDF itself was not opened. — [DivinaLaw Legal Watch on Advisory 2026-02](https://www.divinalaw.com/wp-content/uploads/2026/09/NPC-03-NPC-Advisory-No.-2026-02.pdf); [Baker McKenzie](https://www.bakermckenzie.com/en/insight/publications/2026/06/philippines-data-breach-notification-procedure-further-clarified)
- NPC Advisory 2026-03 reportedly extended the deadline for 2025 Annual Security Incident Reports (ASIR) to 10 November 2026. This is from a search summary only. — [Baker McKenzie](https://www.bakermckenzie.com/en/insight/publications/2026/09/philippines-npc-extends-deadline-for-2025-asir-submissions)
- RA Sec. 30: concealing a breach involving SPI is punishable by 1 year 6 months to 5 years imprisonment and a fine of PHP 500,000 to 1,000,000. — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)

### Inferences
- Because TIN, SSS and similar identifiers are SPI, and account or credit data can enable identity fraud, a leak of the RESTRICTED tier is presumptively notifiable. The scheme should tag which fields trigger breach-notification assessment.
- The CAS needs an incident register (IRR Sec. 41(b)) that can produce the annual ASIR.

### Gaps
- The full text of Circular 16-03 was not opened. Exact section numbers, the "100 data subjects" wording and the 5-day full-report rule come from the NPC's own infographic, not the circular body. The text of Advisory 2026-02 is from a law-firm summary. Both are **UNVERIFIED against the primary text**.

## Q5. Registration and DPO: Circular 17-01 → Circular 2022-04

### Takeaway
**NPC Circular 2022-04 "supersedes in its entirety NPC Circular No. 17-01"**. It took effect on 11 January 2023 per secondary sources. Mandatory registration of all data processing systems applies to a PIC or PIP that:
- employs 250 or more persons; or
- processes SPI of 1,000 or more individuals; or
- processes data likely to pose a risk to data subjects' rights.

Systems that use automated decision-making or profiling must always be registered. Non-covered entities file a sworn declaration. The **DPO duty is independent of registration**: IRR Sec. 26(a) requires every entity that processes personal data to designate one.

### Cited Findings
- Circular 2022-04 Sec. 5, verbatim: "A PIC or PIP that employs two hundred fifty (250) or more persons, or those processing sensitive personal information of one thousand (1,000) or more individuals, or those processing data that will likely pose a risk to the rights and freedoms of data subjects shall register all Data Processing Systems." Sec. 5(A): systems with "automated decision-making or profiling shall, in all instances, be registered". Sec. 5(B): a PIC registers a system even when it is used as a service, indicating that a service provider does the processing. — [NPC Circular 2022-04](https://privacy.gov.ph/wp-content/uploads/2023/05/Circular-2022-04.pdf)
- Sec. 6: entities outside mandatory registration that do not register voluntarily "shall submit a sworn declaration (see Annex 1)". — [Circular 2022-04](https://privacy.gov.ph/wp-content/uploads/2023/05/Circular-2022-04.pdf)
- Sec. 7: register a new system or the first DPO within **20 days** of the system starting or the appointment taking effect. Major amendments are due within 30 days and minor updates within 10 days. Only **one DPO** may be registered per PIC or PIP; Compliance Officers for Privacy (COPs) may be added. A common DPO is allowed if the entities register separately. — [Circular 2022-04](https://privacy.gov.ph/wp-content/uploads/2023/05/Circular-2022-04.pdf)
- Sec. 18: registration is valid for one year, with renewal only within 30 days before expiry. Sec. 20: non-compliance attracts administrative fines under the NPC Guidelines on Administrative Fines. Sec. 38: the NPC can issue cease-and-desist orders. Sec. 39: covered entities had 180 days from effectivity to register. Secs. 26-27: automated decision-making and profiling must be notified in the registration record. — [Circular 2022-04](https://privacy.gov.ph/wp-content/uploads/2023/05/Circular-2022-04.pdf)
- Sec. 40, verbatim: "This Circular supersedes in its entirety NPC Circular No. 17-01." — [Circular 2022-04](https://privacy.gov.ph/wp-content/uploads/2023/05/Circular-2022-04.pdf)
- Effectivity was 11 January 2023, with a registration deadline of 10 July 2023, per secondary sources. — [DataGuidance](https://www.dataguidance.com/opinion/philippines-rules-registration-dpos-and-data); [Baker McKenzie via GCN](https://www.globalcompliancenews.com/2023/01/14/https-insightplus-bakermckenzie-com-bm-technology-media-telecommunications_1-philippines-new-npc-circular-on-registration-of-data-protection-officers-and-data-processing-systems-takes-effect_0111202/)
- IRR Sec. 26(a), verbatim: "Any natural or juridical person or other body involved in the processing of personal data shall designate an individual or individuals who shall function as data protection officer, compliance officer or otherwise be accountable for ensuring compliance ..." — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)

### Inferences
- A multi-line enterprise with payroll for many employees and installment-credit customers very likely meets **at least one** trigger: 250+ employees, or SPI of 1,000+ individuals. A customer TIN, ID number or birth date counts as SPI. Each legal entity (PIC) registers separately. A common DPO is allowed.
- Any CAS credit scoring or automated approval for installment sales would be "automated decision-making or profiling" and **always registrable**.

### Gaps
- No amendment or replacement of Circular 2022-04 issued in 2024-2026 was found. One was not specifically searched for, so its status as current is **likely but UNVERIFIED**.
- Registration fee amounts were not extracted.

## Q6. Retention and disposal

### Takeaway
Personal data may be kept only as long as needed for the declared purpose, for legal claims, for legitimate business purposes consistent with industry standards, or as required by law. It must never be kept "in perpetuity" for an undetermined future use, and it must be disposed of securely. Circular 2023-06 reportedly adds a mandatory, disclosed Retention Policy.

### Cited Findings
- RA Sec. 11(e): personal information is retained "only for as long as necessary" for the declared purposes, for legal claims, for legitimate business purposes, or as provided by law. Sec. 11(f): data is kept in identifiable form no longer than necessary, with exceptions for historical, statistical or scientific purposes. — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- IRR Sec. 19(d), verbatim:
  - "Retention of personal data shall only for as long as necessary: (a) for the fulfillment of the declared, specified, and legitimate purpose, or when the processing relevant to the purpose has been terminated; (b) for the establishment, exercise or defense of legal claims; or (c) for legitimate business purposes, which must be consistent with standards followed by the applicable industry or approved by appropriate government agency."
  - "Retention of personal data shall be allowed in cases provided by law."
  - "Personal data shall be disposed or discarded in a secure manner that would prevent further processing, unauthorized access, or disclosure ..."

  Sec. 19(e)(2)-(3): data that is aggregated or not identifiable may be kept longer, and "Personal data shall not be retained in perpetuity in contemplation of a possible future use yet to be determined." — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- IRR Sec. 26(c)(3): records of processing must include "time limits for disposal or erasure". — [IRR](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/)
- Circular 2023-06 reportedly requires a periodically reviewed Retention Policy disclosed to data subjects, and disposal policies that account for the retention period, the law and contracts. This is secondary. — [Baker McKenzie via GCN](https://www.globalcompliancenews.com/2024/04/19/https-insightplus-bakermckenzie-com-bm-data-technology-philippines-minimum-requirements-for-security-of-personal-data-issued-by-the-national-privacy-commission_04032024/)
- RA Sec. 27 (improper disposal): 6 months to 2 years and PHP 100,000-500,000 for personal information; 1 to 3 years and PHP 100,000-1,000,000 for SPI. — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)

### Inferences
- The BIR books and records retention period (the project uses 10 years, per the cas-ph-tax-bir-compliance skill) is a "case provided by law" under IRR Sec. 19(d)(2). Posted accounting records can therefore be kept for the statutory period. **Non-required personal data** (for example marketing profiles, CCTV, ID photocopies, rejected credit applications) needs its own shorter schedule and secure disposal.
- The "no hard deletes of posted data" project rule fits with the DPA, because legal retention is a lawful ground. After the legal period, records should be anonymized or securely disposed of, not kept indefinitely (Sec. 19(e)(3)).

### Gaps
- No NPC-issued retention schedule or disposal standard specific to the private sector was found. The Circular 2023-06 retention and disposal sections were not read (**UNVERIFIED**).

## Q7. NPC advisory opinions (TIN, payroll, CCTV/ID copies) and personal data in testing, development and AI

### Takeaway
**NPC Advisory 2024-04** (19 December 2024) says the DPA applies to AI development and deployment, "including its training and testing". It requires data minimization by default, a Sec. 12/13 lawful basis decided before processing, a PIA and governance, and the right to object to automated decisions. Specific advisory opinions on TIN, payroll, CCTV or ID photocopies in retail could not be retrieved in this pass.

### Cited Findings
- NPC Advisory No. 2024-04, verbatim:
  - Sec. 1: "This Advisory applies when the processing of personal data is involved in the development or deployment of AI systems, including its training and testing."
  - Sec. 2(E), data minimization: "PICs shall exclude, by default, any personal data that is unlikely to improve the development or deployment of AI systems, including its training and testing."
  - Sec. 2(F): PICs "shall determine the most appropriate lawful basis under Sections 12 and 13 of the DPA prior to the processing".
  - Governance mechanisms include "Privacy Impact Assessments (PIA)", privacy-by-design and by default, and industry security standards.
  - It also covers transparency, accountability, fairness and bias monitoring, and data subject rights "before, during, and after" development.
  — [NPC Advisory 2024-04 PDF](https://privacy.gov.ph/wp-content/uploads/2025/02/Advisory-2024.12.19-Guidelines-on-Artificial-Intelligence-w-SGD.pdf)
- For TIN handling, NPC guidance on public officials' SALN data reportedly favors confirming a match or mismatch over disclosing the TIN. This is from a news summary; the context is public officers. — [Inquirer summary via search](https://plus.inquirer.net/?p=339952); [NPC press release](https://privacy.gov.ph/?p=40878)

### Inferences
- There is no general NPC rule specifically on copying production data into test or dev environments that was found. However:
  - the security principles (IRR Sec. 25: access only "upon their instructions"),
  - purpose limitation (IRR Sec. 19(b)(3): processing must be "compatible with declared, specified, and legitimate purpose"), and
  - Advisory 2024-04 (training and testing = processing)

  together support a rule that production personal data must not be used in dev, test or AI tooling unless anonymized or synthetic, or unless covered by a declared purpose, safeguards and a PIA. Feeding real employee or customer data into third-party AI coding tools would also be outsourcing or data sharing (RA Sec. 21 accountability).

### Gaps
- Advisory opinions on TIN, payroll and payslips, CCTV in retail stores, and photocopying customer IDs were **not retrieved**: UNVERIFIED. AO 2017-25 (salary) and AO 2018-008 (employee names and salaries for the CTC) are known only by title or from secondary characterization. The NPC CCTV guidance (reportedly NPC Advisory 2020-04) was not checked.
- No NPC issuance specifically on test-data management was found.

## Q8. Penalties overview (Secs. 25-37)

### Takeaway
Criminal penalties run from 6 months to 7 years of imprisonment and fines up to PHP 5,000,000. SPI offenses carry higher bands, and Sec. 35 imposes the **maximum** penalty when 100 or more persons are affected. Responsible officers of corporations are liable.

### Cited Findings
| Section | Offense | Personal information | SPI |
|---|---|---|---|
| 25 | Unauthorized processing | 1-3 yrs, PHP 0.5-2M | 3-6 yrs, PHP 0.5-4M |
| 26 | Access due to negligence | 1-3 yrs, PHP 0.5-2M | 3-6 yrs, PHP 0.5-4M |
| 27 | Improper disposal | 6 mos-2 yrs, PHP 0.1-0.5M | 1-3 yrs, PHP 0.1-1M |
| 28 | Unauthorized purposes | 1 yr 6 mos-5 yrs, PHP 0.5-1M | 2-7 yrs, PHP 0.5-2M |
| 29 | Unauthorized access or intentional breach | 1-3 yrs, PHP 0.5-2M | (single band) |
| 30 | Concealment of breach involving SPI | n/a | 1 yr 6 mos-5 yrs, PHP 0.5-1M |
| 31 | Malicious disclosure | 1 yr 6 mos-5 yrs, PHP 0.5-1M | (single band) |
| 32 | Unauthorized disclosure | 1-3 yrs, PHP 0.5-1M | 3-5 yrs, PHP 0.5-2M |
| 33 | Combination or series of acts | 3-6 yrs, PHP 1-5M | (single band) |

Source for the table: [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)

- Sec. 34: for juridical persons, the penalty falls on the "responsible officers" who participated or, by gross negligence, allowed the offense. Courts may suspend or revoke the entity's rights under the Act. — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- Sec. 35: the maximum penalty applies when "the personal information of at least one hundred (100) persons is harmed, affected or involved." Sec. 36 covers public officers (double-term disqualification). Sec. 37 covers restitution, per the Civil Code; it was not extracted verbatim. — [RA 10173](https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html)
- Administrative remedies are separate from the criminal penalties: compliance orders, cease-and-desist orders, processing bans and administrative fines. They appear in Circular 2022-04 Secs. 20 and 38 and the Circular 2023-06 summaries. — [Circular 2022-04](https://privacy.gov.ph/wp-content/uploads/2023/05/Circular-2022-04.pdf)

### Inferences
- The step-up from personal information to SPI in every penalty band is a strong legal justification for separating CONFIDENTIAL (personal information) from RESTRICTED (SPI and privileged information) in the draft scheme.

### Gaps
- The amounts in the NPC Guidelines on Administrative Fines (NPC Circular 2022-01) were not retrieved: UNVERIFIED.
- RA 11976 (the Ease of Paying Taxes Act) is out of scope here. Note also that the 2021-2025 Congress DPA amendment bills were not checked for enactment; no amendment to RA 10173 was found in this pass (**UNVERIFIED**).
