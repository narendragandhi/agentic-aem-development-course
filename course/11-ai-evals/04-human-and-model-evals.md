# 4. Human & Model Evals

## Why This Lesson Exists

Level 1 assertions catch rule violations. They cannot tell you whether a workflow
process handles an ambiguous spec sensibly, whether a Sling Model is well designed,
or whether a generated explanation is grounded in the retrieved AEM documentation.

Level 2 evaluation covers those cases with two tools:

1. **Human review of traces** - the source of truth.
2. **LLM-as-judge** - a way to scale review, but only after alignment.

This lesson covers both, and the part most teams skip: proving the judge agrees with
humans.

---

## Part 1: Log Traces

You cannot review what you did not record. A useful trace for agentic AEM
development includes:

| Field | Example |
|-------|---------|
| `run_id` | `2026-11-07T14-02-11Z-a3f9` |
| `task` | BEAD task ID + title, or PRD story |
| `agent` / `model` | `aem-coder`, `claude-...` |
| `context_read` | Files read, docs retrieved, tools called |
| `plan` | The agent's plan or reasoning summary, if available |
| `artifact` | Diff, generated files, or workflow/model XML |
| `build` | Compile/test result and relevant log lines |
| `human_label` | `good` / `bad` (initially empty) |
| `human_critique` | Free-text reason |
| `failure_mode` | Taxonomy label from the error-analysis lesson |

Store one JSON object per run. Keep the raw artifact alongside it, or store a diff
that can be applied to the repo.

### Where to log in this course

- **Local:** `evals/traces/<run_id>.json` + `evals/traces/<run_id>.diff`.
- **CI:** upload the trace folder as a build artifact.
- **Tooling:** if you already use LangSmith, Arize, Braintrust, or OpenTelemetry,
  log there too. Do not let tooling dictate the process; a folder works.

---

## Part 2: Human Review

Human review is the anchor. Do it first, before trusting any judge.

### Make the review easy

Remove friction. A reviewer should see everything needed on one screen:

- the task and acceptance criteria,
- the agent's plan and tool calls,
- the diff or artifact,
- build/test results,
- a binary good/bad control,
- a notes box,
- a link to the failure taxonomy.

A spreadsheet is acceptable. A small web app is better if you review often. Hamel
reports teams with a tailored viewer iterate roughly an order of magnitude faster
than teams without one.

### Label binarily, critique richly

| Aspect | Recommendation |
|--------|----------------|
| Verdict | Binary `good` / `bad` |
| Nuance | Written critique, not a score |
| Scale | Avoid 1-5 Likert in the first pass |
| Volume | Start with all traces; sample later |
| Cadence | Weekly or per release; more often for high-risk work |

Example:

```
verdict: bad
critique: The process step compiles and the happy path is correct. But for an
INFECTED result it sets PROCESS_AUTO_ADVANCE=true and falls through to the clean
route. It should throw WorkflowException or route to quarantine. This is a
security-relevant failure.
failure_mode: wrong-routing
```

Reviewer agreement matters. If two reviewers disagree, that is a signal that the
criterion needs sharpening - not that one reviewer is wrong. This is criteria drift
in action.

---

## Part 3: LLM-as-Judge

An LLM judge is a model prompted to grade another model's output. It is useful for
scale, but it is not a silver bullet.

### What judges are good at

- Pairwise comparison: "which of these two outputs is better for the task?"
- Checking a narrow criterion with a clear rubric.
- Producing a critique that explains a verdict.
- Screening large volumes so humans review the uncertain cases.

### What judges are bad at

- Subtle correctness in specialized domains.
- Self-grading (the model that produced the output grading itself).
- Stable absolute scores on a Likert scale.
- Resisting position, length, and formatting bias without controls.

### Practical rules from Hamel and the Applied LLMs authors

| Rule | Why |
|------|-----|
| **Use pairwise comparisons when possible** | More stable than absolute scores |
| **Swap positions** | Controls position bias; attribute wins after swapping |
| **Allow ties** | Some pairs are genuinely equal |
| **Ask for a critique before the verdict** | Improves reliability; gives you debugging material |
| **Control for length** | Judges favor longer answers |
| **Use the strongest model you can afford** | Critiquing is harder than generating |
| **Keep the judge's output binary** | Easier to align and reason about |

> "Instead of asking the LLM to score a single output on a Likert scale, present it
> with two options and ask it to select the better one."
> - Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/)

---

## Part 4: Align the Judge with Humans

This is the step that separates a useful judge from a plausible-sounding one.

### The alignment loop

