# 2. Error Analysis

## Why This Lesson Exists

The most common mistake in AI development is skipping error analysis. Teams pick
generic metrics ("hallucination", "helpfulness", "toxicity") and build dashboards
before they have looked at what their system actually does wrong.

Hamel Husain is blunt about the failure mode: generic metrics create a false sense
of progress and fragment attention. The alternative is to look at real traces,
write open-ended notes about what went wrong, and let a taxonomy of failure modes
emerge **bottom-up** from the data.

> "The single most valuable activity in AI development."
> - Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)

This lesson teaches the process and applies it to agentic AEM development.

---

## Top-Down vs Bottom-Up

| Approach | How it works | Problem |
|----------|--------------|---------|
| **Top-down** | Start from common metrics (hallucination, toxicity) and look for them | Misses domain-specific failures; measures what is convenient, not what hurts |
| **Bottom-up** | Read traces, write open notes, cluster the notes into a taxonomy | Slower to start; far more actionable |

Use bottom-up. You can borrow top-down metrics later, once you know what your real
failures look like.

---

## The Process

### Step 1: Collect traces

A trace is a record of one end-to-end interaction: the prompt or task, the model's
reasoning, tool calls, intermediate artifacts, and the final output. For agentic
AEM development a trace should include:

- the task or issue text (BEAD task, PRD story, review comment),
- the agent and model version,
- the files it read and the tools it called,
- the generated diff or artifact,
- build and test output,
- the human verdict, if any.

Log traces somewhere you can search and filter. Start simple: one JSONL line per
run, plus the diff. A folder of run records is enough for your first 50 traces.

### Step 2: Remove friction from looking at data

You must remove all friction from reviewing traces. If finding a trace takes five
clicks and three systems, nobody will do it.

Hamel recommends building a simple data viewer tailored to the domain rather than
buying a generic dashboard. It can be a spreadsheet, a Streamlit/Gradio app, or a
few hundred lines of whatever you already use. What matters is that one screen
shows everything needed to judge the run:

- the task and acceptance criteria,
- the agent's plan and tool calls,
- the generated artifact or diff,
- build/test results,
- a place for open-ended notes and a binary good/bad label.

### Step 3: Open coding

Read traces and write **open-ended notes** describing any undesired behavior. Do not
try to fit notes into categories yet. Do not fix anything yet.

Examples of open notes from agent runs in this course:

- "Agent created a new HTTP client instead of reusing the shared connection manager."
- "Workflow step hardcodes `/content/dam/incoming` instead of using configuration."
- "Ignored the existing `SecurityScanResult` type and invented a duplicate."
- "Tests pass, but the agent never tested the infected-file path."
- "HTL uses `context='unsafe'` for a user-supplied field."
- "Dispatcher config caches `/content` - would leak personalized pages."
- "Index definition added, but no property matches the actual query."
- "Agent guessed the AEM API and invented a method that does not exist."

### Step 4: Build a taxonomy (axial coding)

Cluster the notes into named failure modes. An LLM can help draft the taxonomy, but
a human should verify it. Count the frequency of each mode. A small number of modes
often account for most of the pain.

Example taxonomy for AEM coding agents:

| Failure mode | Description | Frequency |
|--------------|-------------|-----------|
| `invented-api` | Calls a method or class that does not exist | 9 |
| `ignored-context` | Does not read existing types/utilities; duplicates them | 8 |
| `hardcoded-value` | Paths, credentials, URLs, or thresholds inline | 6 |
| `missing-negative-test` | Only tests the happy path | 5 |
| `wrong-annotation` | Incorrect OSGi/Sling annotations or attributes | 4 |
| `security-unsafe` | XSS, unsafe HTL context, missing auth check | 4 |
| `style-drift` | Naming/structure inconsistent with the codebase | 2 |

If three modes account for 60% of failures, you know where to spend your time. That
is the ROI of error analysis.

### Step 5: Turn failures into evals

Each failure mode becomes one or more eval cases:

