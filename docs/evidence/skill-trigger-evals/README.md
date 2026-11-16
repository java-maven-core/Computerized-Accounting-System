# Skill trigger evaluations

This tests whether each project skill's **description** makes Claude use it for the right requests, and stay away from requests that belong to a sibling skill. It's measurement only: no skill description was changed. It belongs to PROP-0001 P9 and ISS-007.

## Results (2026-11-16, model `claude-opus-5-5`, 3 runs per prompt)

| Skill | Should trigger (10) | Near-misses avoided (10) | Total | Status |
|---|---|---|---|---|
| `cas-posting-engine-accounting` | 10/10, all 3/3 | 10/10 | **20/20** | VALID |
| `cas-ph-tax-bir-compliance` | 10/10, all 3/3 | 9/10 | **19/20** | VALID, but the log was truncated: which near-miss failed is unknown |
| `cas-javafx-ui-reports` | — | — | — | **NOT_RUN**: the first attempt was invalid (usage limit), and the re-run was stopped by low system memory |
| `cas-audit-trail-iam` | — | — | — | **NOT_RUN**: stopped by low memory before it started |
| `cas-database-data` | — | — | — | **NOT_RUN**: same |
| `cas-testing-tdd` | — | — | — | **NOT_RUN**: same |

**Routing:** the misses that went elsewhere went to the correct sibling skill. For example:
- release prompts went to `cas-release-cicd`;
- audit prompts went to `cas-audit-trail-iam`;
- offline numbering went to `cas-offline-sync-pos`;
- a VAT question went to `cas-ph-tax-bir-compliance`;
- an installment journal entry went to `cas-posting-engine-accounting`.

**Invalid first attempt.** For tax and UI, every run produced no tool use and each skill finished in about 45 s. The usage limit was reached mid-run, so `claude -p` errored at once, and the stock script scored that as "not triggered". Those results were discarded (not kept in this folder).

## Method
- **Script:** the skill-creator's `scripts/run_eval.py`, patched as `run_eval.patched.py`. Each change is marked `CAS PATCH` / `WINDOWS PATCH`.

  | Patch | Why |
  |---|---|
  | Background-thread reader instead of `select.select()` | The original crashes on Windows; `select` only supports sockets there |
  | Parse the remaining output at end of stream | The original discarded it, so a fast run scored "not triggered" |
  | Score the **first 5 tool calls**, not only the first | Claude usually explores code before loading a skill |
  | Count a hit on **any** worker's temporary copy (`<skill>-skill-xxxxxxxx`) | Parallel workers share `.claude/commands`; the original scored real triggers as misses (shown in a smoke test) |
  | Record which skill was used instead | Shows mis-routes to siblings |
  | Errored runs are flagged (`to/err`), not scored as misses | The usage-limit lesson above |
  | Kill the **whole process tree** (`taskkill /T`) | On Windows, `claude.exe`'s child process survived `kill()`. Orphaned Claude sessions kept running, which drained memory and usage quota |
- **Isolation:** each skill was tested in a throwaway folder containing the **other 13 CAS skills** (realistic competition) and a copy of `cas-desktop` code. The skill under test itself and `CLAUDE.md` were left out.
  - Including the skill would make the real installed skill compete with its own test copy.
  - `CLAUDE.md`'s "read the profile first" instruction would mask triggering.
- **Prompt sets:** in `eval-sets/`, 20 per skill: 10 should trigger, and 10 near-misses aimed at the closest sibling skills.
- **Pass rule:**
  - should-trigger prompts need a trigger rate ≥ 0.5 (2 of 3 runs);
  - near-misses need < 0.5.

## Limitations
- The real repo includes `CLAUDE.md`, so real-world behaviour may differ.
- 3 runs per prompt is a coarse rate.
- The prompts were written by Claude and may reflect its own view of where the skill boundaries are.
- `run-all.ps1` contains the session-scratchpad paths it ran from. Adjust them before reuse.

## Before re-running
- Close other heavy applications. On 2026-11-16 the machine had only 0.6 GB free out of 7.8 GB when the run was stopped.
- Use `--num-workers 2` or `3` instead of 5.
- Run one skill at a time.
