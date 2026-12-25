import { type Dhikr, position, type Position } from '../core/counter.ts';
import { dayNumber } from '../core/days.ts';
import { dhikrs } from '../data/dhikr.ts';

export interface Own { id: string; name: string; arabic: string; target: number | null }
export interface State {
  current: string;
  totals: Record<string, number>;
  days: Record<number, Record<string, number>>;
  own: Own[];
  beads: string;
  theme: 'auto' | 'light' | 'dark';
  vibration: boolean;
  /** Stops that feel like any other count. */
  quiet: number[];
  sound: boolean;
  awake: boolean;
}

const KEY = 'tasbih';
const fresh = (): State => ({
  current: dhikrs[0].id, totals: {}, days: {}, own: [], beads: 'onyx', theme: 'auto', vibration: true, quiet: [], sound: false, awake: true,
});

function read(): State {
  try {
    return { ...fresh(), ...JSON.parse(localStorage.getItem(KEY) ?? '{}') };
  } catch {
    return fresh();
  }
}

export let state = read();
let saves = true;
const listeners = new Set<() => void>();
export const onChange = (listener: () => void) => listeners.add(listener);

export function change(edit: (state: State) => void) {
  // Another tab may have counted in the meantime.
  if (saves) state = read();
  edit(state);
  try {
    localStorage.setItem(KEY, JSON.stringify(state));
  } catch {
    // Private windows can refuse. The count then lasts as long as the page.
    saves = false;
  }
  listeners.forEach(listener => listener());
}

addEventListener('storage', event => {
  if (event.key !== KEY) return;
  state = read();
  listeners.forEach(listener => listener());
});

const ownDhikr = ({ id, name, arabic, target }: Own): Dhikr => ({ id, name, phases: [{ arabic, latin: name, meaning: '', target }] });
export const all = (): Dhikr[] => [...dhikrs, ...state.own.map(ownDhikr)];
export const find = (id: string) => all().find(dhikr => dhikr.id === id);

export const total = (id: string) => state.totals[id] ?? 0;
export const at = (dhikr: Dhikr): Position => position(dhikr, total(dhikr.id));

export function add(id: string, by: 1 | -1) {
  change(s => {
    s.totals[id] = Math.max(0, (s.totals[id] ?? 0) + by);
    const day = (s.days[dayNumber()] ??= {});
    day[id] = Math.max(0, (day[id] ?? 0) + by);
  });
}

export const onDay = (day: number) => Object.values(state.days[day] ?? {}).reduce((sum, n) => sum + n, 0);
