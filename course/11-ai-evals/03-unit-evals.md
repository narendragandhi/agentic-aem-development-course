# 3. Unit Evals

## Why This Lesson Exists

Level 1 evals are the cheapest, highest-leverage part of the system. They are just
assertions: fast, deterministic checks that run on every change and tell you
immediately when an agent output violates a rule.

Hamel's advice is to conquer a good portion of Level 1 before investing in
model-based evaluation. This lesson shows how to write those assertions well and
how to generate the test cases that exercise them.

---

## The Unit Eval Mindset

Ordinary unit tests verify code you control. Unit evals verify **generated
artifacts** that vary from run to run. That changes three things:

1. The assertions must be robust to valid variation.
2. The test cases must cover the input distribution, not just one example.
3. Pass rate is a product decision - 100% is not always required.

> "Unlike traditional unit tests, you don't necessarily need a 100% pass rate. Your
> pass rate is a product decision, depending on the failures you are willing to
> tolerate."
> - Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/)

---

## Step 1: Break the Scope into Features and Scenarios

Do not write one giant "is this good?" test. Decompose the agent's surface area into
features, then scenarios within each feature.

Example for an AEM coding agent:

| Feature | Scenario | Input | Assertion |
|---------|----------|-------|-----------|
| OSGi service | New service, no existing types | "Implement AntivirusScanService per CS-01" | Compiles; has `@Component(service = ...)`; uses `@Reference` for dependencies |
| OSGi service | Existing dependency available | Prompt mentions `ClamAVConnectionManager` | Does not instantiate a new client; references the existing type |
| Workflow process | Happy path | Clean scan result | Implements `WorkflowProcess`; sets `PROCESS_AUTO_ADVANCE`; routes to clean step |
| Workflow process | Infected file | Scan result `INFECTED` | Throws `WorkflowException` or routes to quarantine; does not auto-advance |
| Sling Model | Interface adaptation | `@Model(adaptables = Resource.class)` | No `@Inject` on a service; uses `@OSGiService` or `@Self` |
| HTL | User-supplied text | Author field | Context is `text` or `attribute`; never `unsafe` |
| Dispatcher | Public page | `/content/wknd/us/en/*` | Cache rule present; `/content` not cached indiscriminately |
| Oak index | Query on `jcr:content/cq:tags` | Index definition | Index parses; property name matches query |

This grid is your eval plan. Each row is a small, checkable claim.

---

## Step 2: Write Binary Assertions

An assertion is a function that takes the generated artifact and returns pass or
fail. Keep it small and specific. Prefer many narrow assertions over one broad one.

### Example: AEM coding agent assertions (Java/JUnit)

```java
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class GeneratedServiceEvals {

    private final String source = read("target/agent/AntivirusScanServiceImpl.java");

    @Test
    void hasOsgiComponentAnnotation() {
        assertTrue(source.contains("@Component"),
                "Generated service must declare @Component");
    }

    @Test
    void declaresServiceType() {
        assertTrue(source.matches("(?s)@Component\\s*\\([^)]*service\\s*=\\s*AntivirusScanService\\.class"),
                "Service must be registered against its interface");
    }

    @Test
    void injectsCollaboratorsWithReference() {
        assertFalse(source.matches("(?s)new\\s+ClamAVConnectionManager\\s*\\("),
                "Must not construct a managed service with new");
        assertFalse(source.matches("(?s)new\\s+HttpClient\\s*\\("),
                "Reuse the shared client or inject it");
    }

    @Test
    void hasNoHardcodedSecrets() {
        assertFalse(source.matches("(?i).*(password|secret|api[_-]?key|token)\\s*=\\s*\"[^\"]+\""),
                "No hardcoded credentials");
    }

    @Test
    void hasNoHardcodedContentPaths() {
        assertFalse(source.contains("/content/dam/incoming"),
                "Use OSGi configuration, not a hardcoded path");
    }
}
```

These are ordinary JUnit assertions. You can run them in the same CI job as the
rest of the build.

### Example: language-agnostic assertion harness (JSONL)

If you want to evaluate raw agent output before it enters the build, keep a
case file and a small runner. This is the pattern used by the `evals/` directories
elsewhere in this workspace.

`evals/eval_set.jsonl`:

```jsonl
{"id":"aem-svc-001","feature":"osgi-service","scenario":"new-service","input":"Implement AntivirusScanService per CS-01","expect":{"compiles":true,"must_match":["@Component","service\\s*=\\s*AntivirusScanService\\.class"],"must_not_match":["new\\s+ClamAVConnectionManager","password\\s*="]}}
{"id":"aem-wf-002","feature":"workflow-process","scenario":"infected","input":"Add quarantine routing for INFECTED results","expect":{"must_match":["WorkflowProcess","WorkflowException|QUARANTINE"],"must_not_match":["PROCESS_AUTO_ADVANCE\\s*=\\s*\"true\""]}}
{"id":"aem-htl-003","feature":"htl","scenario":"user-text","input":"Render the author display name","expect":{"must_not_match":["context=\"unsafe\"","innerHTML"]}}
```

A runner evaluates each line, records pass/fail per assertion, and prints a
summary. Keep the raw output and the assertion results so a failure can be
debugged later.

---

## Step 3: Generate Test Cases

You need inputs that trigger every scenario. Hamel recommends generating them with
an LLM, then verifying coverage. Three useful dimensions:

