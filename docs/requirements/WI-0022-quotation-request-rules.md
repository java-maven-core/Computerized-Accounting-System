# WI-0022 Purchase Quotation Request (Internal Request): final rules

| Field | Value |
|---|---|
| Work item | WI-0022 |
| Module | `legacy/cas-poqt` (edit allowed by APR-0014) |
| Source | `PO Quotation Request (Internal Request) rev.xlsx` (owner's workbook) |
| Overrides | Owner decisions in chat, 2026-12-22 (listed in section 8). Where the workbook and a decision disagree, the decision wins. |
| Status | **APPROVED** (APR-0015): owner Michael Cuison, Lead Developer, in chat 2026-12-22 ("approve the rules file"). This approves the rules, not a release: the module is not yet tested on screen or approved for production. |
| Last updated | 2026-12-22 |

The "Built" column says whether the rule is in the code. It says nothing about on-screen testing: none of this has been checked on screen yet.

## 1. Scope

- The request is made by any department or branch, in **every industry and category** that has PO menus (section 9).
- It uses the existing tables `PO_Quotation_Request_Master`, `_Detail` and `_Supplier`. No new tables; one new column, `PO_Quotation_Request_Master.sInvTypCd` (D13).
- Screens: Entry, Confirmation, Approval, History, Approval History, and the request report.

## 2. Status codes

| Code | Name | Set by |
|---|---|---|
| 0 | OPEN | Saving a new request |
| A | FOR APPROVAL | An encoder's Confirm |
| 1 | CONFIRMED | A supervisor or higher: Confirm, or Approve on a submitted request |
| 2 | POSTED | The system, once approved supplier quotations serve every item |
| 3 | CANCELLED | A supervisor or higher, from Confirmed |
| 4 | VOID | Void from Open, or Disapprove from For Approval |

The old codes were converted (old 2 APPROVED → 1, 5 POSTED → 2, 9 RETURNED → 0). Script: `legacy/cas-poqt/docs/deploy/WI-0022-01-request-status-codes.sql`. It has run on the test DB only.

## 3. Status changes

| From | To | Who | Other conditions | Rule | Built |
|---|---|---|---|---|---|
| (new) | 0 Open | Encoder or higher | Save checks (section 4) | (existing) | Yes |
| 0 Open | 0 Open (edit) | Encoder or higher | Only an Open request is edited | IR-BR-012 | Yes |
| 0 Open | 1 Confirmed | Supervisor or higher, including on their own request | Save checks; the user's purchasing rights | IR-FR-008, owner | Yes |
| 0 Open | A For Approval | Encoder | Save checks | Owner (no matrix) | Yes |
| A For Approval | 1 Confirmed | Supervisor or higher on the Approval screen, either logged in or entering their credentials | The approver is not the preparer | IR-FR-010, IR-BR-015 | Yes |
| A For Approval | 4 Void | Supervisor or higher (Disapprove) | A reason is required | IR-BR-016 | Yes |
| 0 Open | 4 Void | Any user level | None | IR-BR-018 | Yes |
| 1 Confirmed | 3 Cancelled | Supervisor or higher | A reason is required; no supplier quotation that is not cancelled or void uses the request | IR-BR-019, owner | Yes |
| 1 Confirmed | 2 Posted | System | Every item is fully served | IR-BR-021 | Yes |
| 2 Posted | 1 Confirmed | System | A quotation that served it was cancelled, voided, disapproved or returned, so it is no longer fully served | Owner | Yes |
| any | Returned | None | A request is no longer returned; disapprove it instead | Owner | Yes |

- **No authorization matrix.** The request does not use `xxxSysAuth_Matrix_Master`, by owner decision 2026-12-22. This supersedes IR-BR-014.
- **A Confirmed request is read-only** (IR-BR-013). Only its supplier list can still be maintained, on the Approval screen.
- **Status history** (IR-BR-022, IR-FR-015): every status change writes a `Transaction_Status_History` row with the user and remarks.
- **Who the history records for an automatic change:** posting and reopening are recorded under the user whose quotation action caused them. The owner accepted this.

## 4. Save and confirm checks

| Check | Message | Rule |
|---|---|---|
| The transaction date is not in the future | Future transaction dates are not allowed. | IR-BR-003 |
| The expected purchase date is not before the transaction date | The expected purchase date cannot be earlier than the transaction date. | IR-BR-004 |
| At least one item | Please add at least one item to the request. | IR-BR-006 to 010 |
| Every item is in the stock master | The item at row N is not in the stock master. | IR-BR-006 to 010 |
| No item appears twice | The item at row N is already in the request. | IR-BR-006 to 010 |
| Quantity is a whole number greater than 0 | The quantity at row N must be a whole number greater than zero. | IR-BR-006 to 011 |
| Estimated unit price is not negative | The estimated unit price at row N cannot be negative. | IR-BR-006 to 010 |
| The header fields are filled in: industry, category, branch, destination, department | (the existing messages) | (existing checks) |

Removed lines (`cReversex '-'`) are not checked.

## 5. Defaults

- **General (09):** department 033 and destination M001, as before.
- **Other industries:** the user's own department and branch. The owner accepted this.

## 6. Served quantity and closing

| Rule | Detail | Ref | Built |
|---|---|---|---|
| Served quantity | The sum of the quantities on the included lines of supplier quotations made from the request (`sSourceNo` / `sSourceCd` POQR) that are Approved (2) or Posted (5). | IR-BR-020 | Yes |
| Selected quotation | Approving a quotation counts as selecting it, because the quotation has no selected flag. The owner accepted this. | IR-BR-026 | Yes |
| Substitute items | A line with a substitute (`sReplacID`) counts against the requested item (`sStockIDx`). | IR-FR-014 | Yes |
| No over-serving | Approving a quotation is refused if its quantity, added to what is already served, exceeds the requested quantity. | IR-BR-020 | Yes |
| Closing | Posted (2) once every item is fully served. A partly served request stays Confirmed. | IR-BR-021 | Yes |
| Reopening | Posted goes back to Confirmed if a quotation is cancelled, voided, disapproved or returned and the request is no longer fully served. | Owner | Yes |
| Manual Post | Allowed only when the request is fully served. | IR-BR-021 | Yes |
| Quotation pick list | Shows only Confirmed requests that are not fully served. | IR-BR-017, IR-SF-010 | Yes |
| Loading into a quotation | Copies only unserved items, with their unserved quantity. The user may change the quantity. | IR-FR-020 | Yes |
| Display | The Confirmation, Approval and History screens show the selected item's served and unserved quantity. | IR-FR-012, IR-SF-012 | Yes |

If the request can't be updated after a quotation's status change, the quotation change stays saved and the message says the request was not updated.

## 7. Stock position (IR-FR-006)

All four request screens show, for the selected item, these figures at the request's **destination** branch:

- **On hand:** `Inv_Master.nQtyOnHnd` summed over all warehouses.
- **On order:** quantity not yet received or cancelled on purchase orders to that branch with status 1, 2, 5, 6 or 7.
- **Other requests:** the unserved quantity on the branch's other requests that are Open, For Approval or Confirmed.

The owner accepted the destination branch and these PO statuses.

## 8. Owner decisions (2026-12-22)

| # | Decision |
|---|---|
| D1 | Reuse the existing tables; extend the existing screens; keep the Approval and Approval History screens. |
| D2 | Use the workbook status codes, and convert the old codes (2→1, 5→2, 9→0). |
| D3 | No authorization matrix. An encoder creates; a supervisor or higher confirms. An encoder's Confirm submits the request, and a supervisor approves or disapproves it. |
| D4 | A supervisor may confirm their own request. The preparer may not approve a submitted request. |
| D5 | The request is for all industries. |
| D6 | A cancelled or void quotation does not count as using the request. |
| D7 | Approving a quotation counts as selecting it. |
| D8 | A posted request reopens to Confirmed when it is no longer fully served. |
| D9 | The history records the user whose quotation action caused an automatic post or reopen. |
| D10 | Stock position uses the destination branch and PO statuses 1, 2, 5, 6 and 7. |
| D11 | Other industries default to the user's department and branch. |
| D12 | The estimated unit price defaults to the item's last PO unit price (PO status 1, 2, 5, 6 or 7, latest PO first); if the item was never ordered, its cost (`Inventory.nUnitPrce`); otherwise 0. It stays editable while Open. |
| D13 | Add the inventory type to the request (`sInvTypCd varchar(4) NULL`). It is required, defaults from the category, and filters the item search. |
| D14 | Access scope stays as it is: the menu's industry and category plus the user's own branch on request lists and lookups. The request report keeps its existing rule (Main Office and General menus see all; others are locked to their own company, industry, category and branch). The quotation's request pick list is not branch-limited, because purchasing serves every branch. |
| D15 | Build the attachments, linked quotations, aging alert, and reports with signatories. |

## 9. Data and deployment

| Script | Purpose | Test DB | Production |
|---|---|---|---|
| `legacy/cas-poqt/docs/deploy/WI-0022-01-request-status-codes.sql` | Convert the old status codes (master and status history) | Run 2026-12-22 | Not run; needs a backup, approval and the release gate |
| `legacy/cas-poqt/docs/deploy/WI-0022-02-request-menus.sql` | 75 menu rows: 5 screens × 15 industry/category pairs | Run 2026-12-22 | Not run; needs approval |
| `legacy/cas-poqt/docs/deploy/WI-0022-03-request-inventory-type.sql` | Add `sInvTypCd` to the request master (backout included) | Run 2026-12-22 | Not run; needs a backup, approval and the release gate |
| `legacy/cas-poqt/docs/deploy/WI-0022-06-report-menu.sql` | Reports > Quotation Request for the 15 industry/category pairs (15 rows) and the Others module for 00, 03, 04, 05, 06, 11 (6 rows) | Run 2026-12-22 | Not run; needs approval |
| `legacy/cas-poqt/docs/test-data/WI-0022-04-test-data-other-industries.sql` | TEST DATA: 12 test level-2 categories (one per industry/category pair with ZZ test items) and the 21 test items linked to them | Run 2026-12-22 | **Never** (dummy data) |
| `legacy/cas-poqt/docs/test-data/WI-0022-05-test-data-overdue-request.sql` | TEST DATA: request M00126000004, CONFIRMED, expected purchase 2026-12-10, 2 unserved Supplies lines (for the overdue steps) | Run 2026-12-22 | **Never** (dummy data) |

The run order for go-live, the checks and the approvals are in `legacy/cas-poqt/docs/DEPLOY-LOG.md` (same layout as cas-po). A copy of the metadata file is in `legacy/cas-poqt/docs/deploy/metadata/`.

Runtime files outside the repo that must be deployed with the program:

| File | Change | Copy to deploy |
|---|---|---|
| `<sys.default.path.metadata>/Model_PO_Quotation_Request_Master.xml` | Adds the `sInvTypCd` column. Without it the model cannot read or save the column. | The edited file on the developer PC (`D:\GGC_Maven_Systems\config\metadata\new`) |
| `<sys.default.path.config>/Reports/POQuotationRequest.jrxml` | Prints the `sPreparedBy` and `sApprovedBy` signatory lines that the export already passes. | `legacy/cas-poqt/docs/reports/POQuotationRequest.jrxml` |

## 10. Built in the second round (2026-12-22)

These were listed as not built; all are now in the code. None is checked on screen.

| Item | What was built | Ref | Built |
|---|---|---|---|
| Inventory type | Required field on the four request screens (F3 search of active `Inv_Type` rows); defaults from the category; changing it with items present asks before clearing them; filters the item search and suggestions. | IR-FR-002, IR-BR-002, D13 | Yes |
| Default estimated price | Last PO unit price, else item cost, else 0 (D12). | IR-FR-005 | Yes |
| Access scope | The request list is now limited to the user's branch, like the search already was (D14). | IR-BR-005, IR-BR-024 | Yes |
| Aging alert | A red OVERDUE label on the Confirmation, Approval and History screens when the request is Confirmed and its expected purchase date has passed (a 1900 date counts as not set). | IR-FR-013 | Yes |
| Linked quotations | A "Quotations" button on the Confirmation, Approval and History screens lists every supplier quotation line made from the request, any status. | IR-FR-021, IR-SF-016 | Yes |
| Reports | The request report has a "Report" choice: Register (as before), Outstanding (unserved items of Confirmed requests), Overdue only, and Summary by branch (counts per status and estimated amount per branch, industry and category). The new ones open in the report viewer and use the same filters except company and supplier. | IR-FR-018, IR-SF-015 | Yes |
| Printout signatories | The request form prints "Prepared by" (user, date and time) and "Approved by" (the confirming user, date and time; blank until confirmed). | IR-FR-018 | Yes |
| Attachments | An Attachments tab on all four request screens (list and preview, Download). Add and Remove only while an Open request is being edited (Entry, Confirmation), with the ATTACH user right; Approval and History view only. A removed saved file is set inactive, never deleted; each change records the user and date in `Transaction_Attachment`. | IR-REQ-012, IR-FR-022, IR-BR-029, IR-SF-017 | Yes |

Also fixed while here: the brand search and suggestions used industry 09 for every menu; they now use the request's industry (D5).
## 11. Workbook items for its maintainer

These are left for the workbook's maintainer to fix in the next revision.

- The status key and IR-BR-014 still describe the authorization matrix (superseded by D3).
- IR-BR-015 / SF-009 / US-009 (the self-approval block) conflict with FR-010 rev. This file follows D4.
- IR-REQ-006 is reversed.
- The "Approved" wording in BR-021, FR-013 and SF-010 should read Confirmed.
- Rules marked "General Industry only" conflict with D5. Appliances sits under MP.
- The Flowchart tab is empty.
