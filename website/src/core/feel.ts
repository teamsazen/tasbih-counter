import type { Signal } from './counter.ts';

/** The apps' signals as milliseconds and strength. Each pulse swells and falls. */
export const shapes: Record<Signal, [ms: number, strength: number][]> = {
  tick: [[14, 150]],
  set: [[20, 120], [70, 225], [25, 90], [95, 0], [20, 120], [70, 225], [25, 90]],
  complete: [[45, 110], [190, 255], [55, 100], [130, 0], [45, 110], [190, 255], [55, 100], [130, 0], [45, 110], [290, 255], [70, 130], [70, 60]],
};

export const length = (signal: Signal) => shapes[signal].reduce((sum, [ms]) => sum + ms, 0);

/** Browsers only know on and off, so the parts of a pulse become one. */
export function pattern(signal: Signal): number[] {
  if (signal === 'tick') return [18];
  const out = [0];
  let on = true;
  for (const [ms, strength] of shapes[signal]) {
    if (strength > 0 !== on) { on = !on; out.push(0); }
    out[out.length - 1] += ms;
  }
  return out;
}
