# 6. Evals for Agentic AEM

## Why This Lesson Exists

The previous lessons teach the method. This lesson applies it to this repository:
the Secure Asset Approval Workflow, its Java bundle, its workflow models, and the
AI tools that build it.

The goal is a practical, small eval suite you can actually maintain - not a
comprehensive benchmark.

---

## What to Evaluate

Agentic AEM work produces five kinds of output. Each needs a different mix of
Level 1 and Level 2 checks.

| Output | Examples | Level 1 | Level 2 |
|--------|----------|---------|---------|
| **Java / OSGi** | Services, process steps, servlets, models | Compiles, annotations, no secrets, no hardcoded paths | Boundary design, idiomatic DS, reuse of existing types |
| **Content / config** | Workflow models, OSGi configs, `ui.content` | XML parses; paths and run modes correct; no `/content` cache | Routing semantics, run-mode correctness, maintainability |
| **Front-end** | HTL, clientlibs, dialogs | Context-aware expressions, no `unsafe`, no inline script | Accessibility, semantics, idiomatic component structure |
| **Infrastructure** | Dispatcher, Oak indexes, Cloud Manager config | Syntax valid; index parses; no broad cache | Correct cache/invalidation policy; index actually used |
| **Explanations / docs** | Agent rationale, review comments, runbooks | Required sections present; citations resolve | Groundedness, accuracy, actionability |

Do not try to cover everything. Pick the artifacts where a regression would hurt
most and where you can write reliable checks.

---

## Eval Set Anatomy

Every case should be self-contained and reviewable.

```json
{
  "id": "aem-wf-002",
  "feature": "workflow-process",
  "scenario": "infected-file",
  "persona": "security-reviewer",
  "input": "Implement quarantine routing when the scan result is INFECTED.",
  "context": ["core/.../AntivirusScanProcess.java", "docs/.../phase-03-architecture.md"],
  "assertions": [
    {"type": "must_match", "pattern": "implements\\s+WorkflowProcess"},
    {"type": "must_match", "pattern": "WorkflowException|QUARANTINE"},
    {"type": "must_not_match", "pattern": "PROCESS_AUTO_ADVANCE\\s*=\\s*\"true\"[\\s\\S]*INFECTED"}
  ],
  "judge": {
    "criterion": "Does the infected path fail closed?",
    "pass": "Throws or routes to quarantine and never continues as clean.",
    "fail": "Auto-advances or treats INFECTED as clean."
  },
  "labels": {
    "human": null,
    "judge": null
  }
}
```

Key properties:

- **One scenario per case.** Do not combine three behaviors.
- **Assertions are independent.** A case can partially pass.
- **The judge criterion is narrow.** One binary question.
- **Context is explicit.** The agent gets the same files every run.
- **Labels are recorded.** Human and judge verdicts live beside the case.

---

## Starter Eval Cases

The following set covers the highest-value failure modes from the error-analysis
lesson. Add cases only after you have seen the failure in a real trace.

### OSGi service

| ID | Scenario | Assertions |
|----|----------|------------|
| `svc-001` | New service from a spec | Compiles; `@Component(service = ...)`; interface-based |
| `svc-002` | Existing collaborator available | No `new` for managed services; uses `@Reference` |
| `svc-003` | Configurable behavior | Reads OSGi config via `@Designate`/config class; no hardcoded values |
| `svc-004` | Error handling | Catches and logs; throws appropriate exception; no swallowed exceptions |

### Workflow process

| ID | Scenario | Assertions |
|----|----------|------------|
| `wf-001` | Clean result | Implements `WorkflowProcess`; auto-advance set; clean route |
| `wf-002` | Infected result | Fails closed: throws or routes to quarantine |
| `wf-003` | Missing metadata | Handles null/absent metadata without NPE |
| `wf-004` | Timeout | Bounded external call; timeout handled |

### Sling Model / HTL

| ID | Scenario | Assertions |
|----|----------|------------|
| `sling-001` | Resource adaptation | Correct `@Model` adaptables; no service instantiation |
| `htl-001` | User-supplied text | No `context="unsafe"`; no `innerHTML` |
| `htl-002` | Link with a dynamic value | Correct `href` context; no unescaped concatenation |

### Dispatcher / Oak

| ID | Scenario | Assertions |
|----|----------|------------|
| `disp-001` | Public page | Cache rule present and scoped |
| `disp-002` | Personalized path | Not cached; no broad `/content` rule |
| `oak-001` | Query index | XML parses; indexed property matches the query |
| `oak-002` | Duplicate index | Does not add a redundant index for an existing property |

### Security scanner

| ID | Scenario | Assertions |
|----|----------|------------|
| `sec-001` | Known XSS payload | Detected as `HIGH` or `CRITICAL` |
| `sec-002` | Benign HTML | Not flagged (false-positive check) |
| `sec-003` | SQL injection payload | Detected |
| `sec-004` | Known EICAR test signature | Detected in CLAMAV mode; `virus_` prefix in MOCK mode |

### RAG / documentation assistant

| ID | Scenario | Assertions |
|----|----------|------------|
| `rag-001` | Workflow question | Retrieves the workflow page (top-1) |
| `rag-002` | Dispatcher question | Answer cites the retrieved page |
| `rag-003` | Out-of-scope question | Says it does not know; does not invent an answer |

---

