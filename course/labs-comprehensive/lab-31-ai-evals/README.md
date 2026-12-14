# Lab 31: Build an Eval Set for an AEM Agent (4 hours)

## Lab Overview

| Attribute | Value |
|-----------|-------|
| **Duration** | 4 hours |
| **Difficulty** | Intermediate |
| **Prerequisites** | Modules 10 and 11; a working `mvn clean install`; 20-30 agent traces |
| **Objectives** | Run error analysis, write assertions, align a judge, and wire evals into CI |

---

## Objective

Build a small, trustworthy eval suite for one AEM agent workflow. By the end you
will have:

- a failure taxonomy from real traces,
- a Level 1 assertion set that runs on every change,
- an aligned Level 2 judge for one subjective criterion,
- a report and a BEAD task for every failure,
- the suite wired into CI or a pre-commit check.

The point is not size. A 20-case suite you trust beats a 200-case suite nobody
runs.

---

## Deliverables

| # | Artifact | Location |
|---|----------|----------|
| 1 | Failure taxonomy with counts | `evals/TAXONOMY.md` |
| 2 | Trace review sheet | `evals/review.csv` |
| 3 | Eval set | `evals/eval_set.jsonl` |
| 4 | Runner output | `evals/results.json` |
| 5 | Judge rubric + alignment numbers | `evals/JUDGE-ALIGNMENT.md` |
| 6 | BEAD tasks for failures | `course/03-bead-tasks/` |
| 7 | CI or pre-commit hook | `.github/workflows/` or `.git/hooks/pre-commit` |

---

## Part 1: Error Analysis (60 min)

### 1.1 Collect traces

Run your AI coding tool on 20-30 real course tasks. Save each run:

```
evals/traces/<run_id>.json     # task, agent, model, tool calls, plan
evals/traces/<run_id>.diff     # generated diff or artifact
```

If you do not have a logging harness, create a minimal one now. A JSON file per run
is sufficient. Include the task text, the files read, and the artifact.

### 1.2 Build a review sheet

Create `evals/review.csv` with these columns:

```csv
run_id,task,feature,scenario,artifact_path,build,test,label,critique,failure_mode
```

### 1.3 Label and cluster

1. Read every trace.
2. Write a one-sentence critique and a binary `good`/`bad` label.
3. Cluster the critiques into named failure modes.
4. Count the modes.
5. Record the taxonomy in `evals/TAXONOMY.md`:

```markdown
# Failure Taxonomy

| Mode | Description | Count | Example run |
|------|-------------|-------|-------------|
| invented-api | Invented a method/class that does not exist | 9 | run-014 |
| ignored-context | Duplicated an existing type | 7 | run-003 |
| hardcoded-value | Inline path or credential | 5 | run-021 |
| missing-negative-test | Happy path only | 4 | run-008 |
| unsafe-htl | context="unsafe" | 2 | run-017 |

Top 3 modes cover 21 of 30 failures (70%).
```

**Checkpoint:** you must have counts and example run IDs before moving on. If you
have not looked at the data, stop and do it.

---

## Part 2: Level 1 Assertions (75 min)

### 2.1 Choose the top modes

Pick the two or three most frequent failure modes that are mechanically checkable.
Skip the subjective ones for now; they are Part 3.

### 2.2 Write cases

Create `evals/eval_set.jsonl`. Start from
[`eval_set.example.jsonl`](eval_set.example.jsonl) and add your own. Each line:

```json
{"id":"svc-001","feature":"osgi-service","scenario":"new-service","input":"...","artifact":"artifacts/svc-001/AntivirusScanServiceImpl.java","assertions":[{"type":"must_match","pattern":"@Component"},{"type":"must_not_match","pattern":"new\\s+ClamAVConnectionManager"}]}
```

Rules:

- One scenario per case.
- Assertions are independent and narrow.
- Prefer an execution-based check when the artifact can run (see 2.4).
- Do not generate expected outputs with an LLM and treat them as truth.

### 2.3 Write the runner

Implement `evals/run_evals.py` (or a JUnit class). It must:

- read `eval_set.jsonl`,
- read each artifact,
- apply `must_match` and `must_not_match` regex assertions,
- print a per-case and per-feature summary,
- write `evals/results.json`,
- exit non-zero if any assertion fails.

A reference implementation is included at [`run_evals.py`](run_evals.py). It uses
only the Python standard library and works as a starting point:

```bash
python3 evals/run_evals.py --set evals/eval_set.jsonl --out evals/results.json
```

If you prefer Java, implement the same contract as JUnit tests and run them with
Maven.

### 2.4 Add execution-based checks

For at least two cases, replace or supplement a regex with a real command:

- compile the generated source,
- run a generated test,
- validate a Dispatcher config,
- parse a workflow model,
- replay security payloads through the scanner.

Record the command and its expected exit condition in the case.

