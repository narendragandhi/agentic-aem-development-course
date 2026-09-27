import React from 'react';
import {AbsoluteFill, useCurrentFrame, useVideoConfig, interpolate, spring} from 'remotion';
import {TransitionSeries, linearTiming} from '@remotion/transitions';
import {fade} from '@remotion/transitions/fade';
import {c, fonts} from './theme';
import {sceneFrames, totalFrames} from './vo';
import {Frame} from './components/Frame';
import {Narration} from './components/Narration';
import {Reveal, CountUp} from './components/Reveal';
import {Card, CheckRow} from './components/Card';

/** Minimum time on screen per slide, before narration length is considered. */
const MIN_SECONDS = [5, 8, 8, 7, 8.5, 4];
const XFADE = 15;
const SCENES = sceneFrames('CourseIntro', MIN_SECONDS);
export const INTRO_DURATION = totalFrames(SCENES, XFADE);

const Title: React.FC = () => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();
  const p = spring({frame, fps, config: {damping: 200}});
  const rule = interpolate(p, [0, 1], [0, 460]);

  return (
    <Frame>
      <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140}}>
        <Reveal>
          <div style={{fontFamily: fonts.mono, fontSize: 26, letterSpacing: 6, color: c.accent}}>
            AGENTIC DEVELOPMENT FOR
          </div>
        </Reveal>
        <Reveal delay={8}>
          <div style={{fontSize: 148, fontWeight: 700, letterSpacing: -4, lineHeight: 1}}>
            Adobe Experience
            <br />
            Manager
          </div>
        </Reveal>
        <div style={{height: 3, width: rule, backgroundColor: c.accent, marginTop: 38}} />
        <Reveal delay={26}>
          <div style={{fontSize: 34, color: c.muted, marginTop: 34, maxWidth: 1080, lineHeight: 1.4}}>
            Build a Secure Asset Approval Workflow with AI agents — and prove it runs.
          </div>
        </Reveal>
      </AbsoluteFill>
    </Frame>
  );
};

const WhatYouBuild: React.FC = () => (
  <Frame label="The case study">
    <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140, paddingRight: 140}}>
      <Reveal>
        <div style={{fontSize: 76, fontWeight: 700, marginBottom: 46}}>Secure Asset Approval Workflow</div>
      </Reveal>
      {[
        ['Antivirus scanning', 'ClamAV integration with a MOCK engine for local development'],
        ['Conditional routing', 'An OR-split sends infected files to quarantine, clean files to review'],
        ['Three approval levels', 'Content review, manager, director — each a dynamic participant step'],
        ['Audit trail', 'Every decision written back to the workflow metadata'],
      ].map(([title, body], i) => (
        <Reveal key={title} delay={14 + i * 11} direction="left" distance={26}>
          <div style={{display: 'flex', alignItems: 'baseline', gap: 26, marginBottom: 26}}>
            <div style={{fontFamily: fonts.mono, fontSize: 22, color: c.accent, width: 46}}>
              {String(i + 1).padStart(2, '0')}
            </div>
            <div>
              <div style={{fontSize: 40, fontWeight: 600}}>{title}</div>
              <div style={{fontSize: 25, color: c.muted, marginTop: 4}}>{body}</div>
            </div>
          </div>
        </Reveal>
      ))}
    </AbsoluteFill>
  </Frame>
);

const Methodologies: React.FC = () => (
  <Frame label="Three methodologies">
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Reveal>
        <div style={{fontSize: 68, fontWeight: 700, marginBottom: 54, textAlign: 'center'}}>
          Process, tasks, orchestration
        </div>
      </Reveal>
      <div style={{display: 'flex', gap: 34}}>
        <Card
          eyebrow="BMAD"
          title="Business driven"
          body="Six phases from PRD to testing, each with an artefact an agent can read."
          accent={c.accent}
          delay={12}
        />
        <Card
          eyebrow="BEAD"
          title="AI-ready tasks"
          body="YAML issues an agent can pick up, update and close across sessions."
          accent={c.ok}
          delay={22}
        />
        <Card
          eyebrow="GASTOWN"
          title="Multi-agent"
          body="A coder, a tester and a reviewer working the same backlog in parallel."
          accent={c.violet}
          delay={32}
        />
      </div>
    </AbsoluteFill>
  </Frame>
);

