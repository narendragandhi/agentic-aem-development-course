import React from 'react';
import {c, fonts} from '../theme';
import {Reveal} from './Reveal';

export const Card: React.FC<{
  eyebrow?: string;
  title: string;
  body?: string;
  accent?: string;
  delay?: number;
  width?: number;
}> = ({eyebrow, title, body, accent = c.accent, delay = 0, width = 420}) => (
  <Reveal delay={delay}>
    <div
      style={{
        width,
        backgroundColor: c.surface,
        border: `1px solid ${c.border}`,
        borderTop: `3px solid ${accent}`,
        borderRadius: 12,
        padding: '26px 28px',
        height: 260,
      }}
    >
      {eyebrow ? (
        <div style={{fontFamily: fonts.mono, fontSize: 16, letterSpacing: 2, color: accent}}>{eyebrow}</div>
      ) : null}
      <div style={{fontSize: 38, fontWeight: 700, marginTop: 10}}>{title}</div>
      {body ? <div style={{fontSize: 23, color: c.muted, marginTop: 14, lineHeight: 1.45}}>{body}</div> : null}
    </div>
  </Reveal>
);

export const CheckRow: React.FC<{label: string; value: string; delay?: number; tone?: 'ok' | 'warn' | 'dim'}> = ({
  label,
  value,
  delay = 0,
  tone = 'ok',
}) => {
  const color = tone === 'ok' ? c.ok : tone === 'warn' ? c.warn : c.dim;
  return (
    <Reveal delay={delay} direction="left" distance={20}>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 40,
          padding: '16px 24px',
          borderBottom: `1px solid ${c.border}`,
          width: 1160,
        }}
      >
        <div style={{display: 'flex', alignItems: 'center', gap: 16}}>
          <span style={{color, fontSize: 26, fontFamily: fonts.mono}}>{tone === 'dim' ? '–' : '✓'}</span>
          <span style={{fontSize: 27}}>{label}</span>
        </div>
        <div style={{fontFamily: fonts.mono, fontSize: 24, color}}>{value}</div>
      </div>
    </Reveal>
  );
};