- a binary assertion if it is mechanically checkable (`invented-api` -> compile),
- a judge rubric if it requires judgment (`style-drift`, `ignored-context`),
- a new synthetic test case if the scenario is missing from your set.

### Step 6: Repeat

Failure modes change as prompts, models, and tools change. Re-run error analysis on
fresh traces regularly. This is not a one-time audit.

---

## Binary Labels and Critiques

Hamel's practical advice: label examples **good or bad**, then add a written
critique. Binary labels are easier to agree on and easier to measure. The critique
carries the nuance.

| Label | Critique |
|-------|----------|
| bad | "Correct service, but injected `HttpClient` with `new` and hardcoded a 5s timeout. Should use the shared `ClamAVConnectionManager` and OSGi config." |
| good | "Read the existing interfaces, reused `SecurityScanResult`, and added a negative test for the infected path." |

Avoid 1-5 scales for the initial pass. They invite disagreement about whether
something is a 3 or a 4 and hide the real signal.

---

## Criteria Drift

A subtle but important phenomenon: **criteria drift**. Shreya Shankar et al.
describe it in [Who Validates the Validators?](https://arxiv.org/abs/2404.12272):

> "To grade outputs, people need to externalize and define their evaluation
> criteria; however, the process of grading outputs helps them to define that very
> criteria."

In practice:

- You cannot fully define "good" before seeing the range of outputs.
- Reviewing outputs teaches you what you actually care about.
- Your criteria will change as the model and product change.

Treat criteria as living documents. Version your eval set and rubrics alongside the
code. When a criterion changes, note why and re-label the affected examples.

For agentic AEM work this often shows up as:

- discovering an implicit convention in the codebase that the agent must follow,
- deciding that a "safe enough" pattern is actually unacceptable,
- realizing a check is too strict and rejects valid alternatives.

---

## Applied Workshop: Annotate 30 Agent Runs

Do this before writing evals. It takes about 90 minutes and will change what you
build.

1. **Collect** 30 traces from your AI coding tool on real course tasks. Mix
   successful and failed runs. Include at least 5 from a security-sensitive task.
2. **Build a viewer.** Create `evals/review.csv` with columns:
   `run_id, task, agent, artifact_path, build_result, test_result, label, notes,
   failure_mode`.
3. **Label** each run good/bad and write a one-sentence critique. Do not
   categorize yet.
4. **Cluster** the notes into failure modes. Make an LLM propose a taxonomy, then
   correct it yourself.
5. **Count** the modes. Compute the share of failures covered by the top three.
6. **Pick** the top three modes and write:
   - one binary assertion per mechanically checkable mode,
   - one judge criterion per judgment-based mode.
7. **Record** the taxonomy in `evals/TAXONOMY.md` with counts and example run IDs.

You will use the output of this workshop in [Unit Evals](03-unit-evals.md) and in
Lab 31.

---

## Anti-Patterns

| Anti-pattern | Why it fails |
|--------------|--------------|
| Starting with a metric dashboard | You optimize what is easy to measure, not what matters |
| Labeling on a 1-5 scale | Raters disagree; the signal is noisy |
| Reviewing only successes | You learn nothing about failure modes |
| Skipping the data viewer | Review friction kills the practice |
| Treating the taxonomy as final | Criteria drift is real; revise it |
| Fixing while annotating | You contaminate the sample and lose comparability |

---

## Key Takeaways

- Look at the data first. Build the taxonomy bottom-up.
- A trace includes the trajectory, not just the final artifact.
- Binary labels plus written critiques beat numeric scales.
- A few failure modes usually explain most of the failures.
- Turn each mode into an assertion or a judge criterion.
- Expect criteria to drift; version and re-label.

---

## References

- Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)
- Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/) (Level 2, Looking at Your Traces)
- Shankar et al., [Who Validates the Validators?](https://arxiv.org/abs/2404.12272)
- Shreya Shankar, [Data Flywheels for LLM Applications](https://www.sh-reya.com/blog/ai-engineering-flywheel/)

Previous: [Why Evals](01-why-evals.md) | Next: [Unit Evals](03-unit-evals.md)
