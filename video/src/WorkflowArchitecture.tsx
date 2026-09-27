import React from 'react';
import {AbsoluteFill, useCurrentFrame, useVideoConfig, spring, interpolate} from 'remotion';
import {TransitionSeries, linearTiming} from '@remotion/transitions';
import {fade} from '@remotion/transitions/fade';
import {c, fonts} from './theme';
import {sceneFrames, totalFrames} from './vo';
import {Frame} from './components/Frame';
import {Narration} from './components/Narration';
import {Reveal} from './components/Reveal';
import {WfNode, Edge} from './components/Node';

/** Minimum time on screen per slide, before narration length is considered. */
const MIN_SECONDS = [4.7, 8.3, 8, 9.3, 7.7, 6.7, 4];
const XFADE = 15;
const SCENES = sceneFrames('WorkflowArchitecture', MIN_SECONDS);
export const WORKFLOW_DURATION = totalFrames(SCENES, XFADE);

const Title: React.FC = () => (
  <Frame>
    <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140}}>
      <Reveal>
        <div style={{fontFamily: fonts.mono, fontSize: 26, letterSpacing: 6, color: c.warn}}>CASE STUDY</div>
      </Reveal>
      <Reveal delay={8}>
        <div style={{fontSize: 118, fontWeight: 700, letterSpacing: -3, lineHeight: 1.05, marginTop: 18}}>
          Secure Asset
          <br />
          Approval Workflow
        </div>
      </Reveal>
      <Reveal delay={22}>
        <div style={{fontFamily: fonts.mono, fontSize: 28, color: c.muted, marginTop: 34}}>
          21 nodes · 24 transitions · 16 process steps
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const ScanStage: React.FC = () => (
  <Frame label="Scan">
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <div style={{display: 'flex', flexDirection: 'column', alignItems: 'center'}}>
        <WfNode kind="start" title="Start" sub="payload: JCR_PATH" delay={0} />
        <Edge delay={10} />
        <WfNode
          kind="process"
          title="Antivirus Scan"
          sub="AntivirusScanProcess"
          delay={18}
        />
        <Edge delay={30} />
        <WfNode kind="split" title="Scan Result Check" sub="av.scanStatus" delay={38} />
      </div>
      <Reveal delay={56} style={{marginTop: 42}}>
        <div style={{fontSize: 27, color: c.muted, fontFamily: fonts.mono}}>
          PROCESS_AUTO_ADVANCE — no human waits on the scan
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const Branches: React.FC = () => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();
  const p = spring({frame: frame - 20, fps, config: {damping: 200}});

  return (
    <Frame label="Route">
      <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
        <WfNode kind="split" title="Scan Result Check" sub="OR_SPLIT with two branches" delay={0} width={420} />
        <div style={{height: 40}} />
        <div style={{display: 'flex', gap: 120, opacity: p, alignItems: 'flex-start'}}>
          <div style={{textAlign: 'center'}}>
            <div style={{fontFamily: fonts.mono, fontSize: 20, color: c.danger, marginBottom: 14}}>
              branch1 — INFECTED | ERROR
            </div>
            <WfNode kind="process" title="Quarantine File" sub="QuarantineProcess" delay={26} />
            <Edge delay={38} />
            <WfNode kind="process" title="Notify Security" sub="NotificationProcess" delay={46} />
          </div>
          <div style={{textAlign: 'center'}}>
            <div style={{fontFamily: fonts.mono, fontSize: 20, color: c.ok, marginBottom: 14}}>branch0 — CLEAN</div>
            <WfNode kind="participant" title="Level 1: Content Review" sub="AssetApprovalParticipantChooser" delay={34} />
            <Edge delay={46} />
            <WfNode kind="split" title="Level 1 Decision" sub="approve | reject | revise" delay={54} />
          </div>
        </div>
      </AbsoluteFill>
    </Frame>
  );
};

const Routing: React.FC = () => (
  <Frame label="Who reviews it">
    <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140}}>
      <Reveal>
        <div style={{fontSize: 66, fontWeight: 700}}>The chooser picks the group</div>
      </Reveal>
      <Reveal delay={10}>
        <div style={{fontSize: 27, color: c.muted, marginTop: 20, maxWidth: 1300, lineHeight: 1.45}}>
          A DYNAMIC_PARTICIPANT step calls a ParticipantStepChooser service. It reads the asset through the
          project's own service user, then routes on MIME type and approval level.
        </div>
      </Reveal>
      <div style={{marginTop: 48}}>
        {[
          ['image/png', 'image-reviewers', c.accent],
          ['application/pdf', 'document-reviewers', c.accent],
          ['video/mp4', 'video-reviewers', c.accent],
          ['text/plain', 'content-reviewers  (default)', c.dim],
          ['level 2', 'senior-approvers', c.violet],
          ['level 3', 'content-directors', c.violet],
        ].map(([from, to, col], i) => (
          <Reveal key={from} delay={20 + i * 8} direction="left" distance={22}>
            <div
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: 22,
                fontFamily: fonts.mono,
                fontSize: 28,
                padding: '10px 0',
              }}
            >
              <span style={{width: 330, color: c.muted}}>{from}</span>
              <span style={{color: col as string}}>→</span>
              <span style={{color: col as string}}>{to}</span>
            </div>
          </Reveal>
        ))}
      </div>
    </AbsoluteFill>
  </Frame>
);

