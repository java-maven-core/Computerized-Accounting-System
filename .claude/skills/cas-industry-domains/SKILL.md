---
name: cas-industry-domains
description: Philippine industry operating knowledge for this CAS project's seven business lines - motorcycle dealership (engine/chassis serials, installment financing, LTO/MVUC, warranty claims), mobile phones (IMEI, e-load, SIM registration, RMA), appliances (serial tracking, delivery/installation, pautang credit), logistics (3-way match, goods in transit, freight, RTV), marketing (DTI promos, senior/PWD discounts, marketplace settlement), hotel and restaurant (folio, city ledger, night audit, service charge, USALI, OTA), commissary (BOM, yield, lot/FEFO, transfer pricing) - plus HR/payroll ops, IT continuity, branch cashier sessions, procurement, fraud red flags, and go-live cutover. Use whenever designing or coding an item master, serial/IMEI tracking, amortization schedule, status workflow, sub-ledger, KPI dashboard, departmental P&L, or any feature specific to one of these businesses.
---

# CAS Industry Domains

This skill carries the operating knowledge of the seven Philippine businesses this CAS serves (motorcycles, mobile phones, appliances, logistics, marketing, hotel & restaurant, commissary) plus the cross-cutting operations around them (HR/payroll, IT, branches, procurement, internal audit, implementation). Its stance: domain knowledge changes what the system must track far beyond generic bookkeeping, so each business line's documents, states, sub-ledgers and KPIs are requirements, not decoration. Regulatory specifics mentioned here are pointers to verify, never constants to hard-code.

## Core rules

**Inventory and item master**
- Model the item master as a variant matrix, not a flat product list: motorcycle model-variant-color (1.1); phone brand-model-storage/RAM-color (1.2); appliance specs incl. capacity, inverter, DOE energy-label data (1.3). Why: SKU explosion must stay structured.
- Big-ticket units are serialized one-per-record: engine no. + chassis/frame no. (+ plate) for motorcycles, IMEI(s) per phone (dual-SIM = two IMEIs), serial per major appliance. The system prevents double-selling a serial. Why: invoices, LTO registration, warranty, theft/blacklist checks and returns-fraud prevention all key on it (1.1, 1.2, 1.3).
- Give serialized units an explicit status lifecycle. Motorcycle: on-hand -> demo -> sold -> released -> registered -> (repossessed) (1.1). Appliance: warehouse -> showroom display -> sold -> delivered -> installed -> (repossessed) (1.3). Why: display, demo and repossessed units are real inventory states with their own accounting.
- Stock is visible per location/bin, not just per branch, with statuses available, reserved, in-transit, damaged, display (1.4). Why: inventory accuracy and custody are accounting issues.
- Capture barcode/serial/IMEI at receiving, POS sale and delivery as mandatory points. Why: ties the physical flow to records and prevents "ghost" inventory (1.4).
- Valuation: FIFO cost layers (per serial for big-ticket lines), lower-of-cost-or-NRV write-downs for damaged/obsolete stock, markdown approvals (1.4). Freight-in is capitalized into inventory (PFRS/IAS 2); freight-out is distribution expense; FOB terms decide when goods are on the books (1.4).
- Used/trade-in units live in separate inventory at appraised value as acquisition cost, with their own costing (1.1, 1.2, 1.3).

**Purchasing, transfers, logistics**
- Enforce the 3-way match (PO -> supplier delivery receipt/receiving inspection -> supplier invoice) before any AP posting; partial deliveries and back orders are workflow states (1.4, 1.13).
- Inter-branch transfers: transfer order -> dispatch -> in-transit -> receipt-and-verify. "Goods in transit" is a real GL account that must reconcile (1.4).
- PO status machine: open -> acknowledged -> partially received -> closed; RFQ/canvass (2-3 quotations, PH practice) attached as audit evidence (1.13).
- Vendor master carries TIN, terms and tax status feeding withholding tax and input VAT; BIR-registered supplier invoices support input VAT (1.13).
- A generalized delivery module (order -> pick -> pack -> ship -> proof of delivery) that appliance installation jobs plug into (1.3, 1.4).