const Tooling: React.FC = () => (
  <Frame label="The tooling layer">
    <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140}}>
      <Reveal>
        <div style={{fontSize: 68, fontWeight: 700, maxWidth: 1400, lineHeight: 1.15}}>
          The part you can use on Monday
        </div>
      </Reveal>
      <Reveal delay={10}>
        <div style={{fontSize: 28, color: c.muted, marginTop: 22, maxWidth: 1240, lineHeight: 1.45}}>
          Module 05 configures the tools themselves, against a real AEM project.
        </div>
      </Reveal>
      <div style={{display: 'flex', gap: 22, marginTop: 52}}>
        {[
          ['AGENTS.md', 'Project context every agent loads at session start'],
          ['Agent Skills', "Adobe's AEM skills, installed from the adobe/skills marketplace"],
          ['MCP servers', 'Live log, OSGi and Dispatcher access from the IDE'],
        ].map(([t, b], i) => (
          <Reveal key={t} delay={20 + i * 10}>
            <div
              style={{
                width: 420,
                height: 200,
                backgroundColor: c.surface,
                border: `1px solid ${c.border}`,
                borderRadius: 12,
                padding: '24px 26px',
              }}
            >
              <div style={{fontFamily: fonts.mono, fontSize: 28, color: c.accent}}>{t}</div>
              <div style={{fontSize: 23, color: c.muted, marginTop: 14, lineHeight: 1.45}}>{b}</div>
            </div>
          </Reveal>
        ))}
      </div>
    </AbsoluteFill>
  </Frame>
);

const Verified: React.FC = () => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();
  const p = spring({frame, fps, config: {damping: 200}});

  return (
    <Frame label="Verified, not claimed">
      <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
        <div style={{display: 'flex', gap: 70, alignItems: 'center', marginBottom: 44, opacity: p}}>
          {[
            ['233', 'tests passing'],
            ['29', 'OSGi components active'],
            ['4', 'workflow models installed'],
          ].map(([n, l], i) => (
            <div key={l} style={{textAlign: 'center'}}>
              <div style={{fontSize: 108, fontWeight: 700, color: c.accent, lineHeight: 1}}>
                <CountUp to={Number(n)} delay={6 + i * 6} />
              </div>
              <div style={{fontSize: 24, color: c.muted, marginTop: 8}}>{l}</div>
            </div>
          ))}
        </div>
        <CheckRow label="mvn clean install — 5 of 5 modules" value="SUCCESS" delay={30} />
        <CheckRow label="Bundle com.demo.workflow.core on a running instance" value="Active" delay={40} />
        <CheckRow label="secure-asset-approval started on a DAM asset" value="Runs" delay={50} />
        <CheckRow label="Real ClamAV daemon, publish tier, Cloud Manager" value="not verified" delay={60} tone="dim" />
      </AbsoluteFill>
    </Frame>
  );
};

const EndCard: React.FC = () => (
  <Frame>
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Reveal>
        <div style={{fontSize: 56, fontWeight: 700, textAlign: 'center'}}>Agentic AEM Development Course</div>
      </Reveal>
      <Reveal delay={10}>
        <div style={{fontFamily: fonts.mono, fontSize: 30, color: c.accent, marginTop: 26}}>
          github.com/narendragandhi/agentic-aem-development-course
        </div>
      </Reveal>
      <Reveal delay={20}>
        <div style={{fontSize: 24, color: c.dim, marginTop: 30}}>MIT licensed · 31 labs · AEM as a Cloud Service</div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

export const CourseIntro: React.FC = () => {
  const scenes = [Title, WhatYouBuild, Methodologies, Tooling, Verified, EndCard];
  return (
    <TransitionSeries>
      {scenes.flatMap((Scene, i) => {
        const seq = (
          <TransitionSeries.Sequence key={`s${i}`} durationInFrames={SCENES[i]} premountFor={30}>
            <Scene />
            <Narration composition="CourseIntro" index={i} />
          </TransitionSeries.Sequence>
        );
        if (i === scenes.length - 1) return [seq];
        return [
          seq,
          <TransitionSeries.Transition
            key={`t${i}`}
            presentation={fade()}
            timing={linearTiming({durationInFrames: XFADE})}
          />,
        ];
      })}
    </TransitionSeries>
  );
};
