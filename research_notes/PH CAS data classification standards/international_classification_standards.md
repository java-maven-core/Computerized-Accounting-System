# International information-classification standards and enterprise practice (for validating a 4-tier PUBLIC / INTERNAL / CONFIDENTIAL / RESTRICTED scheme)

Research date: 2026-11-20. Researcher notes for a report writer. ISO texts are paywalled, so ISO control content below comes from **ISMS.online** (a commercial ISMS vendor) control-summary pages. Treat it as a secondary paraphrase, not the normative text. NIST content was read from the primary PDFs (FIPS 199, SP 800-60 Vol. 2 Rev. 1, SP 800-122), downloaded from nvlpubs.nist.gov, converted with pdftotext and quoted directly.

## Q1. ISO/IEC 27001:2022 Annex A (5.9, 5.10, 5.12, 5.13, 5.14, 8.10, 8.11, 8.12, 8.24, 8.33) and ISO/IEC 27002:2022 guidance: what must a classification scheme define?

### Takeaway
ISO 27001/27002:2022 do not prescribe a set of level names. They require four things:
- an owner-accountable classification scheme;
- criteria based on confidentiality, integrity and availability (CIA) impact and on legal and interested-party requirements;
- consistent interpretation of the levels, with periodic review;
- labelling procedures (with metadata for digital assets), plus transfer, masking, DLP, crypto, deletion and test-data rules that scale with the classification.

A 4-tier PUBLIC/INTERNAL/CONFIDENTIAL/RESTRICTED scheme is compatible with the standard, but the standard does not mandate those names.