const Escalate: React.FC = () => (
  <Frame label="Escalate">
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <div style={{display: 'flex', alignItems: 'center', gap: 0}}>
        <WfNode kind="participant" title="Level 1" sub="content type specialists" delay={0} width={280} />
        <Edge delay={12} orientation="h" length={70} label="approve" />
        <WfNode kind="participant" title="Level 2" sub="senior-approvers" delay={20} width={280} />
        <Edge delay={32} orientation="h" length={70} label="approve" />
        <WfNode kind="participant" title="Level 3" sub="content-directors" delay={40} width={280} />
      </div>
      <div style={{height: 46}} />
      <Reveal delay={54}>
        <div style={{display: 'flex', gap: 26}}>
          <WfNode kind="process" title="Publish Asset" sub="ReplicationProcess" delay={54} width={300} />
          <WfNode kind="process" title="Create Audit Record" sub="AuditLogService" delay={62} width={300} />
        </div>
      </Reveal>
      <Reveal delay={74} style={{marginTop: 34}}>
        <div style={{fontSize: 26, color: c.muted}}>
          A rejection at any level notifies the requester and ends the instance.
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const Deployed: React.FC = () => (
  <Frame label="How it ships">
    <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140}}>
      <Reveal>
        <div style={{fontSize: 62, fontWeight: 700, maxWidth: 1500, lineHeight: 1.15}}>
          Two copies of every model
        </div>
      </Reveal>
      <div style={{display: 'flex', gap: 30, marginTop: 46}}>
        <Reveal delay={14}>
          <div
            style={{
              width: 680,
              backgroundColor: c.surface,
              border: `1px solid ${c.border}`,
              borderRadius: 12,
              padding: '26px 28px',
            }}
          >
            <div style={{fontFamily: fonts.mono, fontSize: 22, color: c.accent}}>
              /conf/global/settings/workflow/models
            </div>
            <div style={{fontSize: 30, fontWeight: 600, marginTop: 12}}>Design time</div>
            <div style={{fontSize: 23, color: c.muted, marginTop: 10, lineHeight: 1.45}}>
              What the Workflow Model editor shows. jcr:content is cq:PageContent — give it a property that node
              type forbids and FileVault drops the whole flow.
            </div>
          </div>
        </Reveal>
        <Reveal delay={26}>
          <div
            style={{
              width: 680,
              backgroundColor: c.surface,
              border: `1px solid ${c.border}`,
              borderRadius: 12,
              padding: '26px 28px',
            }}
          >
            <div style={{fontFamily: fonts.mono, fontSize: 22, color: c.ok}}>/var/workflow/models</div>
            <div style={{fontSize: 30, fontWeight: 600, marginTop: 12}}>Runtime</div>
            <div style={{fontSize: 23, color: c.muted, marginTop: 10, lineHeight: 1.45}}>
              nodes + transitions, generated from the design model. This is the one AEM actually starts a workflow
              from. Ship both or nothing runs.
            </div>
          </div>
        </Reveal>
      </div>
      <Reveal delay={42} style={{marginTop: 40}}>
        <div style={{fontFamily: fonts.mono, fontSize: 25, color: c.warn}}>
          + repoinit creates the reviewer groups and service users, or the first review step fails
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const EndCard: React.FC = () => (
  <Frame>
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Reveal>
        <div style={{fontSize: 46, color: c.muted}}>Lab 04 builds it. Lab 28 takes the process steps apart.</div>
      </Reveal>
      <Reveal delay={12}>
        <div style={{fontFamily: fonts.mono, fontSize: 30, color: c.accent, marginTop: 28}}>
          github.com/narendragandhi/agentic-aem-development-course
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

export const WorkflowArchitecture: React.FC = () => {
  const scenes = [Title, ScanStage, Branches, Routing, Escalate, Deployed, EndCard];
  return (
    <TransitionSeries>
      {scenes.flatMap((Scene, i) => {
        const seq = (
          <TransitionSeries.Sequence key={`s${i}`} durationInFrames={SCENES[i]} premountFor={30}>
            <Scene />
            <Narration composition="WorkflowArchitecture" index={i} />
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
