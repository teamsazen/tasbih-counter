// The counting rules of the apps. Keep them the same as android/core and ios/TasbihCore.

export interface Phase { arabic: string; latin: string; meaning: string; target: number | null }
export interface Dhikr { id: string; name: string; phases: Phase[] }
export type Signal = 'tick' | 'set' | 'complete';
export interface Position { phase: number; count: number; target: number | null; rounds: number; complete: boolean }

/** A plain count signals after every lap of this many. */
export const LAP = 33;
/** Set signals this close to the end are dropped, so 99 and 100 don't blur together. */
const QUIET_BEFORE_END = 3;

export function round(dhikr: Dhikr): number | null {
  let sum = 0;
  for (const phase of dhikr.phases) {
    if (phase.target === null) return null;
    sum += phase.target;
  }
  return sum;
}

/** Where a running total sits inside a dhikr. */
export function position(dhikr: Dhikr, total: number): Position {
  const size = round(dhikr);
  if (size === null) return { phase: 0, count: total, target: null, rounds: 0, complete: false };
  if (total === 0) return { phase: 0, count: 0, target: dhikr.phases[0].target, rounds: 0, complete: false };
  const inRound = ((total - 1) % size) + 1;
  const rounds = Math.floor(total / size);
  if (inRound === size) {
    const last = dhikr.phases.length - 1;
    const target = dhikr.phases[last].target!;
    return { phase: last, count: target, target, rounds, complete: true };
  }
  let before = 0;
  for (const [phase, { target }] of dhikr.phases.entries()) {
    if (inRound < before + target!) return { phase, count: inRound - before, target, rounds, complete: false };
    before += target!;
  }
  throw new Error('unreachable');
}

/** The signal for the count that brought the total here. */
export function signal(dhikr: Dhikr, total: number): Signal {
  if (total <= 0) return 'tick';
  const size = round(dhikr);
  if (size === null) return total % LAP === 0 ? 'set' : 'tick';
  const inRound = ((total - 1) % size) + 1;
  if (inRound === size) return 'complete';
  if (dhikr.phases.length > 1) {
    let edge = 0;
    return dhikr.phases.some(({ target }) => (edge += target!) === inRound) ? 'set' : 'tick';
  }
  return inRound % LAP === 0 && size - inRound > QUIET_BEFORE_END ? 'set' : 'tick';
}

/** Which of the three stops (33, 66 and 100) this count is, or null between them. */
export function stop(dhikr: Dhikr, total: number): 0 | 1 | 2 | null {
  const size = round(dhikr);
  const inRound = size === null ? total : ((total - 1) % size) + 1;
  switch (signal(dhikr, total)) {
    case 'tick': return null;
    case 'complete': return inRound === LAP ? 0 : inRound === LAP * 2 ? 1 : 2;
    case 'set': {
      const nth = dhikr.phases.length > 1 ? position(dhikr, total).phase : inRound / LAP;
      return ((nth - 1) % 3) as 0 | 1 | 2;
    }
  }
}
