import React from 'react';
import {useCurrentFrame, useVideoConfig, spring, interpolate} from 'remotion';
import {c, fonts} from '../theme';

export type NodeKind = 'start' | 'process' | 'split' | 'participant' | 'end';

const kindStyle: Record<NodeKind, {accent: string; label: string}> = {
  start: {accent: c.ok, label: 'START'},
  process: {accent: c.accent, label: 'PROCESS'},
  split: {accent: c.warn, label: 'OR_SPLIT'},
  participant: {accent: c.violet, label: 'DYNAMIC_PARTICIPANT'},
  end: {accent: c.dim, label: 'END'},
};

/** One workflow step, drawn to match the real model's node types. */
export const WfNode: React.FC<{
  kind: NodeKind;
  title: string;
  sub?: string;
  delay?: number;
  width?: number;
  dimmed?: boolean;
}> = ({kind, title, sub, delay = 0, width = 300, dimmed}) => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();
  const p = spring({frame: frame - delay, fps, config: {damping: 200}});
  const style = kindStyle[kind];

  return (
    <div
      style={{
        width,
        opacity: p * (dimmed ? 0.35 : 1),
        transform: `translateY(${interpolate(p, [0, 1], [18, 0])}px)`,
        backgroundColor: c.surface,
        border: `1px solid ${c.border}`,
        borderLeft: `4px solid ${style.accent}`,
        borderRadius: 10,
        padding: '16px 20px',
      }}
    >
      <div style={{fontFamily: fonts.mono, fontSize: 15, letterSpacing: 1.5, color: style.accent}}>{style.label}</div>
      <div style={{fontSize: 27, fontWeight: 600, marginTop: 6, lineHeight: 1.2}}>{title}</div>
      {sub ? (
        <div
          style={{
            fontFamily: fonts.mono,
            fontSize: 16,
            color: c.dim,
            marginTop: 8,
            overflowWrap: 'anywhere',
            lineHeight: 1.35,
          }}
        >
          {sub}
        </div>
      ) : null}
    </div>
  );
};

/** Vertical or horizontal connector that draws itself in. */
export const Edge: React.FC<{
  delay?: number;
  length?: number;
  orientation?: 'v' | 'h';
  color?: string;
  label?: string;
}> = ({delay = 0, length = 46, orientation = 'v', color = c.border, label}) => {
  const frame = useCurrentFrame();
  const {fps} = useVideoConfig();
  const p = spring({frame: frame - delay, fps, config: {damping: 200}, durationInFrames: 14});
  const grown = interpolate(p, [0, 1], [0, length]);

  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        flexDirection: orientation === 'v' ? 'column' : 'row',
        gap: 8,
      }}
    >
      <div
        style={{
          width: orientation === 'v' ? 2 : grown,
          height: orientation === 'v' ? grown : 2,
          backgroundColor: color,
        }}
      />
      {label ? (
        <div style={{fontFamily: fonts.mono, fontSize: 16, color, opacity: p}}>{label}</div>
      ) : null}
    </div>
  );
};
