# 1. Why Evals

## Why This Lesson Exists

Every agentic demo works. The prompt looks good, the generated service compiles,
the reviewer skims the diff and says "nice". Then the prompt changes, the model is
upgraded, a new edge case appears, and nobody can say whether the system got better
or worse.

This is the core failure mode Hamel Husain describes: teams spend their time on
architecture, frameworks, and prompt tweaks, but cannot measure whether any of it
works. The fix is not a better model or a fancier framework. It is a **system for
measuring quality**.

---

## Vibe Checks Are Necessary but Not Sufficient

A vibe check is reading a few outputs and deciding they feel fine. It is useful for
the first hour of a project. It fails for three reasons:

1. **It does not scale.** You cannot eyeball every agent run across a course, a
   repo, and a team.
2. **It is not comparable.** "This looks better" cannot tell you whether a prompt
   change improved 60% or 61% of cases.
3. **It hides regressions.** Address one failure mode and another emerges. Without
   a fixed set of cases, you will not notice.

> "To know whether your AI product is working, you need a way to measure success
> beyond vibe checks (which are useful, but not enough)."
> - Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/)

---

## What Evals Actually Are

Hamel and Shreya define evals as **the systematic measurement of application
quality**. Unpack that definition:

- **Systematic:** the same cases, run the same way, tracked over time.
- **Measurement:** observations that produce a number, a label, or a comparison -
  not an anecdote.
- **Application quality:** quality for *your* task and *your* users, not a public
  benchmark.

Evals are not:

- a single "quality score" for an LLM,
- a generic leaderboard,
- a replacement for human judgment,
- a one-time launch checklist.

Evals are a **practice**. You build a small system, run it continuously, and update
it as you learn.

---

## The Three Levels

Hamel's three-level model is the most useful mental model for deciding what to
build and when.

### Level 1: Unit Tests (Assertions)

Cheap, fast, deterministic checks that run on every change. They are ordinary
assertions with LLM-era inputs and outputs.

Examples in an AEM context:

- the generated Java file compiles,
- the class has `@Component(service = ...)`,
- the service dependency uses `@Reference`, not `new`,
- no password, token, or API key appears in the diff,
- a workflow step implements `WorkflowProcess`,
- an HTL file does not use `context='unsafe'`,
- the Dispatcher config does not cache `/content`.

Level 1 evals are the foundation. Build a solid set before moving on. They run in
CI and give you fast feedback while iterating.

### Level 2: Human & Model Eval

Some quality dimensions cannot be asserted mechanically. Is the service boundary
sensible? Does the workflow handle an ambiguous spec correctly? Is the
documentation actually useful?

Level 2 has two parts:

1. **Human review of traces.** Look at real inputs, the agent's reasoning and tool
   calls, and the final output. Label each trace good/bad with a written critique.
2. **LLM-as-judge.** Use a strong model to grade output at scale. It is only
   trustworthy after you align it with human labels.

This level is more expensive than Level 1, so it runs on a cadence (for example,
weekly) rather than every commit.

### Level 3: A/B Testing

Real users, real outcomes. Did the new prompt reduce rework? Did the new reviewer
agent reduce escaped defects? Did the new workflow routing improve approval time?

A/B tests are the most expensive and the slowest. Run them after significant
changes, once you have a product mature enough to test.

---

## The Cost/Cadence Trade-off

| Level | Cost | Latency | Cadence | Typical artifact |
|-------|------|---------|---------|------------------|
| 1 | Low | Seconds/minutes | Every commit | JUnit assertion, script, CI check |
| 2 | Medium | Minutes/hours | Weekly or per release | Trace review sheet, judge run, critique |
| 3 | High | Days/weeks | Major changes | Experiment with real users |

The mistake is jumping straight to Level 3 (or to a vendor dashboard) while
skipping the cheap, high-leverage Level 1 work.

---

## When You Can Dial Rigor Down

Shreya Shankar's [In Defense of AI Evals](https://www.sh-reya.com/blog/in-defense-ai-evals/)
argues that evals are a spectrum. Two situations justify a lighter process:

1. **The task is well represented in model training.** Common Java, OSGi, and
   Sling patterns are heavily represented. A coding agent may already be good at
   them, and the model provider has effectively done a large part of the evals.
2. **The team has deep domain expertise and dogfoods continuously.** If you can
   read outputs, reason precisely about what is wrong, and iterate quickly, you can
   steer by feel - as long as you are genuinely religious about doing it.

Dial rigor up when the task is bespoke or the cost of silent failure is high. In
this course, bespoke means your workflow semantics, your Dispatcher policy, your
security rules, and your content model. That is exactly where evals pay off.

---

## The Agentic AEM Case

Agentic development adds a new wrinkle: the thing being evaluated is not only the
final artifact, but the **process** that produced it.

You can evaluate:

| Object | Example question | Level |
|--------|------------------|-------|
| Final artifact | Does the generated service compile and behave? | 1 + 2 |
| Agent trajectory | Did it read the right files and use the right tools? | 2 |
| Process outcome | Did the task pass review without rework? | 2 + 3 |
| Workflow outcome | Did the deployment succeed and stay healthy? | 3 |

This is why the module treats **traces** as first-class data. The final diff can
look fine while the agent guessed, skipped context, or violated a constraint along
the way. Traces show you both.

---

## The Flywheel

Evals are not a gate at the end. They are the center of a loop:

```
      ┌─────────────────────────────────────────────────────┐
      │                                                     │
      ▼                                                     │
 ┌─────────┐      ┌────────────┐      ┌───────────────┐    │
 │ Measure │─────▶│   Debug    │─────▶│    Change     │────┘
 │ (evals) │      │  (traces)  │      │ (prompt/code) │
 └─────────┘      └────────────┘      └───────────────┘
      │                                                     
      └─── feedback that tells you which change worked ─────
```

Without the measure step, the loop is just "change things and hope". With it, every
iteration produces evidence.

---

## Exercise: Your Current Process

Before moving on, answer these in a notebook or `evals/NOTES.md`:

1. What are the three most important outputs your agent produces in this course?
2. How do you currently decide whether an output is good? (Be honest: "I read it"
   is a valid answer.)
3. Which of those decisions could be made with a binary assertion?
4. Which decisions require a human or a judge?
5. Where would a regression go unnoticed today?

Keep the answers. You will use them in the error-analysis lesson and the lab.

---

## Key Takeaways

- Evals are systematic measurement, not a score or a dashboard.
- Start with cheap Level 1 assertions; earn the right to use Level 2; reserve Level 3
  for significant changes.
- Vibe checks are a starting point, not a strategy.
- Rigor is a dial. Raise it for bespoke, high-risk tasks and lower it only when you
  have real expertise and continuous dogfooding.
- In agentic development, evaluate the artifact **and** the trajectory.

---

## References

- Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/)
- Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)
- Shreya Shankar, [In Defense of AI Evals, for Everyone](https://www.sh-reya.com/blog/in-defense-ai-evals/)
- Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/) (Section 1.4)

Next: [Error Analysis](02-error-analysis.md)
