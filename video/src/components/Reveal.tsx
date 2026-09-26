import React from 'react';
import {useCurrentFrame, useVideoConfig, spring, interpolate} from 'remotion';

type Props = {
  children: React.ReactNode;
  /** Frames to wait before this element animates in. */
  delay?: number;
  /** Pixels travelled during the entrance. */
  distance?: number;
  direction?: 'up' | 'left' | 'none';
  style?: React.CSSProperties;
};

/** Spring entrance used for every block of text and every card. */
export const Reveal: React.FC<Props> = ({children, delay = 0, distance = 28, direction = 'up', style}) => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();

  const progress = spring({frame: frame - delay, fps, config: {damping: 200}});
  const offset = interpolate(progress, [0, 1], [distance, 0]);

  const transform =
    direction === 'up' ? `translateY(${offset}px)` : direction === 'left' ? `translateX(${offset}px)` : 'none';

  return <div style={{opacity: progress, transform, ...style}}>{children}</div>;
};

/** Counts up to a number, for stat tiles. */
export const CountUp: React.FC<{to: number; delay?: number; durationInFrames?: number}> = ({
  to,
  delay = 0,
  durationInFrames = 25,
}) => {
  const frame = useCurrentFrame();
  const value = interpolate(frame - delay, [0, durationInFrames], [0, to], {
    extrapolateLeft: 'clamp',
    extrapolateRight: 'clamp',
  });
  return <>{Math.round(value)}</>;
};