### Cited Findings
**Version status**
- ISO/IEC 27001:2022/Amd 1:2024 ("Climate action changes") was published in February 2024. It adds a climate-change consideration to clauses 4.1 and 4.2 and does not change Annex A — [ISO 88435](https://www.iso.org/standard/88435.html); [BSN Indonesian adoption draft](https://bsn.go.id/uploads/attachment/rsni_iso_iec_27001-2022-amd1_1.pdf).
- ISO/IEC 27000:2026 (vocabulary/overview, 6th edition) was released on 3 July 2026 by ISO/IEC JTC 1/SC 27 — [DQS](https://www.dqsglobal.com/en/explore/blog/iso-iec-27000-2026-released); [ANSI blog](https://blog.ansi.org/ansi/iso-iec-27000-2026-isms-overview/).
- Most secondary sources say ISO/IEC 27001:2022 (+Amd 1:2024) is still the current edition, and that the 2013 transition closed on 31 Oct 2025 — [BrightDefense](https://www.brightdefense.com/news/iso-27001-what-changed-in-2026/); [Konfirmity](https://www.konfirmity.com/blog/iso-27001-what-changed-in-2026). One low-quality source claims an "ISO/IEC 27001:2026" was published on 17 May 2026 — [eyingbao.net](https://www.eyingbao.net/en/news/wangzhanjianshe_SEO/ISO_IEC_27001_2026fabu_guanwangxuqianruGDPRyuPIPLshuangheguidanchuang.html). It is uncorroborated and should be treated as unreliable.

**5.12 Classification of information** (all points per [ISMS.online 5.12](https://www.isms.online/iso-27001/annex-a/5-12-classification-of-information-2022/))
- Classification is based on "the confidentiality, integrity and availability needs" of information and on the requirements of interested parties.
- 27002 guidance on ownership: "owners of information should be accountable for how it is classified."
- 27002 guidance on policy: the scheme sits in a topic-specific classification policy and should be aligned with access-control rules.
- 27002 guidance on criteria: levels are set by the potential impact of compromising C, I or A.
- 27002 guidance on legal duties: classification should reflect legal obligations ("Specific laws may require organisations to safeguard" certain information).
- 27002 guidance on consistency: levels should be understood consistently across departments, and agreements with other organisations should state how each side's levels are identified and interpreted.
- 27002 guidance on review: classifications are reviewed periodically, because "Information can stop being sensitive or critical after a period of time."
- 27002 guidance on scheme design: "there is no universally applicable classification system."
- 27002 guidance on calibration: it warns against "over-classification, which leads to unnecessary controls and extra cost," and against under-classification.
- Source inconsistency: the same page presents a four-level example (Public, Internal, Confidential, Restricted). It describes this example both as coming from 27002 and as illustrative and not from the standard. It is unconfirmed whether 27002:2022 itself contains such an example.

**5.13 Labelling of information** (all points per [ISMS.online 5.13](https://www.isms.online/iso-27001/annex-a/5-13-labelling-of-information-2022/))
- A documented labelling procedure is required, covering digital and physical information and consistent with the 5.12 scheme.
- The procedure covers:
  - how labels are attached for each medium and access method;
  - where labels go;
  - rules for internal and external sharing;
  - metadata for digital assets;
  - consistent label naming;
  - training for staff and relevant third parties.
- Labelling techniques listed: physical labels, headers and footers, metadata, watermarking and rubber stamps.
- The page states that 2022 makes metadata labelling of digital assets expected, recording for example the creating process and the time of creation. Under 2013 A.8.2.2 metadata was optional.
- Exceptions: public information may be left unlabelled, and technical, legal or contractual limits can prevent labelling.
- The page cautions that "confidential" labels can make sensitive assets easier for attackers to find.

**5.14 Information transfer** (per [ISMS.online 5.14](https://www.isms.online/iso-27001/annex-a/5-14-information-transfer-2022/))
- Transfer rules should give data in transit "an appropriate protection level according to the classification it is assigned."
- The control covers electronic, physical-media and verbal transfer.
- Agreements with third parties should cover chain of custody, labelling, contacts and breach liability.
- Staff should avoid SMS or instant messaging for sensitive data.

**8.10 Information deletion** (per [ISMS.online 8.10](https://www.isms.online/iso-27001/annex-a/8-10-information-deletion-2022/))
- This is a new control in 2022.
- Delete information when it is no longer required, in line with the retention policy and the law.
- Choose a deletion method that meets legal requirements. Deletion must also cover temporary files, caches and duplicates.
- Record each deletion's outcome, and get evidence of deletion from vendors and cloud providers.

**8.11 Data masking** (per [ISMS.online 8.11](https://www.isms.online/iso-27001/annex-a/8-11-data-masking-2022/))
- Techniques listed: pseudonymisation, anonymisation, encryption, character deletion, varying numbers and dates, substitution, and hash-based masking.
- Masking should "expose only the lowest possible amount of data."
- The pseudonymisation re-identification algorithm "must be kept secure."
- Masking is driven by legal and regulatory requirements (link to control 5.31).

**8.12 Data leakage prevention** (per [ISMS.online 8.12](https://www.isms.online/iso-27001/annex-a/8-12-data-leakage-prevention-2022/))
- Identify and classify information to set risk levels (link to 5.12).
- Monitor email, file transfer and USB.
- Restrict copy/paste and require data-holder approval for large exports.
- Encrypt backups that contain sensitive data.
- Consider restricting screenshots or photos of screens that show protected data.

**8.24 Use of cryptography** (per [ISMS.online 8.24](https://www.isms.online/iso-27001/annex-a/8-24-use-of-cryptography-2022/))
- The organisation must "set and apply rules for using cryptography properly," including key management.
- The required protection level and the information's classification together decide which algorithms are needed and how strong they must be.
- Key management covers the full key lifecycle: generation, distribution, storage, rotation, revocation, backup, destruction and logging.
- Consider national laws and restrictions on cryptography.

**8.33 Test information** (per [ISMS.online 8.33](https://www.isms.online/iso-27001/annex-a/8-33-test-information-2022/))
- "Development and testing environments should not contain sensitive information, including personal data."
- Copying operational data into test environments needs separate authorisation.
- Test environments use the same kind of access controls as production.
- Mask or remove sensitive data ("data masking or data removal").
- Log the copying and use of operational data in test.
- Securely delete test copies once testing is complete.
- This control replaces 2013 control 14.3.1. The explicit masking/removal requirement is new.

### Inferences
- Taken together, a compliant scheme needs these elements:
  - named levels with impact-based criteria that cover C, I and A, not only secrecy;
  - an owner per information asset or type;
  - a legal-obligation mapping (for this project: RA 10173, BIR retention, PCI);
  - a handling matrix keyed to each level, covering transfer (5.14), crypto (8.24), masking (8.11), DLP (8.12), deletion (8.10) and test use (8.33);
  - labelling, including software metadata (5.13);
  - a periodic review cycle.
- For a software product, 5.13 metadata labelling suggests three implementation points:
  - the data dictionary carries a classification column per table and field;
  - reports and exports carry a header/footer marking;
  - exports record the classification in file metadata.
- The ISO standards set no fixed number of tiers. Choosing four is a design decision that ISO permits, not one it requires.

### Gaps
- Controls 5.9 (inventory) and 5.10 (acceptable use): the ISMS.online 5.9 URL returned 404. Their guidance was not retrieved in this session. From general knowledge (unverified here), 5.9 requires an inventory with owners and 5.10 requires handling procedures consistent with the classification scheme. Verify against a 27002 copy.
- The verbatim normative wording of any ISO control was not available (paywall). Whether ISO/IEC 27002:2022 itself includes a four-level confidentiality example is unconfirmed (see the source inconsistency above).
- I could not confirm from iso.org whether a 27001/27002 revision project is under way as of Nov 2026.

## Q2. NIST FIPS 199 and SP 800-60 Vol. 2 (financial and accounting information types): should integrity and availability be classified separately from confidentiality?

### Takeaway
FIPS 199 rates confidentiality, integrity and availability separately (LOW/MODERATE/HIGH, and N/A for confidentiality only). SP 800-60's provisional ratings for accounting-type information are consistently **low confidentiality but moderate integrity**. That is direct authoritative support for rating integrity separately for ledgers and audit trails, rather than folding everything into one confidentiality tier.

### Cited Findings
**FIPS 199**
- FIPS 199 (Feb 2004) is still Final. CSRC lists no revision or withdrawal — [CSRC FIPS 199](https://csrc.nist.gov/pubs/fips/199/final).
- The categorization format is: SC information type = {(confidentiality, impact), (integrity, impact), (availability, impact)}. Values are LOW, MODERATE, HIGH or NOT APPLICABLE, and "the potential impact value of not applicable only applies to the security objective of confidentiality" — [FIPS 199 PDF](https://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.199.pdf).
- FIPS 199 Example 1 (public web info): SC public information = {(confidentiality, NA), (integrity, MODERATE), (availability, MODERATE)}. In other words, public information can still need moderate integrity protection — [FIPS 199 PDF](https://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.199.pdf).
- For a whole system, each objective takes "the highest values (i.e., high water mark)" across the information types it holds. N/A is not allowed at system level — [FIPS 199 PDF](https://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.199.pdf).
- Impact definitions — [SP 800-122 §3.1 quoting FIPS 199](https://nvlpubs.nist.gov/nistpubs/legacy/sp/nistspecialpublication800-122.pdf):
  - LOW = "limited adverse effect", including "minor financial loss";
  - MODERATE = "serious adverse effect", including "significant financial loss";
  - HIGH = "severe or catastrophic adverse effect", including "major financial loss".

**SP 800-60 Vol. 2 Rev. 1** (Aug 2008), Financial Management information types (C.3.2) and others — [SP 800-60 Vol. 2 Rev. 1](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication800-60v2r1.pdf)

| Information type | Section | Confidentiality | Integrity | Availability |
|---|---|---|---|---|
| Accounting | C.3.2.4 | Low | Moderate | Low |
| Assets & Liability Mgmt | C.3.2.1 | Low | Low | Low |
| Reporting & Information | C.3.2.2 | Low | Moderate | Low |
| Funds Control | C.3.2.3 | Moderate | Moderate | Low |
| Payments | C.3.2.5 | Low | Moderate | Low |
| Collections & Receivables | C.3.2.6 | Low | Moderate | Low |
| Cost Accounting/Performance Measurement | C.3.2.7 | Low | Moderate | Low |
| Information Security | C.3.5.5 | Low | Moderate | Low |
| Record Retention | C.3.5.6 | Low | Low | Low |
| System and Network Monitoring | C.3.5.8 | Moderate | Moderate | Low |

- Accounting integrity rationale (C.3.2.4): "An accumulation of small changes to data or deletion of small entries can result in cost overruns and other cases of excessive obligations or disbursements". "Undetected integrity compromises can be extremely expensive… in terms of both monetary losses and loss of reputation."
- Accounting confidentiality special factor (C.3.2.4): where accounting information is part of an audit of suspected fraud, or involves proprietary/NDA information, the confidentiality impact "is likely to be moderate."
- Accounting availability (C.3.2.4): "Accounting processes are generally tolerant of delay."

**Revision status**
- SP 800-60 Rev. 2 is only an initial working draft (Jan 2024; comments closed 18 Mar 2024).
- NIST plans an initial public draft. It intends to update the information-type taxonomy, aligning it with the NARA CUI registry, and to fold SP 800-122 PII guidance into 800-60, then withdraw SP 800-122 — [CSRC 800-60r2 iwd](https://csrc.nist.gov/pubs/sp/800/60/r2/iwd); [CSRC news 2024](https://csrc.nist.gov/news/2024/nist-requests-comments-on-sp-800-60r2).
- No IPD was found in this session's results, so Rev. 1 remains the citable final.
- NIST SP 1800-39, "Data Classification Practices" (NCCoE), is an initial public draft published 12 Feb 2026, with comments due 30 Mar 2026. It is data-centric and focuses on discovering and labelling sensitive unstructured data with commercial tools — [CSRC news](https://csrc.nist.gov/news/2026/sp-1800-39-ipd-data-classification-practices).

### Inferences
- A single confidentiality ladder (PUBLIC→RESTRICTED) cannot express "low secrecy but high integrity" for the posted GL, the audit trail or BIR books. NIST's model supports a confidentiality tier plus separate integrity and availability ratings, or at least a mandatory integrity overlay.
- Under the FIPS 199 high-water-mark rule, the CAS central server and offline POS store would be categorized at the highest C, I and A of any data they hold. The POS store will hold sales/OR data, which is integrity-moderate or higher, and possibly customer PII.
- NIST's ratings target US federal agencies. For a PH private enterprise the levels are reference points, not binding.

### Gaps
- SP 800-60 has no information type for "immutable audit trail" specifically. System and Network Monitoring (C=M, I=M) and Information Security (I=M) are the closest analogues.
- I did not verify whether an 800-60 Rev. 2 IPD was released after mid-2024; the search results show none.

## Q3. NIST SP 800-122 (PII confidentiality impact factors) and de-identification for test data (SP 800-188, ISO/IEC 20889)

### Takeaway
SP 800-122 rates PII confidentiality impact (low/moderate/high) using six factors:
- identifiability;
- quantity;
- data-field sensitivity;
- context of use;
- obligation to protect;
- access and location.

It says the impact level should never be lowered just because a dataset is small. Properly de-identified data, with the re-identification key kept separately and no external linkability, can be rated low. SP 800-188 (final, Sep 2023) gives the governance for de-identification: a disclosure review board, a de-identification standard, re-identification testing and synthetic data.

### Cited Findings
**SP 800-122** — all points per [SP 800-122](https://nvlpubs.nist.gov/nistpubs/legacy/sp/nistspecialpublication800-122.pdf) unless noted
- Status: published April 2010 and still the latest final — [IDManagement.gov](https://idmanagement.gov/laws-policies-standards/nist-sp-800-122). NIST intends to withdraw it once its content is merged into SP 800-60 Rev. 2 (see Q2).
- "All PII is not created equal." The PII confidentiality impact level is "different from the FIPS 199 confidentiality impact level."
- Factors (§3.2):
  - **Identifiability** (§3.2.1): SSN, name or fingerprints identify a person directly. ZIP code plus date of birth identify indirectly. Footnote: 97% of a voting list was identifiable from ZIP + DOB.
  - **Quantity** (§3.2.2): "Breaches of 25 records and 25 million records may have different impacts". Organizations "should not set a lower impact level for a PII dataset simply because it contains a small number of records."
  - **Data-field sensitivity** (§3.2.3): SSN and financial account information are more sensitive than phone or ZIP. Organizations "often require the PII confidentiality impact level to be set at least to moderate if a certain data field, such as SSN, is present". Combinations such as name plus credit card number are more sensitive than either field alone.
  - **Context of use** (§3.2.4).
  - **Obligation to protect** (§3.2.5): laws such as Title 26 for the IRS. It "should be determined early" in consultation with legal.
  - **Access to and location** (§3.2.6): more access, or offsite transport, means more risk.
- Factors are weighed together, and one factor can override another.
- Harm examples at moderate PII impact: "financial loss due to identity theft… public humiliation, discrimination, and the potential for blackmail".
- De-identified data (§4.2.3) "can be assigned a PII confidentiality impact level of low" if both of these hold:
  - the re-identification code is "maintained in a separate system" with access controls;
  - the data "are not linkable, via public records or other reasonably available external records".
- §4.2.3 gives an example of removing account numbers, names and SSNs from financial records for trend analysis.
- Anonymized data (§4.2.4) is de-identified data for which no re-identification code exists.

**SP 800-188** — all points per [CSRC SP 800-188](https://csrc.nist.gov/pubs/sp/800/188/final)
- SP 800-188, "De-Identifying Government Datasets: Techniques and Governance", final, 14 Sep 2023.
- It defines de-identification as "any process of removing the association between a set of identifying data and the data subject."
- It recommends:
  - planning goals and risks before release;
  - choosing a data-sharing model (de-identified release, synthetic data, query interface, or protected enclave);
  - a Disclosure Review Board;
  - a de-identification standard with measurable performance;
  - re-identification studies.
- It notes that tools which only mask PII may not be sufficient.

### Inferences
- For CAS test data (ISO 8.33), the recommended pattern is:
  - mask or synthesize production data before it enters test;
  - keep any pseudonym key outside the test environment;
  - avoid quasi-identifier combinations, for example TIN fragments plus address plus birthdate.
- Synthetic seed data, which the project already uses as CSV seed packs, is the lowest-risk option under SP 800-188's model.
- Under SP 800-122's field-sensitivity rule, TIN, SSS/PhilHealth/Pag-IBIG numbers, bank accounts and payroll amounts linked to names are the PH analogues of SSN and financial account data. They would merit at least moderate (CONFIDENTIAL, or RESTRICTED in combination) under this logic.

### Gaps
- ISO/IEC 20889:2018 (privacy-enhancing de-identification terminology and classification of techniques) was not retrieved. Its content and current status (and any revision) are unverified in this session.
- SP 800-188's specific text on test/development data was not retrieved; the abstract page does not address it.

## Q4. PCI DSS v4.0 / v4.0.1: cardholder data vs. sensitive authentication data, the SAD storage prohibition, scope reduction, and the 31 March 2025 deadline

### Takeaway
PCI DSS v4.0.1 (June 2024) is the current version, and v4.0 retired on 31 Dec 2024.
- Sensitive authentication data (SAD: full track, CVV/CVC, PIN/PIN block) must not be retained after authorization, **even if encrypted**.
- The PAN may be stored only if it is protected (Req 3.5.1), and display must be masked to at most BIN + last 4 (Req 3.4.1).
- The 51 future-dated v4.0 requirements became mandatory on 31 March 2025.

A CAS that never stores PAN or SAD (it uses terminal or processor tokenization) keeps card data out of its classification scope entirely.

### Cited Findings
- v4.0.1 is a limited revision published June 2024. v4.0 was retired 31 Dec 2024. No requirements were added or deleted — [Secureframe](https://secureframe.com/blog/pci-dss-4.0.1.md).
- Req 3.3.1:
  - SAD is not retained after authorization, even if encrypted. It covers full track data, the card verification code, and PINs/PIN blocks — [Ampcus Cyber](https://www.ampcuscyber.com/blogs/pci-dss-requirement-3/); [Secureframe](https://secureframe.com/blog/pci-dss-4.0.1.md).
  - There is an issuer exception for documented business need — [Secureframe](https://secureframe.com/blog/pci-dss-4.0.1.md). Verify the exact wording.
- Req 3.4.1:
  - Display of the PAN is masked to at most the BIN and last four digits unless there is a documented business need.
  - Masking is a display control and "is not synonymous with truncation". A stored full PAN must still be protected per 3.5.1 — [PCI SSC FAQ 1492](https://www.pcisecuritystandards.org/faqs/1492/); [PCI SSC FAQ masking vs truncation](https://www.pcisecuritystandards.org/faq/articles/Frequently_Asked_Question/What-is-the-difference-between-masking-and-truncation).
- Future-dated requirements:
  - 64 new requirements in v4.0, of which 51 were future-dated "best practices" until 31 March 2025 and mandatory since then — [PCI SSC blog/podcast](https://blog.pcisecuritystandards.org/coffee-with-the-council-podcast-guidance-for-pci-dss-e-commerce-requirements-effective-after-31-march-2025); [GuidePoint](https://www.guidepointsecurity.com/blog/pci-dss-4-0-major-future-dated-requirements/).
  - v4.0.1 did not change that date — [RSI Security](https://blog.rsisecurity.com/when-is-pci-4-0-required-for-merchants-and-service-providers/).

### Inferences
- In a 4-tier scheme, SAD should not appear as a classifiable stored data type at all. It should be a "must not store" category. Card data the CAS sees should be limited to processor tokens, approval codes and truncated or masked PAN (last 4), which can sit at CONFIDENTIAL.
- A full PAN, if it were ever stored, would be RESTRICTED and would bring the system into PCI DSS scope.
- The offline POS SQLite store must never cache track, CVV or PIN data, including in logs or the sync outbox.

### Gaps
- I did not retrieve the official v4.0.1 PDF from pcisecuritystandards.org. The requirement wording above relies on PCI SSC FAQs plus vendor summaries.
- I did not verify whether any PCI DSS v4.x revision (for example a v4.1 or v5 draft) was published in 2025–2026.

## Q5. Common enterprise practice: published multi-level schemes, naming, handling matrices, whether "Restricted" is top, and pitfalls

### Takeaway
Mature schemes vary in both the number of tiers and their names:
- UK government: 3 tiers plus a -SENSITIVE marking.
- Australia PSPF: 5 markings mapped to business-impact levels BIL 1–5.
- Harvard: 5 levels, L1–L5.
- Stanford: 3 levels, Low/Moderate/High.
- University of California: 4 protection levels P1–P4 plus separate availability levels A1–A4.

"Restricted" is sometimes the top tier and sometimes not, so the scheme should define it explicitly. Recurring practices:
- aggregation raises the classification;
- mixed data takes the highest classification present;
- an owner or originator is the classifier;
- handling requirements are mapped per approved service or environment;
- over-classification is explicitly treated as a cost.

### Cited Findings
**UK Government Security Classifications Policy** (v1.0 30 June 2023; v2.0 5 Aug 2024; no 2025–2026 update shown) — all points per [GOV.UK policy](https://www.gov.uk/government/publications/government-security-classifications/government-security-classifications-policy-html); [GOV.UK collection](https://www.gov.uk/government/publications/government-security-classifications)
- Tiers:
  - OFFICIAL: most public-sector information, where compromise "could cause no more than moderate damage";
  - SECRET;
  - TOP SECRET.
- OFFICIAL-SENSITIVE is an additional marking for information of interest to threat actors or the media. It cannot be combined with FOR PUBLIC RELEASE.
- Marking: all information should be marked, but local policy may waive marking of OFFICIAL.
- Principles:
  - all information has intrinsic value;
  - everyone has a duty of confidentiality whether or not information is marked;
  - access follows need-to-know balanced against need-to-share.
- Aggregation: "Aggregated data sets of OFFICIAL information may warrant additional controls," especially personal data.
- Over-protection: protecting cleared or public information with security controls is described as disproportionate.
- Reclassification: only the originator can reclassify, but users may challenge a classification.

**Australia PSPF**
- Markings map to business impact levels: OFFICIAL (BIL 1, low), OFFICIAL: Sensitive (BIL 2, low–medium), PROTECTED (BIL 3, high), SECRET (BIL 4, extreme), TOP SECRET (BIL 5, catastrophic).
- Marking OFFICIAL is optional and the others are mandatory — [SA Govt alignment table](https://www.security.sa.gov.au/__data/assets/pdf_file/0014/1052303/SAPSF-INFOSEC1-Annex-C-Table-2-Alignment-of-Classifications.pdf); [Fortra](https://www.fortra.com/resources/guides/pspf-protecting-government-classified-information).
- Sources disagree on whether OFFICIAL: Sensitive is a "security classification":
  - the WA/NSW guides treat it as non-security — [NSW](https://data.nsw.gov.au/nsw-government-information-classification-labelling-and-handling-guidelines/security-classifications);
  - a Victorian source says PSPF updates recognise it as a security classification — [VIC](https://www.vic.gov.au/protecting-and-securing-victorian-government-information-and-assets/information-security).
  - The 2024/2025 PSPF text at protectivesecurity.gov.au was not retrieved.

**Harvard**
- Five levels: L1 public, L2 Harvard community, L3 confidential/business need, L4 high-risk with strict controls, L5 most sensitive, requiring network isolation — [Harvard quick guide](https://privsec.harvard.edu/files/it-security/files/infosecquickguide20170920.pdf).
- Files at L4 or above must not be stored in Canvas, an example of a per-service allowance — [Harvard GSE](https://canvas.gse.harvard.edu/faq/how-secure-are-files-canvas.md).

**Stanford** — all points per [Stanford UIT](https://uit.stanford.edu/guide/riskclassifications)
- Three risk levels:
  - Low: public, or no adverse impact;
  - Moderate: not public, or mildly adverse impact;
  - High: protection required by law or regulation, triggers self-report or notification, or significant harm.
- Moderate examples: salary, benefits, budgets, non-public contracts, financial info, employee IDs.
- High examples: SSN, credit card numbers, financial account numbers, health information, driver's licence and passport numbers.
- For mixed data, "use the highest risk classification across all."
- Handling is enforced through minimum security standards and an approved-services table.
- Payment card data must not be entered into any AI tool.

**University of California (IS-3)** — all points per [UCOP](https://security.ucop.edu/policies/institutional-information-and-it-resource-classification.html)
- Protection Levels:
  - P1 Minimal (public, where "unauthorized modification is the primary protection concern");
  - P2 Low (internal);
  - P3 Moderate (proprietary; also lower-risk items "when combined, represent increased risk");
  - P4 High (statutory: "significant fines, penalties, regulatory action, or civil or criminal violations").
- Availability Levels A1–A4 are rated separately.
- UC also has separate recovery levels under IS-12 — [UCLA classifier](https://www.seasnet.ucla.edu/security/uc-is3-is12-classifier.html).

**Pitfalls cited across sources**
- Over-classification adds cost ([ISMS.online 5.12](https://www.isms.online/iso-27001/annex-a/5-12-classification-of-information-2022/); [GOV.UK](https://www.gov.uk/government/publications/government-security-classifications/government-security-classifications-policy-html)).
- Labels can attract attackers ([ISMS.online 5.13](https://www.isms.online/iso-27001/annex-a/5-13-labelling-of-information-2022/)).
- Aggregation raises risk ([GOV.UK](https://www.gov.uk/government/publications/government-security-classifications/government-security-classifications-policy-html); [UCOP](https://security.ucop.edu/policies/institutional-information-and-it-resource-classification.html); [SP 800-122 §3.2.3](https://nvlpubs.nist.gov/nistpubs/legacy/sp/nistspecialpublication800-122.pdf)).
- Classifications go stale without review ([ISMS.online 5.12](https://www.isms.online/iso-27001/annex-a/5-12-classification-of-information-2022/)).
- Owner accountability must be explicit ([ISMS.online 5.12](https://www.isms.online/iso-27001/annex-a/5-12-classification-of-information-2022/)).

### Inferences
- Four tiers (PUBLIC/INTERNAL/CONFIDENTIAL/RESTRICTED) line up well with UC P1–P4 and with the common corporate pattern. They also roughly map to Stanford Low/Moderate/High, with INTERNAL split out.
- RESTRICTED as the top tier is a reasonable convention, but not universal:
  - in some older government schemes "Restricted" was a low tier (the former UK RESTRICTED, below Confidential);
  - this could confuse auditors or partners.
- The scheme document should therefore define RESTRICTED by criteria, for example "statutory or contractual obligation plus severe harm: TIN-linked payroll, bank credentials, any PAN, encryption keys". It should also include a crosswalk to NIST impact levels.
- Practical structure worth copying:
  - a handling matrix per tier covering storage, transmission, printing, disposal, logging and sharing;
  - an approved-services/environments list per tier (Stanford, Harvard);
  - an explicit aggregation and mixed-data rule: highest wins, and aggregation can raise the tier (UK, UC, Stanford).

### Gaps
- The former UK RESTRICTED tier (pre-2014 GPMS) was not cited from a primary source in this session; this point comes from general knowledge.
- I did not retrieve full handling matrices (print, disposal, logging) from the university sources. Stanford and UCOP pages reference separate minimum-standards documents that I did not fetch.
- No source was found that quantifies how common "Restricted" is as the top corporate tier.

## Q6. How to classify integrity-critical but not secret data (immutable audit trail, posted ledger): separate CIA ratings

### Takeaway
Authoritative models rate integrity separately from confidentiality and treat it as important even for public or low-secrecy data:
- FIPS 199 public information: C=NA, I=MODERATE.
- SP 800-60 Accounting: C=Low, I=Moderate.
- SP 800-60 System and Network Monitoring: C=M, I=M.
- UC P1: "unauthorized modification is the primary protection concern".

The posted GL and the audit trail should carry an explicit integrity rating (and an availability rating), independent of their confidentiality tier.

### Cited Findings
- FIPS 199: separate C/I/A values. Public information example: SC = {(C, NA), (I, MODERATE), (A, MODERATE)} — [FIPS 199](https://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.199.pdf).
- SP 800-60 Vol. 2 ratings — [SP 800-60 v2r1](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication800-60v2r1.pdf):
  - Accounting C=L, I=M, A=L;
  - Payments, Collections & Receivables, and Reporting all have integrity Moderate;
  - Information Security I=M;
  - System and Network Monitoring C=M, I=M.
  - The integrity rationale stresses that "deletion of small entries" and undetected changes cause serious, expensive harm.
- ISO 27001/27002 5.12 bases classification on C, I and A needs, not confidentiality alone — [ISMS.online 5.12](https://www.isms.online/iso-27001/annex-a/5-12-classification-of-information-2022/).
- UC rates availability separately (A1–A4) from protection level (P1–P4). P1 public data still has modification as its main concern — [UCOP](https://security.ucop.edu/policies/institutional-information-and-it-resource-classification.html).

### Inferences
- Recommended model for the CAS: a single confidentiality tier (PUBLIC/INTERNAL/CONFIDENTIAL/RESTRICTED) plus a separate integrity rating (LOW/MODERATE/HIGH) and availability rating (LOW/MODERATE/HIGH) on each data class. Examples:
  - posted GL / BIR books of accounts: C=CONFIDENTIAL, I=HIGH, A=MODERATE;
  - audit trail: C=CONFIDENTIAL, I=HIGH, A=MODERATE;
  - published price list: C=PUBLIC, I=MODERATE.

  These are my proposals, not values from a source. The step from NIST's federal "Moderate" to HIGH for BIR-registered books is a judgement, because a PH regulatory sanction risk and an accreditation dependency exist. It must be confirmed by the data owner or the external CPA (Tier 4 per the project profile).
- Integrity HIGH should map to controls, not to secrecy:
  - append-only storage;
  - reversal-only corrections;
  - hash chaining or integrity probes;
  - SoD for posting;
  - controlled restore.
- An offline POS store holding unsynced sales or invoices has I=HIGH and an elevated A requirement until sync completes (loss means missing BIR sales records). By the FIPS 199 high-water rule, the terminal inherits that rating.

### Gaps
- No standard found in this session prescribes a specific integrity level for "audit logs" in a private-sector accounting context. The ratings above are inferences.
- PH-specific drivers (RR 9-2009/RR 17-2008 books integrity, 10-year retention, NPC rules) are out of this researcher's scope and are presumably covered by parallel PH research.
