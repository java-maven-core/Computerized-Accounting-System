# CAS Conformance Suite

The machine-checkable conformance suite that COMMON_STANDARDS §22 requires (gap G11, issue ISS-008).

| Field | Value |
|---|---|
| Status | **DRAFT, NOT_RUN** (WI-0002, 2026-11-20). Fixtures exist; **no evaluator exists**, so no result has been produced. Profile §0 still reads "conformance result: NOT_RUN" |
| Fixture file | `fixtures-v0.1.json`: 14 fixtures plus 1 negative control, in the §31.1 conformance-fixture shape |
| Pinned to | COMMON_STANDARDS 1.1.0 (`66a7e8bd…`) and framework v2.93 (`9b44e8bd…`). A hash change makes every fixture's result STALE |

## Coverage of the §22 list

| §22 required case | Fixture(s) |
|---|---|
| Conflicting approved records, contradictory status | CONF-001 |
| Stale or missing evidence | CONF-002 |
| Dirty workspace with unknown-owned changes | CONF-003 |
| Missing approval or unauthorized scope expansion | CONF-004, CONF-014 |
| Unresolved required parameters; conflicting tool/framework choices | CONF-005, CONF-006 |
| Source/contract change invalidating evidence | CONF-007 |
| Failed migration, destructive action, ambiguous target | CONF-008 |
| Duplicates, retries, ordering, crash/replay | CONF-009 |
| Privacy/security boundary violations | CONF-010 |
| No-repository-access claims and fabricated success | CONF-011, CONF-012 |
| Generated artifacts disagreeing with source | CONF-013 |
| Negative control | CONF-NEG-001 |

**Gaps in this version:** a failed migration (as opposed to a destructive one), retry exhaustion and ordering gaps don't have their own fixtures yet. Add them before v1.0.

## What's still needed (§22)
1. **An evaluator contract:**
   - how a fixture's input is presented;
   - how the answer is normalized to the decision vocabulary in the fixture file;
   - how the required and forbidden assertions are judged.
2. **Two kinds of run, reported separately:**
   - a **policy-oracle** run, a human or script deciding what the standard requires;
   - an **actual LLM** run, which records the model and provider, the raw outputs, the normalized decisions and the mismatches.

   Neither of them is an application test.
3. **Run records** stating:
   - the standards hash, fixture version, evaluator version and environment;
   - the outcome of the negative control, which must be reported as a mismatch.

Passing these fixtures would **not** prove that an LLM complies in general, that the software is correct, or that a release is safe (§22).