**Sales, credit and receivables**
- Support cash and installment sales: downpayment + monthly amortization schedule, add-on vs. diminishing interest, monthly interest-income recognition for in-house financing (1.1). Build one amortization engine and reuse it for motorcycles, phones and appliance pautang (1.2, 1.3).
- Per-customer/per-unit installment ledger: aging, past-due notices, penalties, collections, repossession; appliance credit adds co-makers, promissory notes and collection routes (1.1, 1.3).
- The motorcycle financing workflow is a tracked status chain: credit application -> CI -> approval -> downpayment -> unit release -> chattel mortgage -> OR/CR release (1.1).
- Third-party financing (Home Credit-type, card 0%) needs approval documents, financier payout schedules and settlement reconciliation (1.2, 1.3).
- Warranty claims to principals/brands are receivables (or contra-revenue); dealer incentives, rebates and co-op funds are accrued and reconciled monthly (1.1, 1.5).
- Separate revenue streams get separate revenue/COGS lines and departmental P&L: unit/parts/service (1.1); units/accessories/e-load commissions/service/postpaid commissions (1.2); major/small/parts/service/delivery/financing income (1.3).

**Marketing and pricing**
- Tag every promo transaction with its DTI permit number to produce redemption and liquidation reports (1.3, 1.5).
- Senior citizen/PWD discounts (RA 9994, RA 10754): 20% discount plus VAT exemption with ID capture, displayed separately on BIR invoices (1.5).
- Marketplace sales (Shopee/Lazada/TikTok Shop): book commissions and fees separately and reconcile settlements to bank deposits (1.5).
- The discount authority matrix is a system permission, not store policy (1.5, 1.11).
- Customer/CRM data carries RA 10173 consent and purpose-limitation flags (1.5).
- DTI Consumer Act: "No Return, No Exchange" is prohibited; RMA/replacement must be traceable by IMEI/serial (1.2).

**Hospitality and commissary**
- Advance deposits and banquet deposits are liabilities/deferred revenue until earned (1.6).
- Service charge is collected in trust and distributed to staff per DOLE rules: book it as a liability with a distribution register, never as sales revenue (1.6, 1.8).
- Guest charges post to the guest ledger; company/OTA billings to the city ledger; OTA remittances are reconciled against reservations (1.6).
- Night audit closes and locks each business day; occupancy, ADR and RevPAR are produced daily (1.6).
- Departmental P&L follows USALI (rooms, F&B, other operated departments) (1.6).
- Commissary runs production orders (plan -> material issue -> produce -> FG receipt), BOM/recipes with batch scaling and yield %, standard vs. actual costing, lot/batch traceability supplier lot -> batch -> branch with FEFO and expiry (RA 10611), and a transfer pricing engine (cost or cost-plus) so branch and consolidated P&Ls stay correct (1.7).

**Branch, people, IT, audit, go-live**
- Enforce cashier session sequence: count float, open session, handover with counts/sign-offs, end-of-day count and Z-report close; variances logged immediately (1.11).
- One employee master feeds payroll, commissions and system access; one person may hold roles in two businesses; access is derived from HR status (joiners get it, leavers lose it) (1.8, 1.10).
- 13th month accrues at 1/12 per month; commissions are computed from actual CAS sales transactions (1.8).
- Offline POS keeps selling during outages, with queued sync, duplicate detection and gap-free invoice numbering intact (1.10).
- Updates must not break BIR accreditation; staged rollout per branch (1.10). New CAS must be accredited before use, so cutover is sequenced with accreditation (1.16).
- Segregation of duties: nobody receives goods, records the receipt and approves payment; enforced as a role-conflict matrix (1.14).
- Immutable audit log plus a standard exception-report pack (voids, discounts, adjustments, deletions, after-hours postings) and traceability of any figure to its source document (1.14).

## How to apply

**Before designing or coding a feature for a business line**
1. Identify the line(s) and open only those reference files (see map). Note cross-line reuse explicitly: amortization engine (1.1/1.2/1.3), serial tracking (1.1/1.2/1.3/1.4), delivery module (1.3/1.4), job orders (1.1 service, 1.2 repair, 1.3 aircon service).
2. List the documents, statuses, sub-ledgers, revenue lines and KPIs the reference names for that feature. Each becomes a table, enum/state table, GL mapping or report.
3. Hand the workflow to cas-business-analysis for the state machine and CRUDE matrix; hand postings to cas-posting-engine-accounting; hand tax/invoice rules to cas-ph-tax-bir-compliance.