```
┌─────────────────────────────────────────────────────────────────┐
│                    JUDGE ALIGNMENT LOOP                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  1. Human labels a sample        ──▶  good/bad + critique       │
│                                                                 │
│  2. Judge labels the same sample ──▶  verdict + critique        │
│                                                                 │
│  3. Compare                                                      │
│       - confusion matrix                                         │
│       - precision, recall, F1                                    │
│       - read the disagreements                                   │
│                                                                 │
│  4. Improve the judge                                            │
│       - sharpen the rubric                                       │
│       - add critiques as few-shot examples                       │
│       - constrain the task                                       │
│                                                                 │
│  5. Repeat until the judge is good enough, then monitor          │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

Hamel's Honeycomb example went from 68% to 94% agreement over three iterations by
logging the model response, the judge critique, and the human critique in a
spreadsheet and revising the judge prompt.

### Measure with precision and recall, not raw agreement

Raw agreement is misleading when classes are imbalanced. If 95% of outputs are
good, a judge that always says "good" has 95% agreement and is useless.

Track the confusion matrix:

|  | Human: bad | Human: good |
|--|------------|-------------|
| **Judge: bad** | true positive | false positive |
| **Judge: good** | false negative | true negative |

Then report:

- **Precision** (when the judge says bad, how often is it right?)
- **Recall** (of the truly bad outputs, how many does the judge catch?)

For security scanning, recall matters more: missing an infected file is worse than a
false alarm. For reviewer automation, precision may matter more: repeated false
failures erode trust.

> "Using raw agreement is generally not recommended and can be misleading when
> classes are imbalanced. Instead, you should typically measure precision and recall
> separately."
> - Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/)

### Sample the disagreements

Numbers tell you whether the judge is aligned. Reading the disagreements tells you
**why** it is not. Every disagreement is either:

- a judge error (fix the rubric/prompt),
- a human error (fix the label),
- an ambiguous criterion (sharpen the definition).

---

## Part 5: Criteria Drift

Criteria drift is unavoidable. The lesson is to manage it, not fight it.

- Version the rubric and the eval set.
- Record why a criterion changed.
- Re-label affected examples.
- Keep a small "golden" set that you re-check after every judge change.
- Re-run alignment periodically, especially after model or prompt changes.

Different stakeholders may hold different criteria. Surface the disagreement and
reconcile it explicitly rather than letting the judge average it away.

> "It is impossible to completely determine evaluation criteria prior to human
> judging of LLM outputs."
> - Shankar et al., [Who Validates the Validators?](https://arxiv.org/abs/2404.12272)

---

## Part 6: Reference-Free Evals as Guardrails

Some evals do not need a golden answer. A reference-free eval judges the output from
the input and the output alone - for example, whether a summary is grounded in the
source, or whether an answer cites a retrieved document.

Reference-free evals can double as **guardrails**: if the eval fails, do not show
the output or do not let the agent proceed.

AEM examples:

- A generated explanation must cite a retrieved Experience League URL.
- A notification template must escape user-supplied values.
- A workflow decision must include a reason code.
- A Dispatcher rule must not cache a personalized path.

Used this way, an eval stops being a report and becomes a runtime safety check.

---

## A Judge Rubric for AEM Code Review

Here is a narrow, binary rubric you can adapt. Keep each criterion separate; do not
ask one judge to score "overall quality".

```
You are reviewing an AEM Java artifact for ONE criterion.

Criterion: Does the artifact reuse existing project types instead of duplicating them?

Definitions:
- PASS: references existing interfaces/classes from the repo where available.
- FAIL: introduces a duplicate type, or invents a method that does not exist.

Evidence: You are given the task, the relevant existing files, and the generated artifact.

Return JSON:
{
  "verdict": "pass" | "fail",
  "critique": "one or two sentences citing the specific evidence",
  "evidence": ["file:line or symbol names"]
}
```

Run this per criterion, not as a single holistic judgment. Narrow judges are easier
to align and easier to debug.

---

## Exercise: Align a Judge

1. Pick one failure mode from your taxonomy that needs judgment (for example,
   `ignored-context` or `style-drift`).
2. Have a human label 25 traces good/bad with critiques.
3. Write a narrow judge prompt for that criterion.
4. Run the judge on the same 25 traces.
5. Build the confusion matrix and compute precision and recall.
6. Read every disagreement and revise the rubric or add few-shot critiques.
7. Repeat once. Record the before/after numbers in `evals/JUDGE-ALIGNMENT.md`.

Do not proceed to scale until recall and precision are acceptable for the risk of
the task.

---

## Anti-Patterns

| Anti-pattern | Why it fails |
|--------------|--------------|
| Trusting a judge before alignment | You are measuring the judge's taste, not quality |
| Using raw agreement on imbalanced data | A lazy judge looks great |
| One holistic judge for all criteria | Hard to align, impossible to debug |
| Letting a model grade its own output | Over-trust and self-preference bias |
| Ignoring position/length bias | Judges systematically favor one side or longer answers |
| Freezing the rubric forever | Criteria drift makes it stale |

---

## Key Takeaways

- Log traces with the trajectory, not just the final output.
- Humans label first; binary verdicts plus critiques.
- Use LLM-as-judge for scale, with pairwise comparisons and bias controls.
- Align the judge with humans using precision and recall, not raw agreement.
- Read the disagreements - they tell you what to fix.
- Criteria drift is normal; version the rubric and re-align regularly.
- Reference-free evals can double as runtime guardrails.

---

## References

- Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/) (Level 2)
- Hamel Husain, [Creating a LLM-as-a-Judge That Drives Business Results](https://hamel.dev/blog/posts/llm-judge/)
- Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)
- Shankar et al., [Who Validates the Validators?](https://arxiv.org/abs/2404.12272)
- Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/) (Sections 1.4.2-1.4.6)

Previous: [Unit Evals](03-unit-evals.md) | Next: [The Data Flywheel](05-data-flywheel.md)