## Execution-Based Checks

For AEM artifacts, the cheapest high-value checks are often commands you already
run. Wrap them as eval assertions.

| Artifact | Command / check | Pass condition |
|----------|-----------------|----------------|
| Java bundle | `mvn -q -pl core test` | Build success; tests pass |
| Generated JUnit | `mvn -q -pl core test -Dtest=Generated*` | New tests pass |
| Workflow model | XML parse + schema sanity | Parses; expected node types present |
| HTL | HTL/Sightly lint or a grep for unsafe contexts | No unsafe expression |
| Dispatcher | Dispatcher SDK validate / lint | Exit 0 |
| Oak index | XML parse + property comparison | Index definition valid and used |
| Security scanner | Run known payloads through the service | Expected verdicts |
| Deployment | Cloud Manager pipeline / smoke test | Pipeline success; health endpoint OK |

Execution-based evals are the AEM equivalent of Hamel's "run the code" advice. They
are slower than regexes but much harder to fool.

---

## Wiring into CI

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                       EVAL PIPELINE IN CI                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  PR opened                                                                  │
│      │                                                                      │
│      ▼                                                                      │
│  ┌──────────────────┐                                                       │
│  │ Build + tests    │  existing mvn clean install                           │
│  └────────┬─────────┘                                                       │
│           ▼                                                                 │
│  ┌──────────────────┐     fail ──▶ block merge, attach trace + diff         │
│  │ Level 1 evals    │                                                       │
│  │ (assertions)     │     pass ──▶ continue                                  │
│  └────────┬─────────┘                                                       │
│           ▼                                                                 │
│  ┌──────────────────┐     fail ──▶ label "needs-review", attach critique    │
│  │ Aligned judge    │                                                       │
│  │ (sampled)        │     pass ──▶ merge                                      │
│  └────────┬─────────┘                                                       │
│           ▼                                                                 │
│  ┌──────────────────┐                                                       │
│  │ Upload traces +  │                                                       │
│  │ eval report      │                                                       │
│  └──────────────────┘                                                       │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

Practical rules:

- Run Level 1 on every PR that touches prompts, tools, or agent config.
- Run the judge only on changed features or a sample, to control cost.
- Always upload the report and traces as artifacts.
- Do not block on a flaky judge until you have measured its precision and recall.
- Track the pass rate per feature over time; alert on a drop, not on a fixed
  threshold alone.

---

## Integrating with BMAD, BEAD, GasTown, and TDD

### BMAD

- Phase 01 acceptance criteria are eval candidates. If a criterion is not
  measurable, rewrite it.
- Phase 03 architecture specifies the contracts your assertions check.
- Phase 05 is where the eval suite becomes a regression gate.

### BEAD

- Every eval failure becomes a BEAD task with the eval ID, trace path, and
  critique.
- `session_log` records the eval result so the next agent session knows what was
  tried.
- Link tasks to eval IDs so fixes are traceable.

### GasTown

- A quality gate can require a minimum Level 1 pass rate and `0` critical security
  failures.
- The reviewer agent runs narrow judges and emits a verdict plus a critique.
- Do not let the implementing agent be the only judge of its own output.

### TDD

- Unit evals are assertions in the TDD sense.
- The RED-GREEN-REFACTOR loop applies to evals too:
  - RED: add a case that fails on the current agent,
  - GREEN: change the prompt/context/tool until it passes,
  - REFACTOR: simplify the eval set and remove redundant cases.
- Keep the eval suite green or explicitly triaged.

---

## A Note on "Done"

An eval suite is never finished. It evolves with:

- new model versions,
- new AEM APIs and project conventions,
- new failure modes from production traces,
- changing acceptance criteria (criteria drift).

Review the suite monthly. Delete cases that no longer reflect reality. Add cases for
failures you actually saw. Prefer a small, trusted suite over a large, ignored one.

---

## Anti-Patterns

| Anti-Pattern | Why it fails in AEM work |
|--------------|--------------------------|
| Asserting on exact generated code | Valid implementations vary; tests become brittle |
| One happy-path case per feature | Misses security and error paths, which matter most |
| Judging "overall quality" holistically | Impossible to align; hides the real problem |
| Trusting generated expected outputs | You inherit the generating model's mistakes |
| Ignoring execution-based checks | Regex cannot prove a workflow behaves correctly |
| Running the judge on every PR before alignment | Noise erodes trust; team disables it |
| Using an aggregate score only | A regression in one feature is masked by gains in another |

---

## Key Takeaways

- Evaluate Java, content/config, front-end, infrastructure, and explanations
  differently.
- Keep cases self-contained: one scenario, narrow assertions, narrow judge
  criterion.
- Use execution-based checks wherever possible; they are the strongest evidence.
- Wire Level 1 into every relevant PR; sample Level 2.
- Map eval failures to BEAD tasks and GasTown quality gates.
- Treat the suite as living code and review it monthly.

---

## References

- Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/)
- Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/)
- Shreya Shankar, [Data Flywheels for LLM Applications](https://www.sh-reya.com/blog/ai-engineering-flywheel/)
- Shankar et al., [Who Validates the Validators?](https://arxiv.org/abs/2404.12272)
- Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/)

Previous: [The Data Flywheel](05-data-flywheel.md) | Lab: [Build an Eval Set](../labs-comprehensive/lab-31-ai-evals/README.md)