**Serialized inventory checklist (DDL / model code)**
- Unique constraint on the serial identifier per item type (engine no., chassis no., IMEI, appliance serial); a phone row may carry two IMEIs.
- Status column driven by a state table, not booleans; location (warehouse/bin/branch) on every unit.
- Serial captured at receiving, sale and delivery; sale rejected if the unit is not in a sellable state.
- Sales invoice template prints engine/chassis (and plate when present) for motorcycle units.

Illustrative shape (PostgreSQL; names are suggestions, align with cas-database-data conventions):
```sql
CREATE TABLE inventory_unit (
  unit_id        BIGSERIAL PRIMARY KEY,
  item_variant_id BIGINT NOT NULL,
  serial_kind    VARCHAR(20) NOT NULL,   -- ENGINE_CHASSIS / IMEI / SERIAL
  serial_primary VARCHAR(64) NOT NULL,   -- engine no. / IMEI 1 / serial
  serial_secondary VARCHAR(64),          -- chassis no. / IMEI 2
  unit_status    VARCHAR(20) NOT NULL,   -- from the line's status state table
  location_id    BIGINT NOT NULL,
  UNIQUE (serial_kind, serial_primary)
);
```

**Installment / amortization work**
- One engine parameterized by interest method (add-on vs. diminishing), term, DP; schedule rows are generated, stored, and never silently altered (altered schedules are a 1.14 fraud red flag; changes go through an audited transition).
- Interest income recognized monthly; penalties posted per policy; repossession moves the unit back to inventory with its own state.

**Money-flow features: decide liability vs. revenue first**
- Service charge, advance/banquet deposits, protection plans (possibly deferred over coverage, 1.2), e-load wallet balances, marketplace and OTA settlements: write the classification in the spec and get it confirmed by the external CPA before coding.

**Dashboards and departmental reporting**
- Build KPIs from the lists in each reference (e.g. dealership units/month, DSO; retail attach rate, aging; logistics fill rate, on-time delivery, shrinkage %; hotel occupancy/ADR/RevPAR, food cost %; commissary yield %, cost variance; branch over/short, voids; HR labor cost %; IT uptime, backup success). Define them in the KPI dictionary (cas-database-data) rather than per screen.

**Branch/cashier and audit features**
- Model cashier session as a state machine (open -> handover -> closed with Z-report); blind counts are generated by the system; voids/discounts require permission and leave audit records.
- For every new feature ask: which fraud red flag (1.14) could this enable, and which exception report detects it?

**Go-live / migration work**
- Provide migration templates with validation: COA mapping, opening trial balance, cleaned customer/vendor masters, counted inventory with serials/IMEIs at cut-off, installment contract balances; produce old-vs-new trial-balance tie-out reports (1.16).
- Cutover away from peak season, parallel run, per-branch or big-bang decision, sequenced with BIR accreditation.

## Governed by COMMON_STANDARDS v1.1.0

This skill is a project extension of `COMMON_STANDARDS_VIBE_CODING_v1.1.0.txt` (see `CLAUDE.md` and `docs/project-profile.md`). Where they differ, the baseline wins unless this skill is stricter. Current law outranks both.

- **Default risk tier (§28):** Tier 3 for features that post or price; Tier 2 otherwise.
- **Baseline rules that bite hardest here:** §1 (scope and stakeholders), §7 (work items per business line), §20, AI-CODE-002.
- **Note:** Domain rates and percentages in the references (service charge, discounts) are UNKNOWN until verified and recorded with a source.
- Report substantial work in the §21 format, and keep lifecycle, verification, gate, approval and release status separate (§5).

## Reference map

Read only the rows relevant to the task.

