import React from 'react';
import {AbsoluteFill, useCurrentFrame, useVideoConfig, interpolate} from 'remotion';
import {c, fonts} from '../theme';

/**
 * Shared scene background: deep gradient, a faint grid, and a slow drift so
 * static scenes still feel alive. All motion is driven by useCurrentFrame().
 */
export const Frame: React.FC<{children: React.ReactNode; label?: string}> = ({children, label}) => {
  const frame = useCurrentFrame();
  const {durationInFrames} = useVideoConfig();

  const drift = interpolate(frame, [0, durationInFrames], [0, 40]);

  return (
    <AbsoluteFill style={{backgroundColor: c.bg, fontFamily: fonts.sans, color: c.text}}>
      <AbsoluteFill
        style={{
          background: `radial-gradient(1200px 700px at ${18 + drift * 0.1}% -10%, ${c.surfaceHi} 0%, rgba(0,0,0,0) 60%)`,
        }}
      />
      <AbsoluteFill
        style={{
          opacity: 0.28,
          backgroundImage: `linear-gradient(${c.border} 1px, transparent 1px), linear-gradient(90deg, ${c.border} 1px, transparent 1px)`,
          backgroundSize: '64px 64px',
          backgroundPosition: `${-drift}px ${drift * 0.5}px`,
          maskImage: 'radial-gradient(1400px 800px at 50% 40%, black 0%, transparent 85%)',
          WebkitMaskImage: 'radial-gradient(1400px 800px at 50% 40%, black 0%, transparent 85%)',
        }}
      />
      {label ? (
        <div
          style={{
            position: 'absolute',
            top: 56,
            left: 80,
            fontSize: 22,
            letterSpacing: 3,
            textTransform: 'uppercase',
            color: c.dim,
            fontWeight: 600,
          }}
        >
          {label}
        </div>
      ) : null}
      {children}
    </AbsoluteFill>
  );
};
