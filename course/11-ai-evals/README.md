# Module 11: AI Evals for Agentic AEM Development

## Module Overview

Agentic development moves fast. An agent can scaffold an OSGi service, rewrite a
workflow process, generate HTL, or produce a Dispatcher config in minutes. The hard
question is not "can the agent produce something?" but "is the output actually
good, and did our last change make it better or worse?"

This module answers that question with **evals**: the systematic measurement of
application quality. It follows the methods taught by **Hamel Husain** and
**Shreya Shankar** in [AI Evals For Engineers & PMs](https://evals.info), and adapts
them to the AEM and agentic-development context of this course.

> "Evals" is not a dashboard, a single score, or a vendor product. Hamel and Shreya
> define it simply as **the systematic measurement of application quality** - a
> continuous, deliberate way of checking whether the system is working.
>
> - Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/)
> - Shreya Shankar, [In Defense of AI Evals, for Everyone](https://www.sh-reya.com/blog/in-defense-ai-evals/)

The goal of this module is to make you dangerous with a spreadsheet, a handful of
binary assertions, and a small set of real traces - before you reach for a
framework.

---

## Learning Objectives

By the end of this module, you will be able to:

- [ ] Explain why vibe checks do not scale for agentic AEM development
- [ ] Run a bottom-up error analysis on agent traces and produce a failure taxonomy
- [ ] Write scoped, binary, assertion-based evals for agent output
- [ ] Generate realistic test cases from features, scenarios, and personas
- [ ] Log and review traces, and align an LLM-as-judge with human judgment
- [ ] Measure judge quality with precision and recall, not raw agreement
- [ ] Apply Shreya Shankar's evaluation -> monitoring -> continual-improvement flywheel
- [ ] Wire evals into the course's BMAD, BEAD, GasTown, and TDD workflows
- [ ] Build an eval set for AEM artifacts: OSGi services, workflows, Sling Models, HTL, Dispatcher, Oak indexes

---

## Prerequisites

| Requirement | Why |
|-------------|-----|
| Module 10 (TDD Integration) | Evals reuse the assertion and RED-GREEN-REFACTOR mindset |
| A working course build (`mvn clean install`) | You need real outputs and test logs to evaluate |
| An AI coding tool (Claude Code, Cursor, or Copilot) | You will evaluate its output, not just run it |
| Familiarity with JUnit 5 | Level 1 evals are just assertions |

---

## Module Contents

| Section | Topic | Duration | Source ideas |
|---------|-------|----------|--------------|
| [1. Why Evals](01-why-evals.md) | The demo-to-production gap, the three levels of evaluation | 45 min | Hamel, Shreya |
| [2. Error Analysis](02-error-analysis.md) | Trace review, bottom-up taxonomy, criteria drift | 90 min | Hamel, Shreya |
| [3. Unit Evals](03-unit-evals.md) | Binary assertions, scoped tests, synthetic test cases | 90 min | Hamel |
| [4. Human & Model Evals](04-human-and-model-evals.md) | Traces, LLM-as-judge, alignment, precision/recall | 90 min | Hamel, Shreya |
| [5. The Data Flywheel](05-data-flywheel.md) | Evaluation, monitoring, continual improvement, A/B | 60 min | Shreya |
| [6. Evals for Agentic AEM](06-evals-for-agentic-aem.md) | AEM-specific eval sets and CI wiring | 90 min | Course authors |
| [Lab 31](../labs-comprehensive/lab-31-ai-evals/README.md) | Build and run your own eval set | 4 hours | Applied lab |

**Module total:** about 7.75 hours of instruction plus the lab.

---

## The Three Levels of Evaluation

Hamel Husain's framing is the backbone of this module. The cost and cadence of
each level are different, which is exactly why you run them differently.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         THREE LEVELS OF EVALUATION                          │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   LEVEL 3  ┌───────────────────────────────────────────────────────────┐   │
│   A/B test │ Real users, real outcomes. Run after significant changes.  │   │
│            │ Cost: high            Cadence: product milestones           │   │
│            └───────────────────────────────────────────────────────────┘   │
│                                  ▲                                          │
│   LEVEL 2  ┌───────────────────────────────────────────────────────────┐   │
│   Human &  │ Traces, human review, LLM-as-judge. Pairwise comparisons,  │   │
│   model    │ judge alignment, qualitative critiques.                   │   │
│            │ Cost: medium          Cadence: scheduled (weekly/monthly)  │   │
│            └───────────────────────────────────────────────────────────┘   │
│                                  ▲                                          │
│   LEVEL 1  ┌───────────────────────────────────────────────────────────┐   │
│   Unit     │ Fast, cheap, binary assertions. Run on every change.       │   │
│   tests    │ Example: "output compiles", "no hardcoded credentials".    │   │
│            │ Cost: low             Cadence: every commit / CI run       │   │
│            └───────────────────────────────────────────────────────────┘   │
│                                                                             │
│   Build a strong Level 1 foundation before investing in Level 2.           │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

| Level | What it answers | AEM example |
|-------|-----------------|-------------|
| **1. Unit tests** | Did the output violate a rule we can check mechanically? | Generated service has `@Component`, no secrets, correct annotations |
| **2. Human & model eval** | Is the output good for the scenario, including qualities we cannot assert? | Workflow process handles an unclear spec sensibly; HTL is idiomatic |
| **3. A/B testing** | Does the change improve real outcomes? | New agent prompt reduces review rework or deployment failures |

---

## Why This Matters for AEM

AEM projects mix deterministic and subjective quality:

| Artifact | Easy to assert (Level 1) | Needs judgment (Level 2) |
|----------|--------------------------|---------------------------|
| OSGi service | Compiles, annotations, dependencies, no `new` for services | Correct service boundaries, idiomatic DS |
| Workflow process | Implements `WorkflowProcess`, auto-advance metadata | Correct routing and failure behavior |
| Sling Model | `@Model`, adaptable, injection strategy | Clean model design, no business logic in view |
| HTL | Context-aware expressions, no `innerHTML` | Readable markup and correct semantics |
| Dispatcher | Syntax valid, no `/content` caching | Sensible cache rules and invalidation |
| Oak index | Index definition parses, correct property names | Index actually used; no redundant indexes |
| Security scanner | Blocks known XSS/SQLi payloads | Low false positives without missing real threats |
| RAG / docs assistant | Retrieves the right page | Answer is grounded and cites the source |

The deterministic half gives you cheap Level 1 coverage. The subjective half is
where error analysis and judge alignment earn their keep.

---

## How Evals Fit the Rest of the Course

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    EVALS ACROSS THE AGENTIC LIFECYCLE                        │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   BMAD            BEAD              GasTown           TDD                   │
│   ────            ────              ───────           ───                   │
│   Phase 01  ───▶  Eval tasks   ───▶ Agent output ───▶ Assertions            │
│   acceptance      reference         becomes the       become the            │
│   criteria        eval sets         trace             first tests           │
│                                                                             │
│   Phase 05  ◀───  session_log  ◀─── review +     ◀─── RED-GREEN-REFACTOR    │
│   regression      records eval      judge              plus eval pass rate   │
│   gate            results                                               │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

- **BMAD:** acceptance criteria in the PRD become eval scenarios. If a criterion is
  not measurable, rewrite it (see the scenario questions in the course quiz).
- **BEAD:** an eval failure is a task. Record the eval ID, the trace, and the
  critique in `session_log` so the next agent session starts with context.
- **GasTown:** quality gates should include an eval pass rate, not just "tests
  passed". A reviewer agent can run Level 2 checks and emit a binary verdict plus a
  critique.
- **TDD:** unit evals are assertions. TDD gives you the RED-GREEN-REFACTOR loop;
  evals extend the same discipline to open-ended agent output that has no single
  correct answer.

---

## The Mindset

Four rules carry most of the value. They come directly from Hamel and Shreya's
work and appear repeatedly in the lessons:

1. **Look at your data.** You are doing it wrong if you are not reading traces.
   Open coding on real examples beats theorizing about failure modes.
2. **Prefer binary judgments.** Pass/fail is easier to agree on than a 1-5 scale.
   Put the nuance in a written critique, not in the score.
3. **Align automated judges with humans.** LLM-as-judge is useful only if you
   measure its precision and recall against human labels and keep checking.
4. **Keep it simple.** Spreadsheets, a small data viewer, and a few dozen
   assertions outperform a generic dashboard you do not trust.

> "The most successful teams aren't the ones with the most sophisticated tools...
> they're the ones that master the fundamentals of measurement, iteration, and
> learning."
> - Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)

