#!/usr/bin/env python3
"""Reference eval runner for Lab 31.

Reads a JSONL eval set, applies regex assertions to each artifact, prints a
per-case and per-feature summary, writes a JSON report, and exits non-zero if any
assertion fails.

Usage:
    python3 run_evals.py \
        --set eval_set.jsonl \
        --out results.json \
        --base-dir .

Each line in the eval set is a JSON object:
    {
      "id": "svc-001",
      "feature": "osgi-service",
      "scenario": "new-service",
      "input": "...",
      "artifact": "artifacts/svc-001/AntivirusScanServiceImpl.java",
      "assertions": [
        {"type": "must_match", "pattern": "@Component"},
        {"type": "must_not_match", "pattern": "new\\s+ClamAVConnectionManager"}
      ]
    }
"""

import argparse
import json
import re
import sys
from collections import defaultdict
from pathlib import Path


def load_cases(path):
    cases = []
    with open(path, encoding="utf-8") as handle:
        for line_no, line in enumerate(handle, start=1):
            line = line.strip()
            if not line:
                continue
            try:
                cases.append(json.loads(line))
            except json.JSONDecodeError as exc:
                raise SystemExit(f"Invalid JSON on {path}:{line_no}: {exc}")
    return cases


def check_case(case, base_dir):
    artifact_rel = case.get("artifact", "")
    artifact_path = Path(base_dir) / artifact_rel
    result = {
        "id": case.get("id", "<missing-id>"),
        "feature": case.get("feature", "unknown"),
        "scenario": case.get("scenario", ""),
        "artifact": artifact_rel,
        "ok": True,
        "checks": [],
    }

    if not artifact_rel:
        result["ok"] = False
        result["checks"].append({"assertion": "artifact present", "ok": False, "detail": "no artifact path"})
        return result

    if not artifact_path.exists():
        result["ok"] = False
        result["checks"].append({"assertion": "artifact exists", "ok": False, "detail": f"missing {artifact_path}"})
        return result

    text = artifact_path.read_text(encoding="utf-8", errors="replace")

    for assertion in case.get("assertions", []):
        kind = assertion.get("type")
        pattern = assertion.get("pattern", "")
        try:
            matched = re.search(pattern, text, re.MULTILINE) is not None
        except re.error as exc:
            result["ok"] = False
            result["checks"].append({"type": kind, "pattern": pattern, "ok": False, "detail": f"bad regex: {exc}"})
            continue

        if kind == "must_match":
            passed = matched
            detail = "pattern found" if passed else "pattern not found"
        elif kind == "must_not_match":
            passed = not matched
            detail = "pattern absent" if passed else "forbidden pattern found"
        else:
            passed = False
            detail = f"unknown assertion type: {kind}"

        result["checks"].append({"type": kind, "pattern": pattern, "ok": passed, "detail": detail})
        if not passed:
            result["ok"] = False

    return result


def print_report(results):
    print(f"{'case':<16} {'feature':<20} {'result':<8} detail")
    print("-" * 80)
    for row in results:
        status = "PASS" if row["ok"] else "FAIL"
        failures = [c for c in row["checks"] if not c["ok"]]
        detail = "" if row["ok"] else "; ".join(
            f"{c.get('type', c.get('assertion'))}({c.get('pattern', '')}): {c['detail']}" for c in failures
        )
        print(f"{row['id']:<16} {row['feature']:<20} {status:<8} {detail}")

    by_feature = defaultdict(lambda: {"total": 0, "passed": 0})
    for row in results:
        bucket = by_feature[row["feature"]]
        bucket["total"] += 1
        bucket["passed"] += 1 if row["ok"] else 0

    print("\nPer-feature summary")
    print(f"{'feature':<20} {'cases':>6} {'pass':>6} {'rate':>8}")
    print("-" * 44)
    for feature in sorted(by_feature):
        bucket = by_feature[feature]
        rate = bucket["passed"] / bucket["total"] * 100
        print(f"{feature:<20} {bucket['total']:>6} {bucket['passed']:>6} {rate:>7.1f}%")


def main():
    parser = argparse.ArgumentParser(description="Run regex-based eval cases.")
    parser.add_argument("--set", default="eval_set.jsonl", help="Path to the JSONL eval set")
    parser.add_argument("--out", default="results.json", help="Path to write the JSON report")
    parser.add_argument("--base-dir", default=".", help="Base directory for relative artifact paths")
    args = parser.parse_args()

    cases = load_cases(args.set)
    if not cases:
        raise SystemExit(f"No cases found in {args.set}")

    results = [check_case(case, args.base_dir) for case in cases]
    print_report(results)

    passed = sum(1 for row in results if row["ok"])
    total = len(results)
    print(f"\nTotals: {passed}/{total} cases passed")

    report = {
        "set": str(args.set),
        "total": total,
        "passed": passed,
        "failed": total - passed,
        "results": results,
    }
    Path(args.out).write_text(json.dumps(report, indent=2), encoding="utf-8")
    print(f"Report written to {args.out}")

    return 0 if passed == total else 1


if __name__ == "__main__":
    sys.exit(main())
