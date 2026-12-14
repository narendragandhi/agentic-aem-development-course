# 5. The Data Flywheel

## Why This Lesson Exists

Level 1 assertions and an aligned judge give you measurements. Measurements are not
the goal. The goal is a **loop**: use production data to find failures, fix them,
and measure whether the fix worked. Shreya Shankar calls this a **data flywheel**.

This lesson adapts her three-part framework from
[Data Flywheels for LLM Applications](https://www.sh-reya.com/blog/ai-engineering-flywheel/):

1. **Evaluation** - define success metrics.
2. **Monitoring** - operationalize the metric implementations.
3. **Continual improvement** - close the loop.

It also covers A/B testing (Hamel's Level 3) and how to avoid optimizing the wrong
thing.

---

## The Flywheel

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                            DATA FLYWHEEL                                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌──────────────┐      ┌──────────────┐      ┌───────────────────────┐    │
│   │  EVALUATION  │─────▶│  MONITORING  │─────▶│  CONTINUAL IMPROVEMENT │    │
│   │              │      │              │      │                       │    │
│   │ choose       │      │ run metrics  │      │ fix prompts, code,    │    │
│   │ metrics      │      │ on fresh     │      │ retrieve few-shot     │    │
│   │ from data    │      │ traces       │      │ examples, update data │    │
│   │ implement    │      │ detect drift │      │ re-run evals          │    │
│   │ them         │      │ re-align     │      │                       │    │
│   └──────▲───────┘      └──────────────┘      └───────────┬───────────┘    │
│          │                                                │                │
│          └──────────── new traces and labels ──────────────┘                │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

The loop only closes if you keep logging traces and keep labeling a sample. If the
data stops flowing, the flywheel stops.

---

## Part 1: Evaluation - Define Success Metrics

### Choose metrics from data, not theory

You cannot determine the right criteria by theorizing about possible failures. You
need to look at real outputs. Some failure modes only appear in your data, and some
are quirks of your task.

Task-specific examples from this course:

| Signal | Why it matters |
|--------|----------------|
| `invented-api` | The agent hallucinates AEM/Sling methods |
| `ignored-context` | It does not reuse existing project types |
| `hardcoded-value` | Paths, credentials, thresholds are inline |
| `missing-negative-test` | Only the happy path is tested |
| `unsafe-htl` | XSS risk in generated views |
| `over-caching` | Dispatcher caches personalized content |
| `false-positive` | Security scanner blocks legitimate assets |
| `false-negative` | Scanner misses a known malicious payload |

Naming these from your data is what makes the metrics actionable. "Quality" is not a
metric.

### Implement metrics two ways

| Kind | Use for | Example |
|------|---------|---------|
| **Code-based** | Deterministic heuristics | Compiles; regex for `context="unsafe"`; no secrets; index XML parses |
| **LLM-based** | Subjective or complex criteria | Is the service boundary idiomatic? Is the explanation grounded? |

Prefer code-based when it works. It is cheaper, deterministic, and easier to trust.
Reserve the judge for what code cannot capture.

### Validate multi-step pipelines

Agentic systems are graphs of LLM and code nodes, not a single call. Shreya borrows
three node types from Han Lee's framing. Each needs a different kind of validator.

| Node type | What it does | How to validate | AEM example |
|-----------|--------------|-----------------|-------------|
| **Classifier** | Routes or chooses a state | Accuracy, precision, recall, F1 | Does the agent choose the right workflow branch or tool? |
| **Writer** | Generates prose or content | Adherence to rubric; groundedness; tone | Generated explanation of a scan result |
| **Codegen / compiler** | Produces code or config | Static analysis, linters, tests, execution | Generated service, HTL, Dispatcher config |

Errors compound across nodes. Validate intermediate outputs too, not only the final
artifact. A perfect final diff can come from a wrong plan and a lucky guess.

### Validate inputs as well as outputs

Do not only grade what the model produces. Reject inputs the pipeline was not
designed for, or flag them for review.

Examples:

- the requested component is outside this repository's conventions,
- the task lacks acceptance criteria,
- the retrieved context is empty or unrelated,
- the input contains a credential or PII,
- the request is a prompt-injection attempt embedded in content.

Shreya cites Postel's Law here: be strict in what you send to the LLM, and liberal
in what you accept as a valid response.

---

## Part 2: Monitoring - Keep the Metrics Honest

Metrics go stale. Models change under the hood, prompts change, and the distribution
of inputs changes. Monitoring is how you notice.

### Reassess the metric set

- Review metric scores over time; look for clusters of low performance.
- Watch for new failure modes that no metric covers.
- Remove metrics that do not correlate with the outcome you care about.
- An LLM can propose updates to the metric set from sampled data, but a human should
  approve them.

### Keep implementations aligned

- For code-based metrics, periodically review that the code still captures the
  intent.
- For LLM judges, re-run the alignment loop on recent data.
- Retrieve recent labeled examples as dynamic few-shot demonstrations.
- Prioritize examples where the judge and human disagreed.

### Track the right denominator

A pass rate is only meaningful if the case mix is stable. Record:

- total cases,
- cases per feature,
- pass rate per feature,
- failures per failure mode,
- the model and prompt version.

A 90% pass rate on easy cases is not comparable to 80% on hard ones.

---

## Part 3: Continual Improvement - Close the Loop

### Manual iteration

- Review low-scoring traces weekly.
- Rewrite the output correctly and document why.
- Update the prompt, the context retrieval, or the code.
- Re-run the eval set and compare against the baseline.
- Record the experiment and result.

### Automated improvement

Shreya describes a loop that keeps a database of traces with scores and human
fixes, then retrieves similar fixed traces as few-shot examples at runtime. This
shifts prompt engineering toward retrieval: how do you retrieve the most
informative, most relevant examples?

For AEM work, a practical version is:

1. Keep a small library of accepted and rejected artifacts per feature.
2. Retrieve relevant accepted examples into the agent's context.
3. Include rejected examples with the review critique so the agent avoids them.
4. Refresh the library as conventions evolve.

### Decompose quality into dimensions

Instead of one holistic "is it good?", label dimensions separately:

- correctness,
- reuse of existing types,
- security,
- test coverage,
- style consistency.

Separate dimensions are easier for humans to label consistently, easier for judges
to validate, and easier to act on. If most failures cluster in one dimension, you
know where to invest.

---

## Level 3: A/B Testing

A/B testing is Hamel's Level 3. It compares real outcomes, not offline judgments.

| Offline (Levels 1-2) | Online (Level 3) |
|----------------------|------------------|
| Does the artifact pass our checks? | Does the change improve what users or the business care about? |
| Fast, cheap, safe | Slow, expensive, real |
| Run continuously | Run after significant changes |

For agentic AEM development, worthwhile A/B tests include:

- a new prompt or context strategy vs the current one (rework rate),
- a reviewer agent in the loop vs human-only review (escaped defects),
- dynamic few-shot retrieval vs static examples (review approval rate),
- a stricter security gate (false positives vs caught threats).

Measure a business-relevant outcome, not a proxy that is easy to game.

---

## Goodhart's Law

> "When a measure becomes a target, it ceases to be a good measure."

Hamel warns that overemphasizing one eval can hurt overall performance. Examples:

- optimizing a factual-consistency score can produce vague summaries that are less
  likely to be wrong but also less useful,
- optimizing for "no security findings" can push the agent to detect less,
- optimizing for shorter responses can drop necessary explanation.

Keep a small portfolio of evals and watch for the side effects of over-optimizing
one.

---

## A Flywheel for This Course

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    AEM AGENT FLYWHEEL IN PRACTICE                           │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  Weekly                                                                     │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │ 1. Sample 20 recent agent traces from evals/traces/                 │   │
│  │ 2. Human-label good/bad + critique                                  │   │
│  │ 3. Run Level 1 assertions and the aligned judge                     │   │
│  │ 4. Compare judge to human (precision/recall)                        │   │
│  │ 5. Cluster failures; update TAXONOMY.md                             │   │
│  │ 6. Add or revise eval cases for the top failure mode                │   │
│  │ 7. Fix prompt/context; record the experiment                        │   │
│  │ 8. Re-run the full eval set; compare to baseline                    │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
│  Monthly                                                                    │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │ - Re-align the judge on fresh labels                                │   │
│  │ - Prune metrics that no longer correlate with outcomes              │   │
│  │ - Review the eval set for coverage gaps                             │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Anti-Patterns

| Anti-pattern | Why it fails |
|--------------|--------------|
| A flywheel with no new traces | Metrics go stale and drift |
| Never re-labeling | The judge silently diverges |
| One aggregate score | Hides which feature regressed |
| Optimizing a proxy | Goodhart's law; side effects go unseen |
| Automating improvement without review | Bad examples get retrieved into prompts |
| Measuring only outputs, not intermediate steps | Errors compound and are invisible |

---

## Key Takeaways

- The flywheel is Evaluation -> Monitoring -> Continual Improvement, fed by fresh
  traces.
- Choose metrics from data, implement them with code first and judges second.
- Validate intermediate nodes and inputs, not only final outputs.
- Monitor for drift and keep the judge aligned on recent data.
- Decompose quality into dimensions for better labels and better fixes.
- Use A/B tests (Level 3) for significant changes and business outcomes.
- Avoid over-optimizing a single metric.

---

## References

- Shreya Shankar, [Data Flywheels for LLM Applications](https://www.sh-reya.com/blog/ai-engineering-flywheel/)
- Shreya Shankar, [In Defense of AI Evals, for Everyone](https://www.sh-reya.com/blog/in-defense-ai-evals/)
- Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/) (Level 3)
- Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)
- Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/)

Previous: [Human & Model Evals](04-human-and-model-evals.md) | Next: [Evals for Agentic AEM](06-evals-for-agentic-aem.md)
