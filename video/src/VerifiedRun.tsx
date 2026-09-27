import React from 'react';
import {AbsoluteFill} from 'remotion';
import {TransitionSeries, linearTiming} from '@remotion/transitions';
import {fade} from '@remotion/transitions/fade';
import {c, fonts} from './theme';
import {sceneFrames, totalFrames} from './vo';
import {Frame} from './components/Frame';
import {Narration} from './components/Narration';
import {Reveal} from './components/Reveal';
import {Terminal} from './components/Terminal';

/** Minimum time on screen per slide, before narration length is considered. */
const MIN_SECONDS = [4.7, 8.7, 11, 11.7, 7.7, 7, 4];
const XFADE = 15;
const SCENES = sceneFrames('VerifiedRun', MIN_SECONDS);
export const VERIFIED_DURATION = totalFrames(SCENES, XFADE);

const Title: React.FC = () => (
  <Frame>
    <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140}}>
      <Reveal>
        <div style={{fontFamily: fonts.mono, fontSize: 26, letterSpacing: 6, color: c.ok}}>VERIFICATION</div>
      </Reveal>
      <Reveal delay={8}>
        <div style={{fontSize: 130, fontWeight: 700, letterSpacing: -4, lineHeight: 1.05, marginTop: 18}}>
          Does it actually
          <br />
          run?
        </div>
      </Reveal>
      <Reveal delay={24}>
        <div style={{fontSize: 30, color: c.muted, marginTop: 32, maxWidth: 1250, lineHeight: 1.4}}>
          A green test suite is not a deployment. Everything below is real output from an AEM as a Cloud Service SDK
          author instance.
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const Build: React.FC = () => (
  <Frame label="1 — Build">
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Terminal
        title="mvn clean install"
        lines={[
          {text: 'mvn clean install', at: 0.2, tone: 'cmd'},
          {text: '[INFO] Tests run: 233, Failures: 0, Errors: 0, Skipped: 0', at: 1.6, tone: 'out'},
          {text: '[INFO] Agentic AEM Course - Core ........... SUCCESS', at: 2.9, tone: 'ok', instant: true},
          {text: '[INFO] Agentic AEM Course - UI Apps ........ SUCCESS', at: 3.3, tone: 'ok', instant: true},
          {text: '[INFO] Agentic AEM Course - UI Content ..... SUCCESS', at: 3.7, tone: 'ok', instant: true},
          {text: '[INFO] Agentic AEM Course - All ............ SUCCESS', at: 4.1, tone: 'ok', instant: true},
          {text: '[INFO] BUILD SUCCESS', at: 4.8, tone: 'ok'},
        ]}
      />
      <Reveal delay={175} style={{marginTop: 40}}>
        <div style={{fontSize: 27, color: c.muted}}>
          Before this session the reactor had never got past the first module.
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const Deploy: React.FC = () => (
  <Frame label="2 — Deploy">
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Terminal
        title="Package Manager · OSGi console"
        width={1420}
        lines={[
          {text: 'curl -F file=@all/target/agentic-aem-course.all-1.0.0-SNAPSHOT.zip .../service.jsp', at: 0.2, tone: 'cmd'},
          {text: '<status code="200">ok</status>', at: 2.2, tone: 'ok'},
          {text: '741 com.demo.workflow.core -> Installed', at: 3.2, tone: 'warn'},
          {text: 'ERROR: com.google.gson,version=[2.14,3) -- Cannot be resolved', at: 4.4, tone: 'err'},
          {text: 'ERROR: org.slf4j,version=[2.0,3) -- Cannot be resolved', at: 5.6, tone: 'err'},
          {text: '# bnd derives ranges from the SDK jar; the instance exports older packages', at: 6.8, tone: 'dim'},
          {text: '# widen Import-Package by hand, rebuild, redeploy', at: 7.8, tone: 'dim'},
          {text: '741 com.demo.workflow.core -> Active', at: 9.0, tone: 'ok'},
          {text: '29 of 29 components active', at: 9.9, tone: 'ok'},
        ]}
      />
    </AbsoluteFill>
  </Frame>
);

const Run: React.FC = () => (
  <Frame label="3 — Run">
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Terminal
        title="crx-quickstart/logs/error.log"
        width={1560}
        cps={70}
        lines={[
          {text: 'JobHandler Start of Workflow Execution: Secure Asset Approval Workflow', at: 0.3, tone: 'out'},
          {text: '  Process=com.demo.workflow.process.AntivirusScanProcess', at: 1.4, tone: 'dim', instant: true},
          {text: 'AntivirusScanProcess Starting antivirus scan for: /content/dam/tiny.png', at: 2.2, tone: 'out'},
          {text: 'AntivirusScanServiceImpl Scan completed for tiny.png in 0ms - Result: CLEAN', at: 3.6, tone: 'ok'},
          {text: 'AntivirusScanProcess passed antivirus scan (engine: MOCK, duration: 100ms)', at: 5.0, tone: 'out'},
          {text: '# OR_SPLIT evaluates av.scanStatus == CLEAN -> branch0', at: 6.2, tone: 'dim', instant: true},
          {
            text: "AssetApprovalParticipantChooser Selected participant 'image-reviewers'",
            at: 7.0,
            tone: 'ok',
          },
          {text: '  for asset /content/dam/tiny.png at approval level 1', at: 8.2, tone: 'ok', instant: true},
          {text: 'state: RUNNING | work item at node5 — Level 1: Content Review', at: 9.2, tone: 'warn'},
        ]}
      />
      <Reveal delay={295} style={{marginTop: 36}}>
        <div style={{fontSize: 27, color: c.muted}}>
          The instance now waits for a human. That is the correct end state.
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const Endpoints: React.FC = () => (
  <Frame label="4 — Endpoints">
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Terminal
        title="health check · auth"
        width={1460}
        lines={[
          {text: 'curl -u admin:admin .../bin/workflow/health/antivirus', at: 0.2, tone: 'cmd'},
          {
            text: '{"status":"WARN","available":true,"engine":"MOCK",',
            at: 1.8,
            tone: 'warn',
          },
          {text: ' "details":"Using MOCK scanner - not suitable for production"}', at: 2.6, tone: 'warn', instant: true},
          {text: 'curl .../bin/workflow/comments        # no credentials', at: 3.6, tone: 'cmd'},
          {text: 'HTTP 401', at: 5.0, tone: 'ok'},
          {text: '# sling.auth.requirements is doing its job', at: 5.8, tone: 'dim'},
        ]}
      />
    </AbsoluteFill>
  </Frame>
);

const NotVerified: React.FC = () => (
  <Frame label="What is not verified">
    <AbsoluteFill style={{justifyContent: 'center', paddingLeft: 140}}>
      <Reveal>
        <div style={{fontSize: 68, fontWeight: 700}}>Where the evidence stops</div>
      </Reveal>
      <div style={{marginTop: 42}}>
        {[
          'A real ClamAV daemon — the scan engine has only ever run in MOCK mode',
          'The publish tier — everything above is a single author instance',
          'Cloud Manager pipelines — the .cloudmanager config has never executed',
          'Approval past Level 1 — nobody has completed the review task end to end',
        ].map((t, i) => (
          <Reveal key={t} delay={12 + i * 10} direction="left" distance={22}>
            <div style={{display: 'flex', gap: 20, alignItems: 'baseline', marginBottom: 22}}>
              <span style={{fontFamily: fonts.mono, fontSize: 30, color: c.dim}}>–</span>
              <span style={{fontSize: 31, color: c.muted}}>{t}</span>
            </div>
          </Reveal>
        ))}
      </div>
      <Reveal delay={62} style={{marginTop: 26}}>
        <div style={{fontSize: 27, color: c.text, maxWidth: 1400, lineHeight: 1.45}}>
          The README says so too. A course about verification should not overstate its own.
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

const EndCard: React.FC = () => (
  <Frame>
    <AbsoluteFill style={{justifyContent: 'center', alignItems: 'center'}}>
      <Reveal>
        <div style={{fontSize: 52, fontWeight: 700}}>Read the Verified on table</div>
      </Reveal>
      <Reveal delay={12}>
        <div style={{fontFamily: fonts.mono, fontSize: 30, color: c.accent, marginTop: 26}}>
          github.com/narendragandhi/agentic-aem-development-course
        </div>
      </Reveal>
    </AbsoluteFill>
  </Frame>
);

export const VerifiedRun: React.FC = () => {
  const scenes = [Title, Build, Deploy, Run, Endpoints, NotVerified, EndCard];
  return (
    <TransitionSeries>
      {scenes.flatMap((Scene, i) => {
        const seq = (
          <TransitionSeries.Sequence key={`s${i}`} durationInFrames={SCENES[i]} premountFor={30}>
            <Scene />
            <Narration composition="VerifiedRun" index={i} />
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
