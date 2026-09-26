# Course videos

Remotion compositions for the Agentic AEM Development Course. Three animated
explainers, rendered to 1920x1080 / 30fps MP4.

| Composition | File | Length | What it covers |
|---|---|---|---|
| `CourseIntro` | `out/01-course-intro.mp4` | ~37s | What the course builds, the three methodologies, the tooling module, and what has actually been verified |
| `WorkflowArchitecture` | `out/02-workflow-architecture.mp4` | ~48s | The Secure Asset Approval model: scan, OR-split, participant routing, escalation, and why every model ships twice |
| `VerifiedRun` | `out/03-verified-run.mp4` | ~50s | Real build, deploy and `error.log` output from an AEM SDK author instance, including what is *not* verified |

## Rendering

```bash
cd video
npm install
npm run render:all          # all three into out/
npm run render:intro        # or one at a time
npm run studio              # interactive preview at localhost:3000
```

Rendered MP4s are git-ignored — they are build output. Render them locally, or
attach them to a GitHub Release.

## Ground rules for editing these

- **Every number and log line is real.** The terminal content in `VerifiedRun` is
  verbatim output from the verification run recorded in the root README's
  *Verified on* table. If the repository changes, re-verify and update both, or
  delete the claim.
- **No CSS transitions or animation classes.** Remotion renders frame by frame;
  animation must be driven by `useCurrentFrame()`. See
  `.claude/skills/remotion-best-practices`.
- **Brand-neutral styling.** The palette in `src/theme.ts` is deliberately not
  Adobe's. Do not add Adobe logos or trade dress.

## Structure

```
src/
├── index.ts                    # registerRoot
├── Root.tsx                    # composition registry + durations
├── theme.ts                    # palette, fonts, canvas size
├── components/
│   ├── Frame.tsx               # shared background, grid, scene label
│   ├── Reveal.tsx              # spring entrance + CountUp
│   ├── Terminal.tsx            # types real log output on the timeline
│   ├── Node.tsx                # workflow node + connector
│   └── Card.tsx                # feature card + verification row
├── CourseIntro.tsx
├── WorkflowArchitecture.tsx
└── VerifiedRun.tsx
```

Scene lengths live in the `SCENES` array at the top of each composition file;
the exported `*_DURATION` accounts for the cross-fade overlaps so `Root.tsx`
never drifts out of sync with the content.
