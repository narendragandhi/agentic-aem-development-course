# Narration scripts

One line per scene. Scene ids match the `SCENES` arrays in each composition, so a
line and its slide cannot drift apart.

Timing rule of thumb: **2.5 words per second** at a normal speaking pace. The
"budget" column is the current slide length; if a line runs long, don't rush it —
the composition re-times itself from the audio (see `narration/README.md`).

---

## 01 — CourseIntro

| # | Scene | Budget | Words |
|---|-------|--------|-------|
| 1 | Title | 5.0s | 12 |
| 2 | What you build | 8.0s | 20 |
| 3 | Methodologies | 8.0s | 20 |
| 4 | Tooling | 7.0s | 17 |
| 5 | Verified | 8.5s | 21 |
| 6 | End card | 4.0s | 10 |

**1. Title**
> Agentic development for AEM. Build a secure asset approval workflow — and prove it runs.

**2. What you build**
> The case study is a real workflow: antivirus scanning, conditional routing, three levels of approval, and an audit trail.

**3. Methodologies**
> Three methods carry it. BMAD structures the phases. BEAD tracks tasks an agent can pick up. GasTown runs several agents at once.

**4. Tooling**
> Module five is the part you can use on Monday: AGENTS.md, Adobe's agent skills, and MCP servers wired to a real instance.

**5. Verified**
> Two hundred thirty-three tests pass. Twenty-nine components go active. The workflow runs. What hasn't been checked is listed too.

**6. End card**
> It's MIT licensed, thirty-one labs, and on GitHub now.

---

## 02 — WorkflowArchitecture

| # | Scene | Budget | Words |
|---|-------|--------|-------|
| 1 | Title | 4.7s | 11 |
| 2 | Scan | 8.3s | 21 |
| 3 | Branches | 8.0s | 20 |
| 4 | Routing | 9.3s | 23 |
| 5 | Escalate | 7.7s | 19 |
| 6 | Deployed | 6.7s | 17 |
| 7 | End card | 4.0s | 10 |

**1. Title**
> The secure asset approval workflow: twenty-one nodes, twenty-four transitions.

**2. Scan**
> An asset lands. The antivirus step scans it and advances on its own — no human waits on a virus scan.

**3. Branches**
> Then an OR-split reads the scan status. Infected files go to quarantine and notify security. Clean files go to review.

**4. Routing**
> The review step is dynamic. A chooser service reads the asset, then routes on MIME type: images to image reviewers, documents to document reviewers.

**5. Escalate**
> Approval climbs three levels — content, senior, director — then publishes the asset and writes an audit record.

**6. Deployed**
> Every model ships twice: the design copy under conf, and the runtime copy under var that AEM actually starts.

**7. End card**
> Lab four builds it. Lab twenty-eight takes the process steps apart.

---

## 03 — VerifiedRun

| # | Scene | Budget | Words |
|---|-------|--------|-------|
| 1 | Title | 4.7s | 11 |
| 2 | Build | 8.7s | 21 |
| 3 | Deploy | 11.0s | 27 |
| 4 | Run | 11.7s | 29 |
| 5 | Endpoints | 7.7s | 19 |
| 6 | Not verified | 7.0s | 17 |
| 7 | End card | 4.0s | 10 |

**1. Title**
> A green test suite is not a deployment. So: does it actually run?

**2. Build**
> First the build. Five modules, two hundred thirty-three tests, all passing. Before this, the reactor never got past the first module.

**3. Deploy**
> Then deploy. The package installs, but the bundle sits in Installed — two import ranges can't resolve, because the SDK jar ships newer packages than the instance exports. Widen them, and it goes Active.

**4. Run**
> Now start the workflow. The scan returns clean. The OR-split takes branch zero. The chooser picks image reviewers, and the instance parks on a human review task — which is exactly right.

**5. Endpoints**
> The health check answers, and reports honestly that it's running a mock scanner. The comments servlet returns four-oh-one without credentials.

**6. Not verified**
> Here's where the evidence stops: no real ClamAV, no publish tier, no Cloud Manager, nothing past level one.

**7. End card**
> The full table is in the README.
