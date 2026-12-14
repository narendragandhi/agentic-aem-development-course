# Agentic AEM Development Course

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Build](https://github.com/narendragandhi/agentic-aem-development-course/actions/workflows/build.yml/badge.svg)](https://github.com/narendragandhi/agentic-aem-development-course/actions/workflows/build.yml)
[![AEM Version](https://img.shields.io/badge/AEM-Cloud%20Service-blue)](https://experienceleague.adobe.com/docs/experience-manager-cloud-service.html)
[![Java](https://img.shields.io/badge/Java-17%2B-orange)](https://www.java.com/)

A comprehensive course on **Agentic Development for AEM** using **BMAD**, **BEAD**, and **GasTown** methodologies. The hands-on case study is a **Secure Asset Approval Workflow** that builds, deploys and runs on a real AEM instance - see [Verified on](#verified-on) for exactly what has been checked and what has not.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│              AGENTIC AEM DEVELOPMENT COURSE                                 │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   📚 Learn Three AI-First Development Methodologies:                       │
│                                                                             │
│   ┌─────────────┐    ┌─────────────┐    ┌─────────────┐                    │
│   │    BMAD     │    │    BEAD     │    │   GasTown   │                    │
│   │  ─────────  │    │  ─────────  │    │  ─────────  │                    │
│   │  Business   │    │  AI-Ready   │    │   Multi-    │                    │
│   │  Driven     │    │   Task      │    │   Agent     │                    │
│   │  Phases     │    │  Tracking   │    │  Orchestr.  │                    │
│   └─────────────┘    └─────────────┘    └─────────────┘                    │
│                                                                             │
│   🔧 Build a Deployable Case Study:                                        │
│      Secure Asset Approval Workflow with Antivirus Scanning                │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Course Structure

```
agentic-aem-development-course/
├── course/                              # Educational Materials
│   ├── 00-course-overview/              # Introduction & prerequisites
│   ├── 01-prd/                          # Product Requirements Document
│   ├── 02-bmad-phases/                  # BMAD methodology phases
│   ├── 02-domain-models/                # Domain model documentation
│   ├── 03-architecture/                 # Architecture documentation
│   ├── 03-bead-tasks/                   # BEAD task tracking system
│   ├── 04-gastown-orchestration/        # GasTown agent orchestration
│   ├── 05-ai-tools-setup/               # AI tools configuration
│   ├── 06-instructor-guide/             # Facilitation guide
│   ├── 07-slides/                       # Presentation materials
│   ├── 08-assessments/                  # Knowledge quizzes
│   ├── 09-video-scripts/                # Video content scripts
│   ├── 10-tdd-integration/              # TDD integration guide
│   ├── 11-ai-evals/                     # AI evals: error analysis, assertions, judges
│   ├── assets/                          # Course assets
│   ├── labs/                            # Hands-on labs
│   └── labs-comprehensive/              # Comprehensive lab exercises
│
├── core/                                # Java OSGi Bundle (42 source files)
├── ui.apps/                             # Application package
├── ui.content/                          # Content & workflows
├── all/                                 # Container package
├── prototype/                           # GasTown prototype with agents
├── docker/                              # ClamAV Docker configuration
├── docs/                                # Production patterns & diagrams
├── settings.xml.template                # Maven credentials template
└── .cloudmanager/                       # CI/CD configuration
```

## What You'll Learn

| Methodology | Focus | Outcome |
|-------------|-------|---------|
| **BMAD** | Business-driven development phases | Structured project lifecycle |
| **BEAD** | Issue/task tracking with YAML | AI-friendly task management |
| **GasTown** | Multi-agent orchestration | Coordinated AI development |
| **AI Evals** | Systematic quality measurement | Trustworthy, measurable agent output |

## Case Study Features

| Feature | Description |
|---------|-------------|
| **Antivirus Scanning** | ClamAV integration with MOCK mode for development |
| **Circuit Breaker** | ClamAVConnectionManager with retry + circuit breaker pattern |
| **Health Monitoring** | REST endpoints for load balancer integration |
| **Security Scanner** | XSS, SSRF, XXE, Path Traversal detection |
| **Multi-Channel Notifications** | Email, Slack, and AEM Inbox support |
| **Environment Configs** | Separate OSGi configs for author/stage/prod |
| **Auth-Protected Servlets** | Annotations and comments endpoints require authentication |
| **XSS Protection** | HTML escaping in all notification templates |
| **233 Unit Tests** | Comprehensive test coverage across all components |

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        AEM WORKFLOW ARCHITECTURE                            │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐                  │
│  │   Workflow   │───▶│   Workflow   │───▶│   Workflow   │                  │
│  │   Launcher   │    │    Model     │    │   Instance   │                  │
│  └──────────────┘    └──────────────┘    └──────────────┘                  │
│         │                   │                   │                          │
│         ▼                   ▼                   ▼                          │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐                  │
│  │   Content    │    │   Process    │    │   Payload    │                  │
│  │   Events     │    │    Steps     │    │   Handler    │                  │
│  └──────────────┘    └──────────────┘    └──────────────┘                  │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Featured Workflows

### 1. Content Approval Workflow
Multi-stage approval process for content publishing.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                     CONTENT APPROVAL WORKFLOW                               │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌─────────┐     ┌─────────────┐     ┌─────────────┐     ┌──────────┐    │
│   │  START  │────▶│   Author    │────▶│   Review    │────▶│ Approval │    │
│   │         │     │  Submits    │     │   Stage     │     │  Stage   │    │
│   └─────────┘     └─────────────┘     └──────┬──────┘     └────┬─────┘    │
│                                              │                  │          │
│                         ┌────────────────────┘                  │          │
│                         ▼                                       ▼          │
│                   ┌───────────┐                          ┌───────────┐    │
│                   │  REJECT   │                          │  APPROVE  │    │
│                   │  ──────   │                          │  ───────  │    │
│                   │ Send Back │                          │  Publish  │    │
│                   │ to Author │                          │  Content  │    │
│                   └───────────┘                          └───────────┘    │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2. Asset Processing Workflow
Automated asset processing with metadata enrichment and rendition generation.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                      ASSET PROCESSING WORKFLOW                              │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌─────────┐                                                               │
│   │  Asset  │                                                               │
│   │ Upload  │                                                               │
│   └────┬────┘                                                               │
│        │                                                                    │
│        ▼                                                                    │
│   ┌─────────────────────────────────────────────────────────────────┐      │
│   │                    PARALLEL PROCESSING                          │      │
│   │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │      │
│   │  │  Extract    │  │  Generate   │  │   Apply     │             │      │
│   │  │  Metadata   │  │ Renditions  │  │ Watermark   │             │      │
│   │  └─────────────┘  └─────────────┘  └─────────────┘             │      │
│   └─────────────────────────────────────────────────────────────────┘      │
│        │                                                                    │
│        ▼                                                                    │
│   ┌──────────────┐     ┌──────────────┐     ┌──────────────┐              │
│   │   Smart Tag  │────▶│   Sync to    │────▶│   Notify     │              │
│   │   Analysis   │     │    XMP       │     │   Owners     │              │
│   └──────────────┘     └──────────────┘     └──────────────┘              │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 3. Multi-Level Approval Workflow
Enterprise approval workflow with escalation and delegation.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                   MULTI-LEVEL APPROVAL WORKFLOW                             │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│                           ┌─────────────┐                                   │
│                           │    START    │                                   │
│                           └──────┬──────┘                                   │
│                                  │                                          │
│                                  ▼                                          │
│   ┌──────────────────────────────────────────────────────────────────┐     │
│   │                      LEVEL 1: TEAM LEAD                          │     │
│   │   ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐     │     │
│   │   │ Assign  │───▶│ Review  │───▶│Decision │───▶│Escalate?│     │     │
│   │   │  Task   │    │ Content │    │         │    │         │     │     │
│   │   └─────────┘    └─────────┘    └────┬────┘    └────┬────┘     │     │
│   └──────────────────────────────────────┼──────────────┼──────────┘     │
│                         ┌────────────────┘              │                │
│                         ▼                               ▼                │
│   ┌──────────────────────────────────────────────────────────────────┐   │
│   │                    LEVEL 2: MANAGER                              │   │
│   │   ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐     │   │
│   │   │ Review  │───▶│Validate │───▶│ Approve │───▶│Delegate?│     │   │
│   │   │ Changes │    │ Policy  │    │         │    │         │     │   │
│   │   └─────────┘    └─────────┘    └────┬────┘    └────┬────┘     │   │
│   └──────────────────────────────────────┼──────────────┼──────────┘   │
│                         ┌────────────────┘              │              │
│                         ▼                               ▼              │
│   ┌──────────────────────────────────────────────────────────────────┐ │
│   │                  LEVEL 3: DIRECTOR                               │ │
│   │   ┌─────────┐    ┌─────────┐    ┌─────────┐                     │ │
│   │   │ Final   │───▶│ Sign-Off│───▶│Complete │                     │ │
│   │   │ Review  │    │         │    │         │                     │ │
│   │   └─────────┘    └─────────┘    └─────────┘                     │ │
│   └──────────────────────────────────────────────────────────────────┘ │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

## Project Structure

```
agentic-aem-development-course/
├── core/                              # Java OSGi bundle (42 source files, 25 test files)
│   └── src/main/java/com/demo/workflow/
│       ├── process/                   # Custom workflow process steps (10 processes)
│       ├── agents/                    # Multi-agent orchestration (AgentOrchestrator)
│       ├── models/                    # Sling Models for workflow
│       ├── services/                  # OSGi service interfaces
│       │   ├── NotificationService
│       │   ├── AntivirusScanService
│       │   ├── SecurityScannerService
│       │   ├── AuditLogService
│       │   ├── ExternalSystemIntegrationService
│       │   └── AICodeReviewService
│       ├── services/impl/             # OSGi service implementations
│       │   ├── ClamAVConnectionManager   # Circuit breaker + retry
│       │   ├── AntivirusScanServiceImpl
│       │   ├── NotificationServiceImpl
│       │   └── ...
│       └── servlets/                  # Sling Servlets (auth-protected)
│           ├── WorkflowAnnotationsServlet
│           └── WorkflowCommentsServlet
├── ui.apps/                           # Application package (packageType=application)
│   └── src/main/content/jcr_root/
│       └── apps/demo-workflow/
│           ├── components/            # Workflow-related components
│           ├── clientlibs/            # Client libraries
│           ├── dialogs/               # Workflow dialogs
│           ├── osgiconfig/            # OSGi configs (config.author/stage/prod)
│           └── install/               # Embedded core bundle
├── ui.content/                        # Content package (packageType=content)
│   └── src/main/content/jcr_root/
│       ├── content/demo-workflow/     # Sample content
│       └── conf/global/settings/workflow/
│           ├── models/                # Workflow model definitions
│           └── launcher/config/       # Launcher configurations
├── all/                               # Container package (embeds all)
├── prototype/                         # GasTown prototype with agents
├── docker/                            # ClamAV Docker config
├── docs/                              # Visual documentation
└── settings.xml.template              # Maven credentials template
```

## Custom Workflow Processes

All workflow processes are located in `com.demo.workflow.process` package.

| Process | Description | Use Case |
|---------|-------------|----------|
| `ContentValidationProcess` | Validates content against business rules | Pre-approval validation |
| `MetadataEnrichmentProcess` | Enriches metadata from external sources | Asset ingestion |
| `NotificationProcess` | Sends notifications via email/Slack/Teams | Status updates |
| `BrandPortalSyncProcess` | Syncs approved assets to Brand Portal | Asset distribution |
| `WorkflowDelegationProcess` | Delegates tasks based on rules | Absence management |
| `WatermarkProcess` | Applies watermarks to renditions | Asset protection |
| `ReplicationProcess` | Replicates content with tracking | Content publishing |
| `DynamicApproverAssignerProcess` | Routes to approvers based on content category | Dynamic routing |
| `ExternalApiProcess` | Calls external REST APIs | System integration |
| `SummarizeContentProcess` | Summarizes content using LLM services | AI integration |

## OSGi Services

| Service | Description |
|---------|-------------|
| `AntivirusScanService` | ClamAV/REST API malware scanning with circuit breaker |
| `SecurityScannerService` | XSS, SSRF, XXE, Path Traversal detection |
| `NotificationService` | Email, Slack, and AEM Inbox notification delivery |
| `AuditLogService` | Audit trail for workflow events |
| `ExternalSystemIntegrationService` | HTTP-based external API calls |
| `AICodeReviewService` | AI-powered code review integration |
| `LlmService` | LLM integration for content summarization |

## Workflow Step Types

### Participant Steps
Human intervention points in the workflow.

```
┌─────────────────────────────────────────────────┐
│              PARTICIPANT STEP                   │
├─────────────────────────────────────────────────┤
│  ┌──────────────────────────────────────────┐  │
│  │  • Assigned to User/Group                │  │
│  │  • Inbox Task Created                    │  │
│  │  • Email Notification Sent               │  │
│  │  • Actions: Approve/Reject/Delegate      │  │
│  └──────────────────────────────────────────┘  │
└─────────────────────────────────────────────────┘
```

### Process Steps
Automated steps executed by the system.

```
┌─────────────────────────────────────────────────┐
│               PROCESS STEP                      │
├─────────────────────────────────────────────────┤
│  ┌──────────────────────────────────────────┐  │
│  │  • Automatic Execution                   │  │
│  │  • Java/ECMA Script Implementation       │  │
│  │  • Timeout Configuration                 │  │
│  │  • Handler Advance Options               │  │
│  └──────────────────────────────────────────┘  │
└─────────────────────────────────────────────────┘
```

### OR Split / AND Split
Branching logic for conditional workflows.

```
┌─────────────────────────────────────────────────────────────────────┐
│                         OR SPLIT                                    │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│                      ┌─────────────┐                                │
│                      │  Condition  │                                │
│                      │  Evaluated  │                                │
│                      └──────┬──────┘                                │
│              ┌──────────────┼──────────────┐                        │
│              ▼              ▼              ▼                        │
│        ┌─────────┐    ┌─────────┐    ┌─────────┐                   │
│        │ Branch  │    │ Branch  │    │ Branch  │                   │
│        │    A    │    │    B    │    │    C    │                   │
│        └─────────┘    └─────────┘    └─────────┘                   │
│                                                                     │
│  Note: Only ONE branch executes based on condition                  │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                         AND SPLIT                                   │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│                      ┌─────────────┐                                │
│                      │   Parallel  │                                │
│                      │  Execution  │                                │
│                      └──────┬──────┘                                │
│              ┌──────────────┼──────────────┐                        │
│              ▼              ▼              ▼                        │
│        ┌─────────┐    ┌─────────┐    ┌─────────┐                   │
│        │ Branch  │    │ Branch  │    │ Branch  │                   │
│        │    A    │    │    B    │    │    C    │                   │
│        └────┬────┘    └────┬────┘    └────┬────┘                   │
│             └──────────────┼──────────────┘                        │
│                            ▼                                        │
│                      ┌─────────────┐                                │
│                      │  AND JOIN   │                                │
│                      │ (Wait All)  │                                │
│                      └─────────────┘                                │
│                                                                     │
│  Note: ALL branches execute in parallel, join waits for all        │
└─────────────────────────────────────────────────────────────────────┘
```

## Workflow Launchers

Launchers automatically trigger workflows based on content events. Configurations are stored under `/conf/global/settings/workflow/launcher/config/`.

| Event | Path Pattern | Workflow | Node Type |
|-------|--------------|----------|-----------|
| `CREATED` | `/content/dam/demo-workflow/.*` | Asset Processing | `dam:Asset` |
| `MODIFIED` | `/content/demo-site/.*` | Content Approval | `cq:PageContent` |
| `CREATED,MODIFIED` | `/content/experience-fragments/demo-site/production/.*` | Multi-Level Approval | `cq:PageContent` |

## Verified on

Last verified 2026-09-21 against the AEM as a Cloud Service SDK (author, Java 21 runtime):

| Check | Result |
|-------|--------|
| `mvn clean install` (5 modules) | 233/233 tests pass |
| `agentic-aem-course.all` installed via Package Manager | OK |
| `com.demo.workflow.core` bundle | Active |
| OSGi components | 29/29 active |
| Workflow models under `/var/workflow/models` | 4 installed |
| `secure-asset-approval` started on a DAM asset | Runs: AV scan (MOCK, CLEAN) -> OR-split -> Level 1 review |
| Participant routing | `tiny.png` -> `image-reviewers`, `smoke-test.txt` -> `content-reviewers` |
| `/bin/workflow/health/antivirus` | 200, reports `WARN`/`MOCK` |
| `/bin/workflow/comments` anonymous | 401 |

**Not verified:** a real ClamAV daemon (the scan engine runs in MOCK mode), the publish
tier, Cloud Manager pipelines, and the approval steps past Level 1 - the workflow parks
on a human review task, which nobody has completed end to end. "Production-ready" in the
sections below means the patterns are production-shaped, not that this has run in production.

---

## Requirements

- Java 17+
- Maven 3.9+
- AEM as a Cloud Service SDK (local instance on port 4502)
- Docker (for ClamAV local development)

## Installation

### Configure Credentials
```bash
cp settings.xml.template ~/.m2/settings.xml
# Edit ~/.m2/settings.xml with your AEM credentials
```

### Build Only
```bash
mvn clean install
```

### Build and Deploy (All-in-One Package)
```bash
mvn clean install -PautoInstallSinglePackage
```

### Build and Deploy (Individual Packages)
```bash
mvn clean install -PautoInstallPackage
```

### Built Artifacts
| Module | Artifact | Description |
|--------|----------|-------------|
| all | `aem-workflow-demo.all-*.zip` | Container package (deploy this) |
| core | `aem-workflow-demo.core-*.jar` | OSGi bundle |
| ui.apps | `aem-workflow-demo.ui.apps-*.zip` | Application code |
| ui.content | `aem-workflow-demo.ui.content-*.zip` | Content and configurations |

### Verification URLs
| Resource | URL |
|----------|-----|
| Workflow Models | http://localhost:4502/libs/cq/workflow/admin/console/content/models.html |
| Workflow Instances | http://localhost:4502/libs/cq/workflow/admin/console/content/instances.html |
| Package Manager | http://localhost:4502/crx/packmgr/index.jsp |
| OSGi Bundles | http://localhost:4502/system/console/bundles |

## Testing the Workflows

### Content Approval Workflow
1. Create a page under `/content/demo-site/`
2. Set page status to "pending-approval"
3. Check workflow instances for triggered workflow

### Asset Processing Workflow
1. Upload an image to `/content/dam/demo-workflow/`
2. Workflow triggers automatically for image assets
3. Check asset metadata for enrichment

### Multi-Level Approval Workflow
1. Create an experience fragment under `/content/experience-fragments/demo-site/production/`
2. Workflow triggers for multi-level approval

## Secure Asset Approval Workflow

This project includes a **Secure Asset Approval Workflow** that demonstrates enterprise security patterns:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    SECURE ASSET APPROVAL WORKFLOW                       │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│   ┌──────────┐     ┌──────────┐     ┌────────────────────┐             │
│   │  Asset   │────▶│   AV     │────▶│   Route Based      │             │
│   │  Upload  │     │   Scan   │     │   On Result        │             │
│   └──────────┘     └──────────┘     └─────────┬──────────┘             │
│                                               │                        │
│                         ┌─────────────────────┼───────────┐            │
│                         │                     │           │            │
│                   ┌─────▼─────┐        ┌──────▼──────┐    │            │
│                   │   CLEAN   │        │  INFECTED   │    │            │
│                   │           │        │             │    │            │
│                   │ Continue  │        │ Quarantine  │    │            │
│                   │ Approval  │        │ & Notify    │    │            │
│                   └───────────┘        └─────────────┘    │            │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

### Running ClamAV (Docker)

```bash
docker run -d --name clamav -p 3310:3310 clamav/clamav:latest
```

### Health Check Endpoint

```bash
curl http://localhost:4502/bin/workflow/health/antivirus
# Response: {"status":"OK","available":true,"engine":"ClamAV"}
```

## Security Practices

This codebase demonstrates production security patterns:

| Pattern | Implementation |
|---------|---------------|
| **Sling Auth Requirements** | Servlets require authentication (`sling.auth.requirements`) |
| **XSS Prevention** | HTML escaping via `escapeHtml()` in all templates |
| **Credentials in Settings.xml** | No hardcoded passwords — use `settings.xml.template` |
| **Circuit Breaker** | ClamAVConnectionManager prevents cascade failures |
| **Error vs Infection** | Tri-state `ScanResult` distinguishes errors from threats |
| **Parameterized Logging** | SLF4J `{}` placeholders prevent log injection |

## Documentation

- [Production Patterns](docs/PRODUCTION_PATTERNS.md) - Enterprise patterns implemented
- [Troubleshooting Guide](docs/TROUBLESHOOTING.md) - Common issues and solutions
- [Improvements Roadmap](docs/IMPROVEMENTS.md) - Future enhancements

## Cloud Manager Deployment

The project includes Cloud Manager pipeline configuration in `.cloudmanager/`:

```yaml
pipelines:
  full-stack:
    steps:
      - Build & Unit Tests
      - Code Scanning
      - Deploy to Dev
      - Deploy to Stage (manual approval)
      - Deploy to Production (manual approval)
```

## References

- [ACS AEM Commons Workflow Processes](https://adobe-consulting-services.github.io/acs-aem-commons/features/workflow-processes/index.html)
- [AEM Workflow Documentation](https://experienceleague.adobe.com/docs/experience-manager-cloud-service/content/sites/administering/workflows-administering.html)
- [Developing Workflow Processes](https://experienceleague.adobe.com/docs/experience-manager-cloud-service/content/implementing/developing/extending/workflow/extending-workflows.html)

## License

This project is intended for educational and demonstration purposes.
