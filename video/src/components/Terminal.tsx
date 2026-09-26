import React from 'react';
import {useCurrentFrame, useVideoConfig, interpolate, spring} from 'remotion';
import {c, fonts} from '../theme';

export type Line = {
  text: string;
  /** Seconds into the scene at which the line starts typing. */
  at: number;
  tone?: 'cmd' | 'out' | 'ok' | 'warn' | 'err' | 'dim';
  /** Render instantly instead of character by character. */
  instant?: boolean;
};

const toneColor = (tone: Line['tone']) => {
  switch (tone) {
    case 'cmd':
      return c.text;
    case 'ok':
      return c.ok;
    case 'warn':
      return c.warn;
    case 'err':
      return c.danger;
    case 'dim':
      return c.dim;
    default:
      return c.muted;
  }
};

/**
 * A terminal panel that types its lines out on the timeline. Line content is
 * verbatim output from the verification run, so the video cannot drift from
 * what the repository actually does.
 */
export const Terminal: React.FC<{title: string; lines: Line[]; cps?: number; width?: number}> = ({
  title,
  lines,
  cps = 55,
  width = 1180,
}) => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();

  const entrance = spring({frame, fps, config: {damping: 200}});
  const scale = interpolate(entrance, [0, 1], [0.97, 1]);

  return (
    <div
      style={{
        width,
        borderRadius: 14,
        overflow: 'hidden',
        border: `1px solid ${c.border}`,
        backgroundColor: c.bgDeep,
        boxShadow: '0 30px 80px rgba(0,0,0,0.55)',
        opacity: entrance,
        transform: `scale(${scale})`,
      }}
    >
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 10,
          padding: '14px 18px',
          backgroundColor: c.surface,
          borderBottom: `1px solid ${c.border}`,
        }}
      >
        <span style={{width: 11, height: 11, borderRadius: 6, backgroundColor: '#3A4152'}} />
        <span style={{width: 11, height: 11, borderRadius: 6, backgroundColor: '#3A4152'}} />
        <span style={{width: 11, height: 11, borderRadius: 6, backgroundColor: '#3A4152'}} />
        <span style={{marginLeft: 12, fontFamily: fonts.mono, fontSize: 18, color: c.dim}}>{title}</span>
      </div>

      <div style={{padding: '22px 26px', fontFamily: fonts.mono, fontSize: 24, lineHeight: 1.65}}>
        {lines.map((line, i) => {
          const start = line.at * fps;
          if (frame < start) {
            return <div key={i} style={{height: 40}} />;
          }
          const chars = line.instant
            ? line.text.length
            : Math.floor(interpolate(frame - start, [0, (line.text.length / cps) * fps], [0, line.text.length], {
                extrapolateLeft: 'clamp',
                extrapolateRight: 'clamp',
              }));
          const done = chars >= line.text.length;
          return (
            <div key={i} style={{color: toneColor(line.tone), whiteSpace: 'pre', height: 40}}>
              {line.tone === 'cmd' ? <span style={{color: c.accent}}>$ </span> : null}
              {line.text.slice(0, chars)}
              {!done ? <span style={{color: c.accent}}>▌</span> : null}
            </div>
          );
        })}
      </div>
    </div>
  );
};
