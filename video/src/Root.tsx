import React from 'react';
import {Composition, Folder} from 'remotion';
import {FPS, W, H} from './theme';
import {CourseIntro, INTRO_DURATION} from './CourseIntro';
import {WorkflowArchitecture, WORKFLOW_DURATION} from './WorkflowArchitecture';
import {VerifiedRun, VERIFIED_DURATION} from './VerifiedRun';

export const RemotionRoot: React.FC = () => (
  <Folder name="AgenticAEM">
    <Composition
      id="CourseIntro"
      component={CourseIntro}
      durationInFrames={INTRO_DURATION}
      fps={FPS}
      width={W}
      height={H}
    />
    <Composition
      id="WorkflowArchitecture"
      component={WorkflowArchitecture}
      durationInFrames={WORKFLOW_DURATION}
      fps={FPS}
      width={W}
      height={H}
    />
    <Composition
      id="VerifiedRun"
      component={VerifiedRun}
      durationInFrames={VERIFIED_DURATION}
      fps={FPS}
      width={W}
      height={H}
    />
  </Folder>
);
