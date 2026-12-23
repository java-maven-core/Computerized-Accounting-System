# WI-0024 PO Cancellation: final rules (DRAFT)

| Field | Value |
|---|---|
| Work item | WI-0024 |
| Module | `legacy/cas-po` (PO Cancellation: `POCancellation`, `POCancellationValidator*`, `POCancellationStatus`, `POCancellationRecords`, the six `POCancellation_*` screens) and the PO's status procedures it calls. Edit allowed by **APR-0017** (owner in chat 2026-12-22: "Use your recommendations"). |
| Source | `PO Cancellation.xlsx` (owner's workbook, 2026-12-22). IDs PC-OBJ, PC-BR, PC-FR, PC-SF, PC-US. The workbook has two rules tabs ("Business Requirements" and "Business Rules") that reuse the same PC-BR numbers with different text; this file names the tab where it matters. |
| Overrides | Owner decisions in chat, 2026-12-22 ("Use your recommendations"), listed in section 10. Where the workbook and a decision disagree, the decision wins. |
| Status | **DRAFT**, for the owner's review. **Slices 1 to 4 built** (2026-12-22), **slice 5 prepared** (2026-12-23; repair and menu scripts run on the test DB; section 11): unit tests pass, not yet tested on screen. |
| Last updated | 2026-12-22 |

Marks used: **Proposed** = my reading where the workbook is silent or contradicts itself; the owner confirms or changes it when reviewing. **UNKNOWN** = a value only the business can give; the rule is not built until it is given.

## 1. Scope

- PO Cancellation closes the undelivered (outstanding) quantity of a PO line. It never voids the PO; the PO's status changes only in the case of section 6.
- **All industries and categories**, as every workbook row says. The existing screens stay: General / spare parts / food (`POCancellation_Entry`, `_Confirmation`, `_History`) and units (`POCancellation_EntryAppliance`, `_ConfirmationCar`, `_HistoryAppliance`).
- Existing tables only: `PO_Cancellation_Master`, `PO_Cancellation_Detail`, `PO_Detail` (`nQuantity`, `nReceived`, `nCancelld`), `Transaction_Status_History`, `Transaction_Attachment`, and the inventory ledger through `InventoryTransaction.PurchaseOrder_Cancellation`. Every field the workbook names already exists. **No schema change.**
- On the test DB: 239 cancellations (0 Open ×34, 1 Confirmed ×201, 4 Void ×4), all industry 09, each covering one PO.

## 2. Status codes

| Code | Name | Meaning | Set by |
|---|---|---|---|
| 0 | OPEN | Draft; the PO is not changed | New, Save |
| 1 | CONFIRMED | In effect: the quantity is added to the PO line | A supervisor or higher (section 5) |
| 3 | CANCELLED | Reversed: the quantity is given back to the PO line | A supervisor or higher, with a reason |
| 4 | VOID | Discarded draft | Any user level, from Open |

- `POCancellationStatus.POSTED` (2) and `PostTransaction` exist in the code but the workbook has no Posted, and no row is at 2. **Proposed**: leave the code as is (no public method is removed) and offer no Post button.

## 3. Status changes

| From | To | Who | Conditions | Rule |
|---|---|---|---|---|
| (new) | 0 Open | Encoder or higher | Branch, date, company defaults (section 4) | PC-US-003 |
| 0 Open | 0 Open (edit) | Encoder or higher | Save runs no validation; empty lines are dropped | PC-BR-022, PC-FR-007 |
| 0 Open | 1 Confirmed | Supervisor or higher, own cancellation allowed | Confirm checks (section 5) | PC-BR-012, 013, 023 (BR tab) |
| 0 Open | 4 Void | Any user level, no approval | | PC-BR-025 |
| 1 Confirmed | 3 Cancelled | Supervisor or higher, with a reason | Section 7 | PC-BR-021, 025 |
| 3, 4 | (none) | | Final: never reopened or edited | PC-BR-026 |

- A Confirmed, Cancelled or Void cancellation cannot be edited (PC-BR-024, 026). **Today** Update refuses only Confirmed and Cancelled; Void must be refused too.
- Every status change writes `Transaction_Status_History` with user, date, time and remarks; the history shows names (PC-BR-027). Existing.
- No row is ever deleted (PC-BR-029).

## 4. Source PO and lines

| Rule | Detail | Ref |
|---|---|---|
| Eligible PO | Status **Approved (5), Posted (6) or Paid (7)**, with at least one line whose outstanding quantity is above 0. Decision 2: the workbook's codes (5, 2, 6) are read by name; code 2 (PROCESSED) is not eligible. **Today** the lookup offers 5 and 6 only. | PC-BR-001 |
| Outstanding | `nQuantity − (nReceived + nCancelld)`; never negative. | PC-BR-002, 017 |
| One PO | A cancellation covers one PO (`sSourceNo`, `sSourceCd` = PO's source code); every line's `sOrderNox` is that PO. Decision 5. A second PO is refused when picked. | PC-BR-003 (BR tab) |
| Header from PO | Company, supplier, category and industry come from the PO and are read-only; the industry is the category's. | PC-BR-004 |
| Lines | Only lines of that PO with an outstanding quantity; no item from outside the PO; no PO line twice. The cancel quantity defaults to the full outstanding quantity; the unit price comes from the PO line and is read-only. | PC-BR-008 to 010, PC-SF-005 |
| Amounts | Line amount = quantity × unit price; `nTranTotl` = sum; `nEntryNox` = number of lines. **Today** `nEntryNox` is saved as 0. | PC-BR-011 |
| Scope | Lists and the PO lookup show only the user's industry and category (as now). The cancellation lists already show only the user's branch. **The PO lookup shows only POs of the user's branch** (`PO_Master.sBranchCd`; owner 2026-12-22, O5: "own branch only"). Note: on the test DB, 67 of 239 existing cancellations were made at branch GCC3 for POs of other branches (W005, M0W1, GK01); that is no longer possible. | PC-BR-028 |

## 5. Confirm (decision 3)

- A supervisor or higher confirms, **without the authorization matrix** (PC-BR-012, 015 of the BR tab). A supervisor may confirm their own cancellation (PC-BR-013, BR tab). The Business Rules tab's "approval request" and "preparer shall not approve" are not used.
- An encoder's Confirm asks for a supervisor's credentials, as today; an encoder's credentials are refused ("User is not an authorized approving officer."). **Proposed**: same as PO Receiving.
- Checks, all at confirm (none at save):
  1. a reason in remarks (decision 7; only new confirmations, the 37 confirmed rows without one stay as they are);
  2. the PO is still eligible (section 4);
  3. at least one line with quantity above 0;
  4. each line's quantity is not more than the PO line's outstanding quantity **at that moment** (existing check: ordered ≥ received + already cancelled + this quantity).
- Confirm, in one DB transaction: status 1, history, each line's quantity **added** to `PO_Detail.nCancelld`, the inventory ledger (existing `PurchaseOrder_Cancellation`), and the PO closing check (section 6).

## 6. PO status (decision 4)

- The PO's status does not change, **except**: when, after the confirm, every line of the PO has `nCancelld = nQuantity` and `nReceived = 0` (nothing received, everything cancelled), the PO is tagged **Cancelled (3)** with remarks naming the cancellation.
- A PO with anything received keeps its status (Approved, Posted or Paid) even when nothing is left outstanding.
- The amount paid (`nAmtPaidx`) is never changed; refunds and credits are Finance's (decision 9, PC-BR-020).

## 7. Cancelling a confirmed cancellation (decision 6)

- A supervisor or higher, with a reason.
- Allowed only if giving the quantity back still fits every line: `nQuantity ≥ nReceived + (nCancelld − this quantity)`. Since `nCancelld` includes this cancellation, this holds unless the line was received past what is left; refused otherwise with the line named.
- In one DB transaction: status 3, history, each line's quantity **deducted** from `PO_Detail.nCancelld`, the inventory ledger reversal (existing), and the PO's status put back to its previous status **only if this cancellation's confirm tagged it Cancelled** (section 6).

## 8. Other features

| Feature | Detail | Ref |
|---|---|---|
| Back orders and receiving | Follow from `nCancelld`: the PO Receiving lookup and the undelivered-PO monitor already use `nReceived + nCancelld`. Checked when built; no separate change expected. | PC-BR-018, PC-FR-013 |
| Supplier back-order setting | `AP_Client_Master.cBackOrdr` proposing every outstanding quantity (Business Rules tab only): **deferred** (decision 8), to ask Purchasing. | |
| Attachments | Viewable at every status, removable only while Open. **Built 2026-12-22** (none existed): an Attachments tab on all six screens (O6). | PC-BR-032 |
| Print | Cancellation printout: header, lines, total, encoder name with date and time, confirmer name; a step not done prints blank. **Built 2026-12-22** (slice 4): Print on the Confirmation and History screens, any status. | PC-BR-030, PC-FR-018 |
| Reports | Register, and cancelled quantity and amount by PO, supplier, branch, industry, category and period; Confirmed only. Under Others > Reports, as the quotation reports. **Built 2026-12-22** (slice 4); the menu SQL is run on the test DB only. | PC-BR-031, PC-FR-019 |

## 9. Defects found in the existing code (2026-12-22)

| # | Defect | Effect | Evidence (test DB, read only) |
|---|---|---|---|
| F1 | `TagPODetail` sets `PO_Detail.nCancelld` to this cancellation's quantity instead of adding it | A second cancellation of the same line erases the first | 3 PO lines whose `nCancelld` differs from their confirmed cancellations |
| F2 | `UnTagPODetail` sets `nCancelld` to minus the quantity, and **Void** calls it although an open cancellation never changed the PO | Negative cancelled quantity | 4 PO lines with `nCancelld < 0` (the test DB has exactly 4 voided cancellations) |
| F3 | `CancelTransaction` never gives the quantity back (it does not call `UnTagPODetail`) | A reversed cancellation still blocks the PO line | |
| F4 | `updatePurchaseOrder` (confirm) stops at the first PO line that is fully cancelled or not in the cancellation, with "all cancelled" still true | The PO is tagged Cancelled while lines are open | 1 Cancelled PO with open lines and a confirmed cancellation |
| F5 | `updatePurchaseOrder` (cancel) calls `RevertStatus` on every PO | A PO that was never tagged Cancelled is put back to its previous status (e.g. Approved back to Confirmed) | |
| F6 | `nEntryNox` saved as 0; Void cancellations can be updated; the save validator's message says "Bank Account is not set." | Wrong line count; edits after void; misleading message | |
| F7 | `searchTransactionOrder` (PO search by reference no. on the screens) opened the picked PO by its **branch code** | The search never loads a PO ("No record loaded.") | Found in slice 2 |
| F8 | `searchDetailByPO` opened the PO line by the PO number only | The PO's first line was put on the row, not the item picked | Found in slice 2 |

The bad PO rows on the test DB need a repair script (recompute `nCancelld` from the confirmed cancellations); **a DB write, only on the owner's go-ahead**. Production may have the same rows: not checked (no production access).

## 10. Owner decisions (2026-12-22, "Use your recommendations")

| # | Decision |
|---|---|
| 1 | Edit `legacy/cas-po` for PO Cancellation (APR-0017). |
| 2 | Eligible POs by name: Approved 5, Posted 6, Paid 7; not 2 (PROCESSED). |
| 3 | A supervisor or higher confirms; no authorization matrix; a supervisor may confirm their own. |
| 4 | A PO is tagged Cancelled only when every line is fully cancelled and nothing was received; otherwise its status is unchanged. |
| 5 | One PO per cancellation. |
| 6 | A confirmed cancellation may be cancelled only while ordered ≥ received + cancelled after giving the quantity back. |
| 7 | A reason is required to confirm; old confirmed rows without one stay. |
| 8 | The supplier back-order setting (cBackOrdr) is deferred; ask Purchasing. |
| 9 | The amount paid is not changed; Finance handles refunds. |
| 10 | Fix defects F1 to F6. |
| 11 | (O5) The PO lookup shows only POs of the user's branch. |
| 12 | (2026-12-23, "Leave it as is") Test DB: PO GK0126000061 line 2 keeps its 2.00 cancelled, although its confirmed cancellation GK0126000001 names item GK0126000050 (not on that PO; old defect F8). Not repaired. |
| 13 | (2026-12-23, "Yes, keep both") Reports: the Register lists cancellations at every status; report amounts are quantity times the PO line's price, with no VAT or discount. |

## 11. Build slices

1. **PO balance** (BUILT 2026-12-22): new `POCancellationBalance` (reads each PO line FOR UPDATE and changes `nCancelld` with one logged SQL update: confirm adds, cancel deducts; refuses more than outstanding, a negative result, or a line received past what would be left); `POCancellation` confirm and cancel use it; a PO is closed only when fully cancelled with nothing received (remarks "Fully cancelled by PO cancellation <no>.", new `PurchaseOrder.POCancelTransaction(String)`), and the reversal puts back only a PO with that remark; Void no longer touches the PO and only an Open cancellation is voided; only a Confirmed one is cancelled. `TagPODetail` / `UnTagPODetail` kept, now add / deduct. NOTE kept: a cancellation line names the PO and item only, so an item twice on a PO uses the first line that fits. Tests: POCancellationBalanceTest 17, POCancellationPOStatusTest 7.
2. **Rules and status** (BUILT 2026-12-22): the three PO lookups offer Approved, Posted and Paid POs (`POCancellationBalance.eligibleCondition`); confirm first checks (`checkConfirm`, before any credential prompt) a reason in the remarks, every line from the cancellation's PO, and the PO still 5/6/7 (read now); `CancelTransaction(String reason)` added, the reason goes to the status history (128 characters), the no-argument one refuses without a reason, and both Confirmation screens ask for it; Update refuses a Void cancellation; `nEntryNox` = number of lines; save message "Purchase order is not set."; picking a PO copies its company, category and industry (PC-BR-004); F7 and F8 fixed. Confirm without the matrix: already so (the validator never returns a matrix, so confirm uses the rights check and the supervisor prompt for encoders); the matrix code is left in place. Branch scope: the three PO lookups show only the user's branch (O5, decided the same day). `sSourceCd` stays blank as on every test DB row (the PO source code to store is UNKNOWN). Tests: POCancellationRulesTest 14.
3. **Screens** (BUILT 2026-12-22 except attachments): the six screens' line tables add Received, Cancelled and Outstanding after Order Qty (the PO line as stored now; `ui/POCancellationLineColumns`); picking a PO fills each line with its full outstanding quantity (`replaceDetail`); the price is the PO line's and read-only (the price field was already disabled; `retrieveDetail` used the item's current cost and now uses the PO line's price). NOTE kept: a line added back on Update starts at 0. Tests: POCancellationLineColumnsTest 8. **Attachments** (owner 2026-12-22, O6): each screen's body is now the "Information" tab, next to an "Attachments" tab (list 30%, preview 70%, as on the quotation request; `ui/POCancellationAttachmentsPane`). The controller reuses cas-po's `PurchaseOrderAttachments` under the cancellation's source code: files are shown and downloadable at every status; Add, Remove and the type only while an open cancellation is in New or Update (`checkAttachmentChange`); they are uploaded in willSave and saved in saveOthers inside the cancellation's DB transaction; a saved file is never deleted (removed = inactive). cas-poqt not changed. Tests: POCancellationAttachmentsTest 12, POCancellationAttachmentsPaneTest 4 (FXML well-formed, unique ids, fields present). The FXML was not loaded in JavaFX by any test.
4. **Print and reports** (BUILT 2026-12-22): `POCancellationPrint` (portrait A4, built in code as the quotation printout): cancellation and PO numbers, date, supplier, branch, industry, category, status, the reason (remarks), lines (PO, barcode, item, quantity, the PO line's price, amount), the total as saved, "Encoded by" (sEntryByx, dEntryDte) and "Confirmed by" (the latest active change to Confirmed in Transaction_Status_History; also shown on a Cancelled one); a step not done prints blank. A Print button (Ctrl+P, access key PRINT) on both Confirmation and both History screens; it prints the loaded cancellation at any status. Reports (`POCancellationReports`, screen `POCancellationReportController`, landscape, in the report viewer): **Register** (every status, one row per cancellation with total, status and reason); **Cancelled lines** (Confirmed only); **Summary by PO, supplier, branch, industry or category** (Confirmed only: number of cancellations, cancelled quantity and amount, with a total row). **Owner-confirmed 2026-12-23 ("Yes, keep both", decision 13)**: the register lists every status so voided and reversed ones stay visible, while every quantity and amount report is Confirmed only as the rule says; the amount is quantity times the PO line's price as saved, with no VAT or discount. Filters: date range on the cancellation date, industry, category, branch, supplier, PO number; a menu of an industry other than the main or general one is locked to its industry, category and the user's branch (as the quotation reports). Menu: `legacy/cas-po/docs/deploy/WI-0024-01-report-menu.sql`, new item 2500000303 "PO Cancellation" under Others > Reports, placed like the request report; **run on the test DB 2026-12-22** (1 + 17 rows), not on staging or production. The report SQL was run read-only on the test DB: 237 cancellations in 2026, 407 confirmed lines totalling 4,138,771.89, equal to the confirmed cancellations' saved totals. Tests: POCancellationPrintTest 6, POCancellationReportsTest 9, POCancellationReportScreenTest 5. Not opened in the app.
5. **Test DB repair and the user test file** (PREPARED 2026-12-23): `legacy/cas-po/docs/test-data/WI-0024-01-repair-po-cancelled.sql` sets `nCancelld` to the sum of the confirmed cancellations on the 4 lines found wrong (GCC326001308 line 1, M0W126000273 lines 1-3; all from the old Void, F2); **run on the test DB 2026-12-23**: 0 negative lines left. A fifth line, **GK0126000061 line 2 (2.00 cancelled), is left: UNKNOWN**: its confirmed cancellation GK0126000001 names item GK0126000050, which is not on that PO (old defect F8), so recomputing would wipe a probably real cancellation; **owner 2026-12-23: leave it as is** (decision 12). Also found: Order Cancel menus existed only for Mobile Phone, Motorcycle (units and spare parts) and General 09, although section 1 says all industries; `legacy/cas-po/docs/deploy/WI-0024-02-cancel-menus.sql` adds them for Car, Car spare parts, Monarch Food, LP Food and Appliances (27 rows; industry 08 has no Purchasing); **run on the test DB 2026-12-23**, not on staging or production. User test file: `docs/requirements/PO Cancellation - User Test.xlsx` (44 steps in 7 sheets: Setup, Entry, Confirm and Reverse, Whole PO and Receiving, Attachments, Print and Reports, Other Industries; test POs M00126000403, M00126000355, M00126000354 at M001; units M00126000425, car M00126000381).

## 12. Open items

| # | Item | Status |
|---|---|---|
| O1 | Edit approval for `legacy/cas-po`: **given**, APR-0017 (2026-12-22) | Done |
| O2 | Supplier back-order setting (cBackOrdr) | Deferred, ask Purchasing |
| O3 | Test DB repair of the F1/F2/F4 rows | Waiting for the owner's go-ahead |
| O4 | Production data check for the same defects | Needs the release authority; not run |
| O5 | Branch scope of the PO lookup | Decided 2026-12-22: own branch only; built |
| O6 | Attachments on the PO Cancellation screens: none exist. The quotation request's attachments (cas-poqt `RequestAttachments`, `RequestAttachmentsPane`) are tied to the request and would need to be made shared first | Decided 2026-12-22 ("Yes, add attachments"); built |