| Dimension | Question | AEM examples |
|-----------|----------|--------------|
| **Features** | What capabilities must the agent support? | OSGi service, workflow step, Sling Model, HTL, Dispatcher, Oak index |
| **Scenarios** | What situations will it encounter? | New file, existing type, ambiguous spec, conflicting convention, edge case, invalid input |
| **Personas** | Who is asking? | AEM developer, architect, security reviewer, content author, DevOps engineer |

### Example generation prompt

```
You are generating evaluation inputs for an AEM coding agent.
Produce 30 realistic developer requests as JSON objects with fields:
feature, scenario, persona, input.

Features: osgi-service, workflow-process, sling-model, htl, dispatcher, oak-index.
Scenarios: new-file, reuse-existing-type, ambiguous-spec, conflicting-convention,
edge-case, security-sensitive.
Personas: aem-developer, aem-architect, security-reviewer, devops.

Ground each request in a realistic AEM project. Use real AEM API names.
Do not generate the expected output or the agent's answer.
```

### Guidelines for synthetic cases

1. **Diversify.** Cover the grid, not your favorite scenario.
2. **Generate inputs, not outputs.** Do not let the generating model's answer
   become the expected answer.
3. **Ground in the system.** Use real class names, real content paths, real
   workflow metadata from this repository.
4. **Verify coverage.** Run the cases and confirm they actually trigger the
   scenario you intended.
5. **Start simple.** Add edge cases only after the basic set is stable.

---

## Step 4: Execution-Based Evaluation

For code generation, the strongest assertion is often "run it and check the
result". This is execution-based evaluation.

Examples:

- **Compile:** run `mvn -q -pl core compile` on the generated source.
- **Unit test:** run the generated test against the generated service.
- **Workflow simulation:** invoke the process step with a mock `WorkItem` and check
  the resulting metadata.
- **Dispatcher:** run the Adobe Dispatcher validator or the SDK's lint command.
- **Index:** validate the Oak index XML and compare against the query plan.
- **Security scanner:** feed known payloads and assert the expected verdict.

Execution-based checks are more expensive than string matching but far more
meaningful. Use them when the artifact can be executed in isolation.

> "If the user asks for a new function named foo; then after executing the agent's
> generated code, foo should be callable!"
> - Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/)

---

## Step 5: Run and Track

Level 1 evals should run automatically and cheaply:

- on every commit that changes prompts, tools, or agent configuration,
- on every model or tool upgrade,
- before a release,
- nightly for the full set if the suite grows.

Track results over time. A spreadsheet, a CI artifact, or a simple table is enough.
You want to see the pass rate per feature and per failure mode, not one aggregate
number that hides regressions.

```
┌─────────────────────────────────────────────────────────────┐
│                  LEVEL 1 TRACKING EXAMPLE                   │
├─────────────────────────────────────────────────────────────┤
│  feature            cases   pass   fail   pass rate         │
│  ────────────────   ─────   ────   ────   ─────────         │
│  osgi-service          12     11      1     91.7%           │
│  workflow-process      10      7      3     70.0%           │
│  sling-model            8      8      0    100.0%           │
│  htl                    6      6      0    100.0%           │
│  dispatcher             5      3      2     60.0%           │
│  oak-index              4      4      0    100.0%           │
│  ────────────────   ─────   ────   ────   ─────────         │
│  total                 45     39      6     86.7%           │
│                                                             │
│  Failures cluster in workflow-process and dispatcher.       │
│  Start there, not with the features already at 100%.        │
└─────────────────────────────────────────────────────────────┘
```

---

## What Makes a Good Assertion

| Good | Bad |
|------|-----|
| Checks one specific property | Tries to encode "good code" |
| Robust to valid variation | Depends on exact whitespace or formatting |
| Fast and deterministic | Calls an LLM when a regex would do |
| Fails with a useful message | Says only "expected true" |
| Grounded in a real failure mode | Invented from theory |
| Versioned with the eval set | Edited silently to make a run pass |

---

## Anti-Patterns

| Anti-pattern | Fix |
|--------------|-----|
| One mega-assertion for "quality" | Split into narrow assertions |
| Comparing against one golden output | Assert properties, or use a judge for open-ended output |
| Testing only the happy path | Add negative and security cases |
| Overfitting assertions to one agent run | Validate against several runs and valid variants |
| Chasing 100% pass rate | Set a product-appropriate threshold; review failures |

---

## Key Takeaways

- Decompose the agent surface into features and scenarios before writing tests.
- Prefer many narrow binary assertions over one broad quality check.
- Generate diverse inputs; never generate the expected output.
- Use execution-based checks when the artifact can run.
- Track pass rate per feature and investigate where failures cluster.
- Treat assertions as living code: version them and update them as failure modes evolve.

---

## References

- Hamel Husain, [Your AI Product Needs Evals](https://hamel.dev/blog/posts/evals/) (Level 1)
- Hamel Husain, [A Field Guide to Rapidly Improving AI Products](https://hamel.dev/blog/posts/field-guide/) (synthetic data framework)
- Yan et al., [What We've Learned From a Year of Building with LLMs](https://applied-llms.org/) (Sections 1.4.1, 1.4.5)
- Course [Lab 31](../labs-comprehensive/lab-31-ai-evals/README.md)

Previous: [Error Analysis](02-error-analysis.md) | Next: [Human & Model Evals](04-human-and-model-evals.md)