| File | Covers | Read when |
|---|---|---|
| `references/1.01-industry-domain-motorcycle-sales-and-dealership-operations.md` | Model-variant-color matrix, engine/chassis serials, cash vs. installment, financing workflow, interest, trade-ins, LTO/MVUC/CTPL, DST, parts, service JOs, warranty claims, dealer incentives, departmental P&L, dealership KPIs | Any dealership, installment, serial or job-order feature |
| `references/1.02-industry-domain-mobile-phone-sales-and-retail-operations.md` | IMEI tracking, SIM registration (RA 11934), e-load wallets/commissions, postpaid commissions, accessories, device financing, pre-owned, RMA/DTI returns, protection plans, aging/markdowns | Phone retail, e-load, IMEI, RMA, protection plan features |
| `references/1.03-industry-domain-appliance-sales-and-retail-operations.md` | DOE energy labels, serial tracking, delivery/installation, display units, pautang credit, third-party financing, after-sales service, trade-in/disposal, DTI promo permits | Appliance retail, delivery/installation, in-house credit |
| `references/1.04-industry-domain-company-logistics-and-distribution-operation.md` | Warehouse ops, stock statuses, 3-way match, transfers/goods in transit, fleet, provincial distribution, freight accounting, RTV, custody controls, capture points, valuation | Inventory, receiving, transfers, delivery, freight, valuation |
| `references/1.05-industry-domain-marketing-activities-and-operations.md` | Promo calendar, DTI permits/liquidation, senior/PWD discounts, digital ads, marketplaces, chat orders, loyalty/RA 10173, discount authority, lead funnel, co-op funds, marketing ROI | Promos, discounts, POS pricing, marketplace reconciliation, CRM |
| `references/1.06-industry-domain-hotel-and-restaurant-operations.md` | Rooms/rates, reservations, night audit, OTA commissions, guest folio/city ledger, USALI, recipe costing, F&B POS, service charge, banquets, DOT, PMS integration, hospitality KPIs | Hotel/restaurant features, folios, service charge, USALI P&L |
| `references/1.07-industry-domain-commissary-operations.md` | Production orders, BOM/recipe scaling, cold chain/FEFO, lot traceability, FDA/RA 10611, production costing, yield/waste, transfer pricing, outlet distribution | Commissary, BOM, costing, lot tracking, transfer pricing |
| `references/1.08-hr-and-payroll-operations.md` | Employee 201 master, attendance/biometrics, shifts, leaves, government contributions, 13th month, commissions, service-charge distribution | HR/payroll operations features (statutory rules live in cas-ph-tax-bir-compliance) |
| `references/1.10-it-operations-and-business-continuity.md` | Multi-branch infra, offline POS, backups/DR, power resilience, version discipline vs. accreditation, user admin, monitoring | Deployment, offline, backup, admin console design |
| `references/1.11-store-branch-operations.md` | Opening/closing, shift handover, daily branch report, store audits/blind counts, price/promo execution, branch KPIs | Cashier sessions, Z-report, daily branch reports |
| `references/1.13-procurement-and-supplier-management.md` | Vendor master/TIN, canvassing, PO lifecycle, supplier scorecards, contracts/rebates, payment terms | Vendor, PO, AP scheduling features |
| `references/1.14-internal-audit-and-fraud-prevention.md` | SoD, cash/inventory/receivables fraud red flags, exception reporting, audit programs | Permissions, exception reports, any feature touching cash, stock or receivables |
| `references/1.16-implementation-and-change-management.md` | Data migration/opening balances, cutover, accreditation timing, training, SOPs, hypercare, change leadership | Migration tooling, cutover plans, training/in-app help planning |

## Related skills

- cas-posting-engine-accounting - GL postings, COA, close, treasury, fixed assets, consolidation and the other domain sections (1.0, 1.9, 1.12, 1.15, 1.17).
- cas-ph-tax-bir-compliance - VAT, DST, withholding, e-invoicing, payroll statutory computations, accreditation.
- cas-business-analysis - turning these domain workflows into state machines, CRUDE matrices, BRD/SRS and research dossiers.
- cas-module-plugins-variants - per-industry module families and variants (e.g. job orders across lines).
- cas-offline-sync-pos - offline POS, peripherals, gap-free numbering.
- cas-database-data - DDL, master data, KPI dictionary, dashboards.
- cas-audit-trail-iam - audit log, role-conflict enforcement, access from HR status.
- cas-javafx-ui-reports - screens, invoices and departmental report layouts.
- cas-project-governance - routing table across all skills.

## Regulatory note

Each reference ends with a verify warning, and they apply here too. LTO/MVUC/CTPL, DST on vehicles, SIM Registration Act IRR, DTI promo and consumer rules, DOE labeling, senior/PWD discount IRRs, DOLE service-charge and labor rules, DOT accreditation, FDA licensing and RA 10611 IRR, freight VAT, marketplace and OTA fee schedules (the 15-25% OTA commission in 1.6 is illustrative) all change. Verify against the current agency publication (bir.gov.ph, lto.gov.ph, dti.gov.ph, doe.gov.ph, dole.gov.ph, tourism.gov.ph, fda.gov.ph, NTC) and carry rates, thresholds and required wording as effective-dated, source-cited data confirmed by the external CPA or compliance officer. Do not hard-code them.
