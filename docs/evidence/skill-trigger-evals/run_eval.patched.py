#!/usr/bin/env python3
"""Run trigger evaluation for a skill description.

Tests whether a skill's description causes Claude to trigger (read the skill)
for a set of queries. Outputs results as JSON.
"""

import argparse
import codecs
import json
import os
import queue
import subprocess
import threading
import sys
import time
import uuid
from concurrent.futures import ProcessPoolExecutor, as_completed
from pathlib import Path

from scripts.utils import parse_skill_md

MAX_TOOL_CALLS = 5  # CAS PATCH: how many tool calls a run may make before it counts as "not triggered"


def find_project_root() -> Path:
    """Find the project root by walking up from cwd looking for .claude/.

    Mimics how Claude Code discovers its project root, so the command file
    we create ends up where claude -p will look for it.
    """
    current = Path.cwd()
    for parent in [current, *current.parents]:
        if (parent / ".claude").is_dir():
            return parent
    return current


def run_single_query(
    query: str,
    skill_name: str,
    skill_description: str,
    timeout: int,
    project_root: str,
    model: str | None = None,
) -> bool:
    """Run a single query and return whether the skill was triggered.

    Creates a command file in .claude/commands/ so it appears in Claude's
    available_skills list, then runs `claude -p` with the raw query.
    Uses --include-partial-messages to detect triggering early from
    stream events (content_block_start) rather than waiting for the
    full assistant message, which only arrives after tool execution.
    """
    unique_id = uuid.uuid4().hex[:8]
    clean_name = f"{skill_name}-skill-{unique_id}"
    project_commands_dir = Path(project_root) / ".claude" / "commands"
    command_file = project_commands_dir / f"{clean_name}.md"

    try:
        project_commands_dir.mkdir(parents=True, exist_ok=True)
        # Use YAML block scalar to avoid breaking on quotes in description
        indented_desc = "\n  ".join(skill_description.split("\n"))
        command_content = (
            f"---\n"
            f"description: |\n"
            f"  {indented_desc}\n"
            f"---\n\n"
            f"# {skill_name}\n\n"
            f"This skill handles: {skill_description}\n"
        )
        command_file.write_text(command_content)

        cmd = [
            "claude",
            "-p", query,
            "--output-format", "stream-json",
            "--verbose",
            "--include-partial-messages",
        ]
        if model:
            cmd.extend(["--model", model])

        # Remove CLAUDECODE env var to allow nesting claude -p inside a
        # Claude Code session. The guard is for interactive terminal conflicts;
        # programmatic subprocess usage is safe.
        env = {k: v for k, v in os.environ.items() if k != "CLAUDECODE"}

        process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.DEVNULL,
            cwd=project_root,
            env=env,
        )

        triggered = False
        tool_calls = 0
        skills_used: list[str] = []
        start_time = time.time()
        buffer = ""
        # Track state for stream event detection
        pending_tool_name = None
        accumulated_json = ""

        # WINDOWS PATCH (CAS project working copy): select.select() works only on
        # sockets on Windows, so stdout is read by a background thread into a queue.
        # EOF is signalled with None and the remaining buffer is parsed before
        # stopping (the original broke out of the loop without parsing it).
        chunks: "queue.Queue[bytes | None]" = queue.Queue()

        def _reader(stream, q):
            try:
                while True:
                    data = stream.read1(8192)
                    if not data:
                        break
                    q.put(data)
            finally:
                q.put(None)

        threading.Thread(target=_reader, args=(process.stdout, chunks), daemon=True).start()
        decoder = codecs.getincrementaldecoder("utf-8")(errors="replace")
        eof = False

        try:
            while time.time() - start_time < timeout:
                try:
                    chunk = chunks.get(timeout=1.0)
                except queue.Empty:
                    continue
                if chunk is None:
                    eof = True
                    buffer += decoder.decode(b"", final=True)
                else:
                    buffer += decoder.decode(chunk)
                if eof and buffer and not buffer.endswith("\n"):
                    buffer += "\n"

                while "\n" in buffer:
                    line, buffer = buffer.split("\n", 1)
                    line = line.strip()
                    if not line:
                        continue

                    try:
                        event = json.loads(line)
                    except json.JSONDecodeError:
                        continue

                    # CAS PATCH: score the first MAX_TOOL_CALLS tool calls (not only the
                    # first), using complete assistant messages, and record every skill
                    # used so mis-routes to sibling skills are visible.
                    if event.get("type") == "assistant":
                        message = event.get("message", {})
                        for content_item in message.get("content", []):
                            if content_item.get("type") != "tool_use":
                                continue
                            tool_calls += 1
                            tool_name = content_item.get("name", "")
                            tool_input = content_item.get("input", {}) or {}
                            # Parallel workers share .claude/commands, so Claude may pick any
                            # worker's temporary copy. All copies carry the same description,
                            # so a hit on any "<skill>-skill-xxxxxxxx" copy is a real trigger.
                            target_prefix = f"{skill_name}-skill-"
                            if tool_name == "Skill":
                                used = str(tool_input.get("skill", ""))
                                is_target = target_prefix in used
                                skills_used.append("TARGET" if is_target else used)
                                if is_target:
                                    return {"triggered": True, "skills": skills_used, "tool_calls": tool_calls}
                            elif tool_name == "Read":
                                path = str(tool_input.get("file_path", ""))
                                if target_prefix in path:
                                    skills_used.append("TARGET(read)")
                                    return {"triggered": True, "skills": skills_used, "tool_calls": tool_calls}
                                if "skills" in path.replace("\\", "/").split("/"):
                                    skills_used.append("read:" + Path(path).parent.name)
                            if tool_calls >= MAX_TOOL_CALLS:
                                return {"triggered": False, "skills": skills_used, "tool_calls": tool_calls}

                    elif event.get("type") == "result":
                        # CAS PATCH: an errored run (usage limit, API error) is not a
                        # "not triggered" answer; flag it so it can't pass as a result.
                        errored = bool(event.get("is_error")) or event.get("subtype") not in (None, "success")
                        return {"triggered": False, "skills": skills_used, "tool_calls": tool_calls,
                                "timed_out": errored, "error": str(event.get("result", ""))[:200] if errored else ""}
                if eof:
                    break
        finally:
            # Clean up process on any exit path (return, exception, timeout)
            # CAS PATCH: on Windows claude.exe starts a child process that survives
            # process.kill(), leaving whole Claude sessions running (memory/usage leak
            # seen 2026-11-16). Kill the entire process tree instead.
            if process.poll() is None:
                if os.name == "nt":
                    subprocess.run(["taskkill", "/T", "/F", "/PID", str(process.pid)],
                                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
                else:
                    process.kill()
                try:
                    process.wait(timeout=10)
                except subprocess.TimeoutExpired:
                    pass

        return {"triggered": False, "skills": skills_used, "tool_calls": tool_calls, "timed_out": True}
    finally:
        if command_file.exists():
            command_file.unlink()


def run_eval(
    eval_set: list[dict],
    skill_name: str,
    description: str,
    num_workers: int,
    timeout: int,
    project_root: Path,
    runs_per_query: int = 1,
    trigger_threshold: float = 0.5,
    model: str | None = None,
) -> dict:
    """Run the full eval set and return results."""
    results = []

    with ProcessPoolExecutor(max_workers=num_workers) as executor:
        future_to_info = {}
        for item in eval_set:
            for run_idx in range(runs_per_query):
                future = executor.submit(
                    run_single_query,
                    item["query"],
                    skill_name,
                    description,
                    timeout,
                    str(project_root),
                    model,
                )
                future_to_info[future] = (item, run_idx)

        query_triggers: dict[str, list[bool]] = {}
        query_skills: dict[str, list[list[str]]] = {}
        query_errors: dict[str, int] = {}
        query_items: dict[str, dict] = {}
        for future in as_completed(future_to_info):
            item, _ = future_to_info[future]
            query = item["query"]
            query_items[query] = item
            query_triggers.setdefault(query, [])
            query_skills.setdefault(query, [])
            query_errors.setdefault(query, 0)
            try:
                r = future.result()
                query_triggers[query].append(bool(r["triggered"]))
                query_skills[query].append(r.get("skills", []))
                if r.get("timed_out"):
                    query_errors[query] += 1
            except Exception as e:
                print(f"Warning: query failed: {e}", file=sys.stderr)
                query_triggers[query].append(False)
                query_skills[query].append(["ERROR"])
                query_errors[query] += 1

    for query, triggers in query_triggers.items():
        item = query_items[query]
        trigger_rate = sum(triggers) / len(triggers)
        should_trigger = item["should_trigger"]
        if should_trigger:
            did_pass = trigger_rate >= trigger_threshold
        else:
            did_pass = trigger_rate < trigger_threshold
        results.append({
            "query": query,
            "should_trigger": should_trigger,
            "trigger_rate": trigger_rate,
            "triggers": sum(triggers),
            "runs": len(triggers),
            "pass": did_pass,
            "skills_used_per_run": query_skills[query],   # CAS PATCH: diagnostics
            "timeouts_or_errors": query_errors[query],     # CAS PATCH: diagnostics
        })

    passed = sum(1 for r in results if r["pass"])
    total = len(results)

    return {
        "skill_name": skill_name,
        "description": description,
        "results": results,
        "summary": {
            "total": total,
            "passed": passed,
            "failed": total - passed,
        },
    }


def main():
    parser = argparse.ArgumentParser(description="Run trigger evaluation for a skill description")
    parser.add_argument("--eval-set", required=True, help="Path to eval set JSON file")
    parser.add_argument("--skill-path", required=True, help="Path to skill directory")
    parser.add_argument("--description", default=None, help="Override description to test")
    parser.add_argument("--num-workers", type=int, default=10, help="Number of parallel workers")
    parser.add_argument("--timeout", type=int, default=30, help="Timeout per query in seconds")
    parser.add_argument("--runs-per-query", type=int, default=3, help="Number of runs per query")
    parser.add_argument("--trigger-threshold", type=float, default=0.5, help="Trigger rate threshold")
    parser.add_argument("--model", default=None, help="Model to use for claude -p (default: user's configured model)")
    parser.add_argument("--verbose", action="store_true", help="Print progress to stderr")
    args = parser.parse_args()

    eval_set = json.loads(Path(args.eval_set).read_text())
    skill_path = Path(args.skill_path)

    if not (skill_path / "SKILL.md").exists():
        print(f"Error: No SKILL.md found at {skill_path}", file=sys.stderr)
        sys.exit(1)

    name, original_description, content = parse_skill_md(skill_path)
    description = args.description or original_description
    project_root = find_project_root()

    if args.verbose:
        print(f"Evaluating: {description}", file=sys.stderr)

    output = run_eval(
        eval_set=eval_set,
        skill_name=name,
        description=description,
        num_workers=args.num_workers,
        timeout=args.timeout,
        project_root=project_root,
        runs_per_query=args.runs_per_query,
        trigger_threshold=args.trigger_threshold,
        model=args.model,
    )

    if args.verbose:
        summary = output["summary"]
        print(f"Results: {summary['passed']}/{summary['total']} passed", file=sys.stderr)
        for r in output["results"]:
            status = "PASS" if r["pass"] else "FAIL"
            rate_str = f"{r['triggers']}/{r['runs']}"
            print(f"  [{status}] rate={rate_str} expected={r['should_trigger']} skills={r['skills_used_per_run']} to/err={r['timeouts_or_errors']}: {r['query'][:70]}", file=sys.stderr)

    print(json.dumps(output, indent=2))


if __name__ == "__main__":
    main()