---

## A Note on Rigor

Shreya Shankar's [In Defense of AI Evals](https://www.sh-reya.com/blog/in-defense-ai-evals/)
makes an important point: evals live on a spectrum. You can dial rigor up or down.

You can get away with lighter processes when:

- the task is already well represented in model posttraining (e.g. common Java and
  OSGi coding patterns), or
- your team has deep domain expertise and dogfoods the system continuously.

You cannot skip them when:

- the task is bespoke (your workflow semantics, your Dispatcher rules, your
  security policy), or
- the team is new to the domain, or
- the cost of a silent regression is high (production deployments, security
  scanning, customer-facing content).

The rest of this module teaches the high-rigor version so you can choose how much
to apply.

---

## Key References

These links are the primary sources for this module. Read them; the lessons are a
map, not a replacement.

| Author | Work | Why it matters |
|--------|------|----------------|
| Hamel Husain | [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/) | The three levels; assertions, traces, LLM-as-judge |
| Hamel Husain | [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/) | Error analysis, data viewers, criteria drift, experiment roadmaps |
| Hamel Husain | [Creating a LLM-as-a-Judge That Drives Business Results](https://hamel.dev/blog/posts/llm-judge/) | Binary pass/fail, critiques, judge alignment |
| Shreya Shankar | [In Defense of AI Evals, for Everyone](https://www.sh-reya.com/blog/in-defense-ai-evals/) | Evals as systematic measurement; when to dial rigor up or down |
| Shreya Shankar | [Data Flywheels for LLM Applications](https://www.sh-reya.com/blog/ai-engineering-flywheel/) | Evaluation, monitoring, continual improvement |
| Shankar et al. | [Who Validates the Validators?](https://arxiv.org/abs/2404.12272) | Criteria drift; aligning LLM judges with human preferences |
| Yan, Bischof, Frye, Husain, Liu, Shankar | [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/) | Assertion-based unit tests, intern test, binary annotation |
| Hamel & Shreya | [AI Evals For Engineers & PMs](https://evals.info) | The full course this module is modeled on |

---

## Next Steps

1. Start with [Why Evals](01-why-evals.md).
2. Run the [Error Analysis](02-error-analysis.md) workshop against your own agent
   traces before writing a single assertion.
3. Complete [Lab 31: Build an Eval Set for an AEM Agent](../labs-comprehensive/lab-31-ai-evals/README.md).
