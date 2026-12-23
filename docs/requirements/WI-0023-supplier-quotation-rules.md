# WI-0023 Supplier Quotation: final rules (DRAFT)

| Field | Value |
|---|---|
| Work item | WI-0023 |
| Module | `legacy/cas-poqt` (quotation part) and `legacy/cas-po` (the PO's quotation lookup). Edit allowed by **APR-0016** (owner in chat 2026-12-22: "Yes, approve both"). |
| Source | `PO Quotation Supplier Quotation.xlsx` (owner's workbook, 2026-12-22). IDs SQ-REQ, SQ-BR, SQ-FR, SQ-SF, SQ-US. |
| Overrides | Owner decisions in chat, 2026-12-22 ("Use your recommendations"), listed in section 10. Where the workbook and a decision disagree, the decision wins. |
| Status | **DRAFT**, for the owner's review. **Slices 1 to 5 built** (2026-12-22, section 12): unit tests pass, not yet tested on screen. |
| Last updated | 2026-12-22 |

Marks used: **Proposed** = my reading where the workbook is silent or contradicts itself; the owner confirms or changes it when reviewing. **UNKNOWN** = a value only the business can give; the rule is not built until it is given. **BLOCKED** = needs an approval this project does not have yet.

## 1. Scope

- Supplier quotations in **every industry and category** that has PO menus, as for the request (D11). The workbook's applicability sheet uses its own codes (MC, MP, VEH) that do not match the Industry table, but every row says "All industries / All categories".
- Two kinds (SQ-BR-005): **request-based** (`sSourceNo` / `sSourceCd` = a Confirmed internal request) and **direct** (no source request).
- Existing tables only: `PO_Quotation_Master`, `PO_Quotation_Detail`, `PO_Quotation_Request_Supplier`, `Transaction_Status_History`, `Transaction_Attachment`. Every field the workbook names already exists. **No schema change.**
- Existing screens are extended: Entry, Confirmation, Approval, History. New: the comparison and award screen, and the quotation reports.
- The PO side (cas-po): only the quotation lookup and the ordered-quantity limit change (section 7).

## 2. Status codes (D1)

| Code | Name shown | Meaning | Set by |
|---|---|---|---|
| 0 | OPEN | Draft: created on invitation, or a direct quotation | Invitation (automatic) or New |
| A | FOR APPROVAL | An encoder confirmed it; waits for a supervisor | An encoder's Confirm |
| 1 | CONFIRMED | Prices fully encoded, ready for comparison | A supervisor or higher |
| 2 | **SELECTED** (was "Approved") | Awarded; can be the source of a PO | Approval of the award (section 5) |
| 5 | POSTED (fully ordered) | Every awarded quantity is on POs | The system (section 7) |
| 3 | CANCELLED | Closed with a reason | A supervisor or higher; or the system when no line is awarded |
| 4 | VOID | Discarded draft | Any user level, from Open |

- **No data conversion.** The workbook's code 7 SELECTED is stored as the existing 2, and the workbook's closure is the existing 5. The PO lookup (status 2) and the request's served count (2 and 5) stay as they are. On the test DB: 0 ×17, 1 ×3, 2 ×8, 3 ×1, 4 ×11, 5 ×10.
- **9 RETURNED is no longer used** (the workbook has no Return). No quotation is at 9 on the test DB. **Proposed**: Disapprove replaces Return (section 3).

## 3. Status changes

| From | To | Who | Conditions | Rule |
|---|---|---|---|---|
| (invitation) | 0 Open | System | Section 4 | SQ-BR-029 |
| (new, direct) | 0 Open | Encoder or higher | A reason in remarks | SQ-BR-031 |
| 0 Open | 0 Open (edit) | Encoder or higher | Only an Open quotation is edited; removed lines are tagged `cReversex '-'` | SQ-BR-016 |
| 0 Open | A For Approval | Encoder | Confirm checks (section 6) | SQ status sheet, D4 |
| 0 Open | 1 Confirmed | Supervisor or higher | Confirm checks | SQ-FR-012 |
| A For Approval | 1 Confirmed | Supervisor or higher, not the preparer | | D3, D4 |
| A For Approval | 4 Void | Supervisor or higher (Disapprove), with a reason | **Proposed**, same as the request | |
| 0 Open | 4 Void | Any user level, no approval | | SQ-BR-024 |
| 1 Confirmed | 2 Selected | Approver per the matrix level, not the preparer | Award approved (section 5); not expired | SQ-BR-019 to 023, 025 |
| 1 Confirmed | 3 Cancelled | System, on award approval | No line of it was awarded; remarks say so | SQ-BR-023 |
| 1 Confirmed | 3 Cancelled | Approver (Disapprove), with a reason | **Proposed**: SQ-BR-017 allows "disapprove" but gives no target status | |
| 1 Confirmed or 2 Selected | 3 Cancelled | Supervisor or higher, with a reason | No PO (not cancelled or void) uses it | SQ-BR-024 |
| 2 Selected | 5 Posted | System | Every awarded quantity is ordered | SQ-BR-027 |
| 5 Posted | 2 Selected | System | A PO line from it is cancelled, so it is no longer fully ordered | **Proposed**, as the request reopens |

- A Confirmed quotation is read-only (SQ-BR-017).
- Every status change writes `Transaction_Status_History` with the user, date and time, and remarks; the history viewer shows names, not IDs (SQ-BR-028, SQ-BR-034). Existing.

## 4. Supplier invitation and automatic quotation (D7)

| Rule | Detail | Ref |
|---|---|---|
| Where | The supplier list of a Confirmed request (the request's Approval screen, as now). | SQ-FR-002 |
| Which requests | Confirmed and not fully served (WI-0022 rule). | SQ-BR-001 |
| Supplier | Active in the supplier master, with address, contact and terms. | SQ-BR-002 |
| No duplicate | A supplier is invited once per request (lines not tagged `-`). | SQ-BR-003 |
| Automatic quotation | Saving an invited supplier creates one Open quotation: the request's branch, category, industry (from the category), the supplier with company, address, contact and terms, `sSourceNo` / `sSourceCd`, and the request's **unserved** items with their unserved quantity, unit price 0. | SQ-BR-029, SQ-FR-006 |
| One per supplier | A supplier has one active (not cancelled or void) quotation per request. | SQ-BR-007 |
| Invited only | A request-based quotation can no longer be started by hand from the Entry screen; it comes only from an invitation. | SQ-BR-006 |
| Removing an invitation | Tags the line `cReversex '-'` and **voids** its quotation if still Open (**Proposed**: SQ-BR-003 says "cancelled", but SQ-BR-024 allows only Void from Open). Refused if the quotation is past Open. | SQ-FR-003 |
| Send status (D6) | A "Mark as sent" action sets `cSendStat` 1 for the selected invited suppliers. **No email is sent** until mail is set up (SQ-FR-004 deferred). | SQ-BR-004 |

## 5. Comparison, award and approval (D2, D3, D8)

| Rule | Detail | Ref |
|---|---|---|
| Comparison screen | All Confirmed, unexpired quotations of one request side by side per item: unit price, discount, net price, terms, freight, validity, total. The lowest net price per item is highlighted. Direct quotations are compared with other direct quotations of the same category for the same items. | SQ-BR-018, SQ-FR-013 |
| Net price | **Proposed**: unit price less the line discount rate and discount amount, as the quotation already computes per line. Header discounts, VAT and freight are shown but not used to pick the lowest. | |
| Award | One quotation per item. Awarding a line that is not the lowest net price needs remarks. | SQ-BR-019, SQ-BR-020 |
| Approval | Approving the award sets each quotation with an awarded line to 2 Selected, tags its non-awarded lines `-`, and cancels (3) each compared quotation with no awarded line, with remarks. | SQ-BR-023, SQ-FR-015 |
| Approval level | Uses the existing authorization matrix (`xxxSysAuth_Matrix_Master`, `MatrixAuthChecker`), as the PO does, on each selected quotation's total. **UNKNOWN**: the quotation's amount ranges and levels. The matrix has only the PO's "Engineering Purchases" ranges. Not built until the ranges are given (they need the data owner's approval, Tier 3). | SQ-BR-021 |
| No self-approval | The preparer of a quotation cannot approve its award (D3). | SQ-BR-022 |
| Substitute items | A line with a substitute (`sReplacID`, `sReplacDs`) cannot be approved until the substitute is an active stock item of the same category. It counts against the requested item. | SQ-BR-013 |
| Request served | Approval updates the request's served quantity and posts it when fully served (existing WI-0022 logic). Direct quotations update no request. | SQ-FR-016, SQ-BR-032 |

## 6. Save and confirm checks (D10)

| Check | When | Ref |
|---|---|---|
| Supplier reference no. is filled | Confirm | SQ-BR-009 |
| Supplier reference no. is unique for the supplier (among quotations not cancelled or void) | Save and Confirm | SQ-BR-009 |
| Reference date is not later than the transaction date | Save | SQ-BR-009 |
| Validity date is filled and on or after the transaction date | Confirm | SQ-BR-010 |
| Request-based: every item is on the source request and the quantity does not exceed its unserved quantity | Save (existing) | SQ-BR-011 |
| Direct: every item is an active stock item of the quotation's category | Save | SQ-BR-011 |
| Unit price greater than 0 on every included line | Confirm | SQ-BR-012 |
| Discount rate 0 to 100; discount amount not more than the line gross | Save | SQ-BR-012 |
| Direct: remarks (the reason) are filled | Save | SQ-BR-031 |

Removed lines (`cReversex '-'`) are not checked.

## 7. Validity and the PO link

| Rule | Detail | Ref |
|---|---|---|
| Expired | `dValidity` before the server date. An expired quotation cannot be compared, approved, or used for a PO. | SQ-BR-025 |
| Nearing validity | Flag shown on the screens and lists. **UNKNOWN**: how many days before the validity date. Not built until given. | SQ-FR-018 |
| PO lookup (cas-po) | Offers only Selected (2) quotations that are not expired and not fully ordered. | SQ-BR-026 |
| Ordered quantity | Per awarded line: the quantity on PO lines with `sSourceCd 'POQt'` and `sSourceNo` = the quotation, on POs that are not cancelled or void. | SQ-FR-019 |
| Order limit (cas-po) | A PO line may not exceed the awarded quantity less what is already ordered. | SQ-BR-026 |
| Closing | Fully ordered → 5 Posted; reopened to 2 if no longer fully ordered (section 3). | SQ-BR-027 |
| Tracker | The quotation screens show awarded, ordered and remaining quantity per line. | SQ-SF-014 |

## 8. Amounts and tax: BLOCKED (D5)

The workbook's formula (SQ-BR-014, SQ-BR-015) differs from the current computation (`POQuotation.computeFields`):

| | Workbook | Current code |
|---|---|---|
| VAT when added on top (`cVATAdded` 1) | Computed on the net amount | 12% of (gross + freight − discounts), rate fixed in the code |
| VAT when prices include VAT | Extracted from the prices | Still computed as 12% on top; the total is not increased |
| Withholding tax (`nTWithHld`) | Deducted from the total | Not deducted |
| Freight | Added after VAT | Inside the VAT base |

**The current computation is kept unchanged.** A tax formula is Tier 4 and needs the external CPA (not yet named), and the standing rule is never to change the VAT computation. SQ-BR-014 and SQ-BR-015 stay **BLOCKED** until the CPA reviews them.

## 9. Other features

| Feature | Detail | Ref |
|---|---|---|
| Direct quotation | New on the Entry screen without a source request: branch, category (industry from it), supplier, reference, validity and a required reason; items from the stock lookup filtered by category. Tagged "Direct" on lists, the comparison screen, the approval queue and reports. | SQ-REQ-018, SQ-FR-024, SQ-FR-025 |
| Access scope | As the request (WI-0022 D14): the menu's industry and category plus the user's own branch on lists and lookups; reports as the request report. | SQ-BR-030 |
| Attachments | Existing. Viewable at every status; removable only while Open. | SQ-BR-033 |
| Print | New quotation printout: supplier, items, prices, totals, terms, validity, and the encoder (with date and time), confirmer and approver names; a step not yet done prints blank. No template exists today. | SQ-FR-021, SQ-BR-035 |
| Reports (D12) | Register, comparison, award summary, and supplier price history by item, under Others > Reports, for the same industries as the request report. | SQ-FR-022 |

## 10. Owner decisions (2026-12-22, "Use your recommendations")

| # | Decision |
|---|---|
| D1 | Keep the existing codes: 2 is shown as SELECTED, 5 stays POSTED (fully ordered). No data conversion. |
| D2 | Approval levels use the existing authorization matrix, by amount. |
| D3 | The preparer may not approve their own quotation's award. |
| D4 | An encoder's Confirm submits the quotation (For Approval); a supervisor confirms it, as for the request. |
| D5 | Keep the current VAT and withholding computation; SQ-BR-014 and 015 are blocked until the CPA reviews them. |
| D6 | No email for now: "Mark as sent" sets the send status. Email later, once mail is set up. |
| D7 | Inviting a supplier creates the Open quotation automatically. |
| D8 | Build the comparison and award screen. |
| D9 | Block expired quotations from comparison, approval and the PO. The "nearing" number of days is **UNKNOWN**. |
| D10 | Tighter checks: unit price above 0; supplier reference required before Confirm and unique per supplier; direct quotations need a reason and approval. |
| D11 | All industries, as for the request. |
| D12 | Build the four reports under Reports, as for the request. |

## 11. Open before building

| # | Item | Needed from |
|---|---|---|
| O1 | Edit approval for `legacy/cas-poqt` (quotation part) and `legacy/cas-po`: **given**, APR-0016 (2026-12-22) | Done |
| O2 | The "nearing validity" number of days (D9) | Owner / purchasing |
| O3 | The quotation's approval amount ranges and levels for the matrix (D2) | Owner, then the data owner |
| O4 | The **Proposed** rows: Disapprove targets, Void (not Cancel) when an invitation is removed, reopening from 5 to 2, net price for "lowest" | Owner, when reviewing this file |
| O5 | The tax formula (section 8) | External CPA |

## 12. Suggested build order

1. Status names, checks (section 6), Void/Cancel/Disapprove rules, direct-quotation reason. **Built 2026-12-22** (cas-poqt 255 tests pass; cas-po 258 and cas-app 56 pass; not run on screen). Not in this slice: "direct items are active stock items of the category" (section 6) and direct quotations for industries other than 05 and 09; both are in slice 2, with the Entry screen. The Proposed Disapprove targets (A to Void, 1 to Cancelled) are built as written and wait for O4.
2. Automatic quotation on invitation and "Mark as sent". **Built 2026-12-22** (cas-poqt 277 tests pass; cas-po 258 and cas-app 56 pass; not run on screen, no database test). What was built:
   - Saving the supplier list of a Confirmed request compares it with the saved rows. A supplier included now that was not saved, or was saved removed, gets one Open quotation, inside the same database transaction (an error rolls the whole save back). None is made when the supplier already has an active quotation for the request (SQ-BR-007). Removing a supplier voids its quotation while Open and refuses the save once the quotation is past Open (O4).
   - A saved supplier of a Confirmed request can no longer be changed to another supplier or company; it is unticked and the new one added on a new row (otherwise the quotation would belong to the wrong supplier).
   - "Mark as Sent" on the request's Approval screen (Confirmed requests, saved and included suppliers, under the EXPORT access key) sets `cSendStat` 1. No email.
   - An Open quotation now saves with totals of 0 (prices not in yet); the totals must be above 0 at Confirm. Was above 0 at every save.
   - Direct quotations are allowed in every industry (was 05 and 09 only), and their stock items must be active items of the quotation's category (SQ-BR-011). Lines with only a description are not checked.
   - The Entry screen no longer starts a request-based quotation by hand (SQ-BR-006); it tells the user to invite the supplier. Invitations saved before this change have no quotation: untick the supplier, save, tick it again and save.
   - Not built: an invitation made while the request is still Open gets no quotation, because the supplier list is edited only on Confirmed requests.
3. Comparison and award screen with approval (the matrix part waits for O3). **Built 2026-12-22** (clean builds: cas-poqt 298 tests pass; cas-po 258 and cas-app 56 pass; not run on screen, no database test). What was built:
   - "Compare and Award" on the quotation Approval screen, for a Confirmed quotation (APPROVE access key). It opens a window with one row per quotation line, grouped by item: unit price, discount, net price, substitute, terms, freight, validity, quotation total. The lowest net price is bold and starred, and the award starts on it.
   - Request-based: the Confirmed, unexpired quotations of the request. Direct: the Confirmed, unexpired direct quotations of the same industry, category and branch that quote at least one item of the opened quotation.
   - One quotation per item. Awarding a line that is not the lowest needs a reason, kept in the status history of the selected quotation.
   - **Proposed** (O4): awarding and approving are one step. The approver is a supervisor or higher (or one who enters their credentials) who prepared none of the awarded quotations (D3). The approval level by amount (D2, SQ-BR-021) is still not built (O3).
   - Approving, in one database transaction: each awarded quotation becomes 2 Selected with its other lines tagged `-`, and must not serve more than the request still needs. Each compared quotation with no awarded line becomes 3 Cancelled with remarks. Then the request is posted when fully served. Any error rolls everything back.
   - Before approving: an awarded substitute must be an active stock item of the quotation's category (SQ-BR-013); an awarded quotation that expired since loading is refused.
   - Approve on the Approval screen now applies only to a quotation waiting for approval (A). A Confirmed quotation is selected only through the award. cas-po's "back to Selected" (5 to 2, when its PO is cancelled) still uses Approve; the preparer check there was removed, because the system does it.
   - Fixed: `POQuotationRequest.isSavedInvitation` was protected but the request Approval screen calls it. The slice 2 builds passed only because they were incremental; this slice's builds are clean.
4. Validity block and the PO link in cas-po (the "nearing" flag waits for O2). **Built 2026-12-22** (clean builds: cas-poqt 304 tests, cas-po 275, cas-app 56, all pass; not run on screen, no database test). What was built:
   - **Ordered quantity** (`QuotationOrders`, cas-poqt): per awarded line (`+`, quantity above 0), the quantity on PO lines with `sSourceCd 'POQt'` and `sSourceNo` = the quotation, on POs that are not cancelled (3) or void (4). An Open or Returned PO counts. A substitute is ordered under its own stock ID. An item quoted on two lines is filled in line order.
   - **PO lookup** (cas-po): only Selected (2), unexpired quotations with an awarded line still to order. A quotation may now feed several POs (before: one PO per quotation).
   - **Adding the lines**: refused if the quotation is not Selected or has expired. Only awarded lines are added (lines the award removed are skipped), each with what is left to order. The unit price is computed as before. NOTE: the header VAT and discount split still counts every quotation line, removed ones included; a question for accounting with the existing note.
   - **Order limit** (PO validator, every PO status change but Cancel and Void, and saving a confirmed PO): the quotation is Selected or Posted; each item is an awarded item; the PO's quantity is no more than awarded less what other POs ordered. Confirming a PO also needs the quotation to be unexpired.
   - **Closing**: after a PO status change (Confirm, Cancel, Void, Return) or an edit of a confirmed PO, each of its quotations is posted (5) when fully ordered, or goes back to Selected (2) when it no longer is (Proposed, O4). The PO no longer saves the quotation itself.
   - **Tracker**: "Ordered" on the quotation History screen (Selected or Posted) shows awarded, ordered and remaining per line.
   - **Award** (slice 3 change): an awarded item with no stock ID and no substitute is refused, because a PO line must be a stock item.
   - Kept as found: the PO's quotation-variance check (matrix approval when PO quantity or price differs from the quotation) compares with the quoted quantity, so a partial order of a quotation may ask for matrix approval. Changing it is an authorization rule (Tier 3) for the owner. **Owner 2026-12-22: keep it as is for now.**
5. Printout and reports. **Built 2026-12-22** (clean builds: cas-poqt 317 tests, cas-po 275, cas-app 56, all pass; the report queries were run read-only on the test DB without error; not run on screen). What was built:
   - **Printout** (SQ-FR-021, SQ-BR-035): "Print" (Ctrl+P, PRINT access key) on the quotation History screen, any status. Portrait page built in code (no report file): company, quotation no., date, supplier, branch, category, source (the request or "Direct"), reference and its date, terms, validity, status, remarks; the included lines (`+`) with quantity, unit price, discount rate and amount, net price and amount; the totals **as saved** (gross, discount %, additional discount, freight, VAT rate and amount, withholding, total; nothing recomputed); "Encoded by" (sPrepared, with dPrepared), "Confirmed by" and "Approved by" (the latest active status history row to 1 and to 2, with its date and time). A step not yet done prints blank: no confirmer before Confirmed, no approver before Selected.
   - **Reports** (D12, SQ-FR-022): a new screen "Supplier Quotation" (`POQuotationReportController`, PRINT access key) with the date range (quotation date), industry, category, branch, supplier and item filters; each report opens in the report viewer.
     - Register: one row per quotation, every status.
     - Comparison: the lines of **Confirmed** quotations (waiting for the award), grouped as the comparison screen groups them (the request; direct: industry, category and branch), per item, lowest net price first and marked "Lowest".
     - Award summary: the awarded lines of Selected and Posted quotations, with the awarded amount, what POs ordered (not cancelled or void) and what is left (the tracker's rule).
     - Supplier price history by item: the lines of Confirmed, Selected, Posted and Cancelled quotations per item, newest first.
     - Direct quotations show "Direct" in the Source column (SQ-FR-024, SQ-FR-025).
   - **Access scope** (SQ-BR-030): a menu of an industry other than the main or general one locks industry, category and branch to the menu's industry and category and the user's branch, and filters on the exact codes (the request report filters on names).
   - **Menu**: `legacy/cas-poqt/docs/deploy/WI-0023-01-quotation-report-menu.sql`, new item 2500000302 under Others > Reports for the same 17 industry / category rows as the request report. Run on the test DB 2026-12-22 (1 + 17 rows); not on production.
   - **Proposed** (O4, my reading; the workbook names the reports only): the columns of each report; the comparison report covers Confirmed quotations only; the award, comparison and price reports use included lines only, so the lines the award tagged `-` on a Selected quotation (not awarded) do not appear in the price history.
