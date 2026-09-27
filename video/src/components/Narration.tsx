import React from 'react';
import {Sequence, staticFile, useVideoConfig} from 'remotion';
import {Audio} from '@remotion/media';
import {LEAD_IN, vo} from '../vo';

/**
 * The voice-over for one scene, offset so the slide lands before the voice.
 * Rendered inside the scene's own sequence, so it is trimmed with the scene.
 */
export const Narration: React.FC<{composition: string; index: number}> = ({composition, index}) => {
  const {fps} = useVideoConfig();
  const line = vo[composition]?.[index];
  if (!line) {
    return null;
  }
  return (
    <Sequence from={Math.round(LEAD_IN * fps)} layout="none">
      <Audio src={staticFile(line.file)} />
    </Sequence>
  );
};
