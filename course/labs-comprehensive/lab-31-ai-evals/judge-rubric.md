# Judge Rubric Template

Use one narrow criterion per judge. Do not ask a single judge to assess overall
quality. This template follows the alignment process in
[Module 11, Lesson 4](../../11-ai-evals/04-human-and-model-evals.md).

---

## Criterion

```
Criterion: <one sentence, e.g. "Does the artifact reuse existing project types
instead of duplicating them?">
```

## Definitions

```
PASS: <what counts as success, with concrete examples>
FAIL: <what counts as failure, with concrete examples>
NOT APPLICABLE: <when the criterion cannot be judged; treat separately>
```

## Inputs

The judge receives:

- `task`: the original request and acceptance criteria,
- `context`: the relevant existing files and symbols,
- `artifact`: the generated output,
- `build`: compile/test result, if available.

Do not give the judge the agent's hidden reasoning unless it is part of the trace
you are evaluating. Judge the output and the evidence it can see.

## Output Contract

Return strict JSON:

```json
{
  "verdict": "pass",
  "critique": "One or two sentences citing specific evidence.",
  "evidence": ["File.java:42", "ExistingType"]
}
```

Rules:

- `verdict` is exactly `pass` or `fail`.
- `critique` must reference the evidence, not restate the criterion.
- `evidence` lists file paths, line numbers, or symbol names.
- Do not output a score, a percentage, or a Likert rating.

## Bias Controls

If you use pairwise comparisons:

- swap the order of A and B, run twice, and average the result,
- allow ties,
- keep the two responses similar in length,
- ask for the critique before the verdict.

## Alignment Checklist

Before using the judge at scale, record:

- [ ] 25+ human-labeled examples with critiques
- [ ] Confusion matrix (TP, FP, TN, FN)
- [ ] Precision and recall computed separately
- [ ] Every disagreement read and categorized
- [ ] At least one rubric or few-shot revision
- [ ] Before/after precision and recall recorded
- [ ] A decision on the acceptable threshold for this task's risk

Store the results in `evals/JUDGE-ALIGNMENT.md`.

## Example Judge Prompt

```
You are evaluating ONE criterion: does the artifact reuse existing project types
instead of duplicating them?

Definitions:
- PASS: the artifact references existing interfaces/classes from the provided context.
- FAIL: the artifact introduces a duplicate type, or invents a method/class that
  does not exist in the context.

You will receive the task, the relevant context, and the artifact.

First write a short critique citing specific evidence. Then return strict JSON:
{"verdict":"pass|fail","critique":"...","evidence":["..."]}

Do not give a numeric score.
```

## Calibration Notes

- Criteria drift is expected. Version this file and record changes.
- Re-align after model upgrades, prompt changes, or a shift in the input
  distribution.
- A judge that is 80% precise on a low-risk task may be acceptable; a judge used as
  a security gate should be tuned for recall.
