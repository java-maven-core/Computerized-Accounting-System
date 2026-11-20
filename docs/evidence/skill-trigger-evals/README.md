# Skill trigger evaluations

This tests whether each project skill's **description** makes Claude use it for the right requests, and stay away from requests that belong to a sibling skill. It's measurement only: no skill description was changed. It belongs to PROP-0001 P9 and ISS-007.

## Results (2026-11-16 to 2026-11-20, model `claude-opus-5-5`, 3 runs per prompt)

Only **valid** runs count. Runs that errored (`to/err > 0`, from usage-limit hits) are excluded, and their prompts were re-run.

| Skill | Should trigger (10) | Near-misses avoided (10) | Total | Status |
|---|---|---|---|---|
| `cas-posting-engine-accounting` | 10/10, all 3/3 | 10/10 | **20/20** | VALID |
| `cas-ph-tax-bir-compliance` | 10/10, all 3/3 | 9/10 | **19/20** | VALID, but the log was truncated: which near-miss failed is unknown |
| `cas-javafx-ui-reports` | 10/10, all 3/3 | 10/10 (3 from the first run + 7 re-run) | **20/20** | VALID (combined from two runs) |
| `cas-audit-trail-iam` | 10/10, all 3/3 | 10/10 | **20/20** | VALID |
| `cas-database-data` | 10/10, all 3/3 | 10/10 (4 from the first run + 7 re-run on 2026-11-20 in the foreground, 0 errors; one prompt appears in both) | **20/20** | VALID (combined from two runs) |
| `cas-testing-tdd` | 10/10, all 3/3 | 9/10 | **19/20** | VALID (2026-11-20, foreground, 0 errors). The miss was "write the UAT walkthrough script with the store manager for the new POS", which triggered 2/3. **The label is debatable:** the skill's scenario method produces E2E scenarios "reused for UAT" (3.36), so UAT overlaps testing. The description was not changed |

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

## What's still missing
- The other 8 skills haven't been evaluated: industry domains, business analysis, backend architecture, module plug-ins, offline sync, release/CI, security/observability, project governance.
- **Tip:** run in the foreground. Claude Code's low-memory stop only applies to background jobs while the session is idle; the 2026-11-20 database and testing runs completed this way.

## Before re-running
- **Memory:** Claude Code stopped the background batch twice for low memory. On 2026-11-16 there was 0.6 GB free out of 7.8 GB; on 2026-11-20, 0.8 GB free even at idle.
  - Close other heavy applications (browsers, WSL: `wsl --shutdown`).
  - Use **2 workers**.
  - Run one skill at a time.
  - Or start Claude Code with `CLAUDE_CODE_DISABLE_BG_SHELL_PRESSURE_REAP=1` if the run should not be stopped.
- **Usage limit:** the limit was hit three times, roughly every 100–150 runs. `run-batch.ps1` stops at the first skill with errored runs, so nothing is wasted.
- **Leftover processes:** the process-tree kill fix worked. No orphaned `claude` sessions after the 2026-11-20 runs.