**Checkpoint:** the runner should fail on at least one current artifact. If
everything passes on the first run, your assertions are too weak or your cases are
too easy.

---

## Part 3: Align a Judge (60 min)

### 3.1 Pick one subjective criterion

Choose one mode from Part 1 that needs judgment, for example `ignored-context` or
`style-drift`.

### 3.2 Human labels first

Label 25 traces good/bad for that criterion with a one-sentence critique. Store
them in `evals/judge_sample.jsonl` or a spreadsheet.

### 3.3 Write a narrow judge

Use [`judge-rubric.md`](judge-rubric.md) as a template. The judge must return:

```json
{"verdict":"pass|fail","critique":"...","evidence":["..."]}
```

### 3.4 Measure alignment

Build the confusion matrix and compute:

- precision = TP / (TP + FP)
- recall = TP / (TP + FN)

Record the numbers in `evals/JUDGE-ALIGNMENT.md`:

```markdown
# Judge Alignment

Criterion: ignored-context
Sample: 25 human-labeled traces
Human bad: 10

|  | Human bad | Human good |
|--|-----------|------------|
| Judge bad | 8 | 2 |
| Judge good | 2 | 13 |

Precision: 8/10 = 0.80
Recall: 8/10 = 0.80
Disagreements: 4 (2 FP, 2 FN)
Main failure: judge accepts a duplicate helper when names differ
Revision: added 2 few-shot critiques; re-run below.
```

### 3.5 Iterate once

Read every disagreement, sharpen the rubric or add few-shot critiques, and re-run.
Record the before/after numbers. Stop when the judge is good enough for the risk of
the task - not when it is perfect.

**Checkpoint:** do not use the judge in CI until you have precision and recall
numbers on human-labeled data.

---

## Part 4: Close the Loop (45 min)

### 4.1 Turn failures into BEAD tasks

For every failing case, create a BEAD task:

```yaml
id: SAW-EVAL-001
title: "Fix invented-api failures in generated services"
type: task
status: pending
eval_case: svc-002
trace: evals/traces/run-014.json
critique: "Agent called ClamAVConnectionManager.scanStream() which does not exist."
acceptance_criteria:
  - criteria: "Generated code compiles against the real API"
    status: pending
  - criteria: "Eval case svc-002 passes"
    status: pending
```

### 4.2 Wire into CI

Add a job (or pre-commit hook) that runs:

```bash
mvn -q -pl core test
python3 evals/run_evals.py
```

Upload `evals/results.json` and `evals/traces/` as artifacts. Do not block on the
judge until it is aligned; start by reporting it.

### 4.3 Record the experiment

In `evals/EXPERIMENTS.md`, record:

- the baseline pass rate,
- the change you made,
- the new pass rate,
- whether the judge agreed with human labels on the changed cases.

---

## Grading Rubric (100 points)

| Criterion | Points | Evidence |
|-----------|--------|----------|
| Error analysis quality | 20 | 20+ traces, critiques, taxonomy with counts and examples |
| Level 1 coverage | 25 | Cases map to top failure modes; narrow assertions; execution checks |
| Runner correctness | 15 | Deterministic, clear output, non-zero exit on failure, results written |
| Judge alignment | 20 | Human labels, confusion matrix, precision/recall, one improvement iteration |
| Loop closure | 10 | BEAD tasks for failures; CI/pre-commit wiring |
| Documentation | 10 | README/NOTES explain decisions; taxonomy and rubrics versioned |

**Passing:** 70 points. **Distinction:** 90+ with a documented regression caught by
the suite.

---

## Extensions

- **Synthetic data:** generate 30 cases across features/scenarios/personas and verify
  each triggers the intended scenario.
- **Dynamic few-shot:** retrieve accepted artifacts and rejected critiques into the
  agent's context; measure review approval rate before and after.
- **A/B test:** compare two prompts on rework rate across 20 real tasks.
- **Multi-step validation:** add a classifier eval for tool/branch selection and a
  codegen eval for the artifact.
- **Cost tracking:** record tokens and wall-clock time per case; add a cost
  regression check.

---

## Common Mistakes

| Mistake | Fix |
|---------|-----|
| Writing evals before looking at traces | Do Part 1 first |
| Exact-match assertions on generated code | Assert properties, not formatting |
| One holistic judge | One narrow criterion per judge |
| Trusting a judge with no human labels | Align first, then scale |
| Chasing 100% pass rate | Set a threshold appropriate to risk |
| Never updating the suite | Review monthly; delete stale cases |

---

## References

- Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/)
- Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)
- Shreya Shankar, [Data Flywheels for LLM Applications](https://www.sh-reya.com/blog/ai-engineering-flywheel/)
- Shankar et al., [Who Validates the Validators?](https://arxiv.org/abs/2404.12272)
- Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/)
- Module [AI Evals for Agentic AEM](../../11-ai-evals/README.md)
