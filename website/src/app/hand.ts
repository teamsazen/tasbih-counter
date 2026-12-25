import type { Signal } from '../core/counter.ts';
import { pattern } from '../core/feel.ts';
import { state } from './store.ts';

export const canVibrate = 'vibrate' in navigator && matchMedia('(pointer: coarse)').matches;

let busyUntil = 0;
/** Ticks stay quiet until a set or complete signal has finished, because a new one would replace it. */
export function vibrate(signal: Signal) {
  if (!state.vibration || !canVibrate) return;
  const now = performance.now();
  if (signal === 'tick' && now < busyUntil) return;
  const beat = pattern(signal);
  busyUntil = signal === 'tick' ? 0 : now + beat.reduce((sum, ms) => sum + ms, 0);
  navigator.vibrate(beat);
}

/** Small touches for buttons, undo and an empty cord. */
export function touch(...beat: number[]) {
  if (state.vibration && canVibrate && performance.now() >= busyUntil) navigator.vibrate(beat);
}

let audio: AudioContext | undefined;
const sounds: Partial<Record<Signal, AudioBuffer>> = {};
const files: Record<Signal, string> = { tick: 'bead', set: 'set-done', complete: 'complete' };

/** Nothing is loaded before somebody wants sound. Browsers only allow it from a tap. */
export function loadSounds() {
  if (audio) { void audio.resume(); return; }
  const context = (audio = new AudioContext());
  for (const [signal, file] of Object.entries(files)) {
    fetch(`/sounds/${file}.m4a`).then(response => response.arrayBuffer()).then(data => context.decodeAudioData(data))
      .then(buffer => { sounds[signal as Signal] = buffer; }).catch(() => {});
  }
}

export function play(signal: Signal) {
  if (!state.sound) return;
  loadSounds();
  const start = (buffer: AudioBuffer | undefined, volume: number, rate = 1) => {
    if (!buffer || !audio) return;
    const source = new AudioBufferSourceNode(audio, { buffer, playbackRate: rate });
    source.connect(new GainNode(audio, { gain: volume })).connect(audio.destination);
    source.start();
  };
  // No two beads sound exactly alike.
  start(sounds.tick, 0.6, 0.94 + Math.random() * 0.12);
  if (signal !== 'tick') start(sounds[signal], 0.55);
}

let lock: WakeLockSentinel | null = null;
let idle = 0;
/** The screen stays on while you count, and for two minutes after the last one. */
export async function stayAwake() {
  if (!state.awake || !('wakeLock' in navigator)) return;
  clearTimeout(idle);
  idle = window.setTimeout(() => { void lock?.release(); lock = null; }, 120_000);
  if (lock && !lock.released) return;
  lock = await navigator.wakeLock.request('screen').catch(() => null);
}
