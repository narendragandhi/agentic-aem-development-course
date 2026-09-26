import {loadFont as loadInter} from '@remotion/google-fonts/Inter';
import {loadFont as loadMono} from '@remotion/google-fonts/JetBrainsMono';

const inter = loadInter('normal', {weights: ['400', '600', '700'], subsets: ['latin']});
const mono = loadMono('normal', {weights: ['400', '500'], subsets: ['latin']});

export const fonts = {
  sans: inter.fontFamily,
  mono: mono.fontFamily,
};

/** Brand-neutral dark palette. Deliberately not Adobe's colours. */
export const c = {
  bg: '#0B0E14',
  bgDeep: '#070910',
  surface: '#151A24',
  surfaceHi: '#1C2331',
  border: '#232B3A',
  text: '#E6EAF2',
  muted: '#8C97AB',
  dim: '#5C6779',
  accent: '#4C8DFF',
  accentDim: '#2A5BB0',
  ok: '#3FBF7F',
  warn: '#E8B33C',
  danger: '#E5484D',
  violet: '#9B7BFF',
};

export const FPS = 30;
export const W = 1920;
export const H = 1080;
