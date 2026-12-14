# Course Syllabus

## Agentic AEM Development Course

---

## Course Overview

**Title:** Agentic Development for AEM - BMAD, BEAD & GasTown  
**Subtitle:** Build production-ready AEM workflows with AI-driven development methodologies  
**Level:** Intermediate to Advanced  
**Duration:** about 33 hours of core content (plus a 4-hour optional evals lab)  
**Prerequisites:** Java basics, AEM fundamentals

---

## Learning Outcomes

After completing this course, you will be able to:

1. **Apply BMAD methodology** to plan and execute AEM projects
2. **Use BEAD** for AI-friendly task tracking
3. **Implement GasTown** for multi-agent orchestration
4. **Build TDD workflows** with JUnit 5
5. **Create secure asset workflows** with antivirus scanning
6. **Implement security scanning** with OWASP patterns
7. **Configure AEM Cloud** deployments
8. **Optimize AEM performance** with Oak indexing
9. **Measure agent quality** with AI evals: error analysis, binary assertions, LLM-as-judge alignment, and data flywheels

---

## Course Structure

### Module 1: Foundations (5 hours)

| Lesson | Duration | Topics |
|--------|----------|--------|
| 1. Introduction | 30 min | Agentic development, course overview |
| 2. Environment Setup | 1 hour | Java, Maven, AEM SDK, IDE |
| 3. PRD Creation | 1 hour | Requirements writing, templates |
| 4. Architecture | 1.5 hours | AEM architecture, OSGi, Sling |
| 5. BMAD Methodology | 1 hour | Phases, use cases |

**Project:** Create PRD for Secure Asset Workflow

### Module 2: Development Setup (5 hours)

| Lesson | Duration | Topics |
|--------|----------|--------|
| 6. BEAD Task Tracking | 1 hour | YAML tasks, AI integration |
| 7. GasTown Orchestration | 1 hour | Multi-agent workflows |
| 8. TDD Fundamentals | 1.5 hours | RED-GREEN-REFACTOR, JUnit 5 |
| 9. TDD Integration | 1 hour | AEM testing patterns |
| 10. Development Workflow | 30 min | Sprint planning, code review |

**Project:** Set up BEAD tasks for your workflow

### Module 3: Core Services (6 hours)

| Lesson | Duration | Topics |
|--------|----------|--------|
| 11. Antivirus Service | 1.5 hours | ClamAV, service design |
| 12. Workflow Service | 1 hour | AEM workflows |
| 13. Security Scanner | 1.5 hours | OWASP, XSS, SQL injection |
| 14. Quarantine Service | 1 hour | Asset handling |
| 15. Notification Service | 1 hour | Email, Slack, SMS |

**Project:** Implement AntivirusScanService with TDD

### Module 4: Testing & Quality (5 hours)

| Lesson | Duration | Topics |
|--------|----------|--------|
| 16. Visual Regression | 1 hour | Playwright, screenshots |
| 17. SonarQube | 1 hour | Code quality, security |
| 18. Goose AI Agent | 1 hour | AI code generation |
| 19. Functional Testing | 1 hour | Automation, regression |
| 20. Performance | 1 hour | Profiling, optimization |

**Project:** Set up CI/CD with quality gates

### Module 5: Advanced AEM (3.5 hours)

| Lesson | Duration | Topics |
|--------|----------|--------|
| 21. AEM Cloud | 1 hour | Cloud Manager, pipelines |
| 22. GraphQL | 1 hour | AEM GraphQL API |
| 23. Dispatcher | 1 hour | Apache, caching |
| 24. Oak Indexing | 30 min | Index definitions |
| 25. Security | 30 min | Snyk, vulnerabilities |

**Project:** Deploy to AEM Cloud

### Module 6: Evaluation & Quality (about 7.75 hours + optional 4-hour lab)

| Lesson | Duration | Topics |
|--------|----------|--------|
| 1. Why Evals | 45 min | Vibe checks vs systematic measurement, three levels of evaluation |
| 2. Error Analysis | 1.5 hours | Trace review, bottom-up taxonomy, criteria drift |
| 3. Unit Evals | 1.5 hours | Binary assertions, scoped tests, synthetic test cases |
| 4. Human & Model Evals | 1.5 hours | Traces, LLM-as-judge, alignment, precision/recall |
| 5. The Data Flywheel | 1 hour | Evaluation, monitoring, continual improvement, A/B |
| 6. Evals for Agentic AEM | 1.5 hours | AEM eval sets, execution checks, CI wiring |

**Project:** Build and run an eval set for an AEM agent (Lab 31)

> This module is based on the methods of Hamel Husain and Shreya Shankar. See
> [`course/11-ai-evals/`](../course/11-ai-evals/README.md) for the material and
> primary references.

---

## Prerequisites

### Must Have
- Java 17+ knowledge
- Basic understanding of AEM concepts
- Computer with 16GB RAM (for AEM)

### Nice to Have
- AEM development experience
- Maven experience
- Docker knowledge

---

## Assessment Methods

| Type | Weight | Description |
|------|--------|-------------|
| Code Reviews | 20% | Peer review of implementations |
| Quizzes | 20% | End-of-module questions |
| Projects | 40% | 5 major implementations |
| Final Project | 20% | Complete Secure Asset Workflow |

> The evaluation module adds its own rubric: students are graded on error analysis,
> Level 1 assertions, runner correctness, judge alignment, and CI wiring. See
> [Lab 31](../course/labs-comprehensive/lab-31-ai-evals/README.md).

---

## Technical Requirements

- Java 17+
- Maven 3.8+
- Docker Desktop
- IDE (VS Code recommended)
- AEM SDK (optional for exercises)

---

## Certificate

Upon completion, students will receive a certificate of completion.

---

## Instructor Bio

[Your Name] - AEM Architect with X years of experience  
[Your credentials, companies worked at, etc.]

---

## FAQ

**Q: Do I need an AEM license?**  
A: No, the prototype uses mock services. For full AEM development, you'll need access to AEM SDK or AEM Cloud.

**Q: How long does it take?**  
A: At 2 hours/week = 12.5 weeks (3 months). At 5 hours/week = 5 weeks.

**Q: Is this for beginners?**  
A: Intermediate. You should know Java and have basic AEM knowledge.

**Q: Can I use this for work?**  
A: Yes, the code is MIT licensed.
