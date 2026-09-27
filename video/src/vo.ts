import timings from './vo-timings.json';
import {FPS} from './theme';

export type VoLine = {
  id: string;
  /** Path under public/, e.g. "vo/CourseIntro-00-title.mp3". */
  file: string;
  seconds: number;
  /** "recorded" once a real take replaces the synthesised one. */
  origin: string;
};

export const vo = timings as Record<string, VoLine[]>;

/** Slide appears a beat before the voice starts. */
export const LEAD_IN = 0.35;
/** Breathing room after the line ends, before the cross-fade. */
export const TAIL = 0.9;

/**
 * Scene lengths are derived from the narration, never hard-coded: re-record a
 * line and the slide stretches to fit it. `minSeconds` keeps a slide on screen
 * long enough to read even when its line is short.
 */
export const sceneFrames = (composition: string, minSeconds: number[]): number[] =>
  vo[composition].map((line, i) =>
    Math.ceil(Math.max(line.seconds + LEAD_IN + TAIL, minSeconds[i] ?? 0) * FPS),
  );

export const totalFrames = (scenes: number[], crossfade: number): number =>
  scenes.reduce((a, b) => a + b, 0) - crossfade * (scenes.length - 1);
