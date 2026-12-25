import assert from 'node:assert/strict';
import { test } from 'node:test';
import { position, signal, stop, type Dhikr } from '../src/core/counter.ts';
import { Swipe } from '../src/core/swipe.ts';
import { dayNumber, longest, streak } from '../src/core/days.ts';

const phase = (target: number | null) => ({ arabic: '', latin: '', meaning: '', target });
const dhikr = (...targets: (number | null)[]): Dhikr => ({ id: 'x', name: '', phases: targets.map(phase) });
const fatimah = dhikr(33, 33, 34);
const signals = (d: Dhikr, to: number, kind: string) =>
  Array.from({ length: to }, (_, i) => i + 1).filter(n => signal(d, n) === kind);

test('fatimah moves on by itself', () => {
  assert.deepEqual(signals(fatimah, 200, 'set'), [33, 66, 133, 166]);
  assert.deepEqual(signals(fatimah, 200, 'complete'), [100, 200]);
  assert.equal(position(fatimah, 32).count, 32);
  assert.deepEqual(position(fatimah, 33), { phase: 1, count: 0, target: 33, rounds: 0, complete: false });
  assert.deepEqual(position(fatimah, 100), { phase: 2, count: 34, target: 34, rounds: 1, complete: true });
  assert.deepEqual(position(fatimah, 101), { phase: 0, count: 1, target: 33, rounds: 1, complete: false });
});

test('a hundred stops at 33 and 66, and is quiet at 99', () => {
  assert.deepEqual(signals(dhikr(100), 100, 'set'), [33, 66]);
  assert.deepEqual([33, 66, 99, 100].map(n => stop(dhikr(100), n)), [0, 1, null, 2]);
  assert.deepEqual([33, 66, 100].map(n => stop(fatimah, n)), [0, 1, 2]);
  assert.equal(stop(dhikr(33), 33), 0);
});

test('a free count has no end', () => {
  assert.deepEqual(signals(dhikr(null), 100, 'set'), [33, 66, 99]);
  assert.deepEqual(signals(dhikr(null), 1000, 'complete'), []);
  assert.equal(position(dhikr(null), 1234).count, 1234);
});

test('a long swipe moves one bead', () => {
  const swipe = new Swipe(true);
  const steps = Array.from({ length: 100 }, () => swipe.move(0.1)).filter(s => s !== null);
  assert.deepEqual(steps, [1]);
  assert.equal(swipe.lift(50), null);
  assert.ok(swipe.shown > 1 && swipe.shown < 1.34);
});

test('back takes one back, and nothing below zero', () => {
  assert.equal(new Swipe(true).move(-0.6), -1);
  assert.equal(new Swipe(false).move(-0.6), 0);
});

test('a short flick counts, a slow one does not', () => {
  const flick = (velocity: number) => { const s = new Swipe(true); s.move(0.2); return s.lift(velocity); };
  assert.equal(flick(6), 1);
  assert.equal(flick(0.5), null);
});

test('days', () => {
  assert.equal(dayNumber(new Date(2026, 11, 24, 23, 59)), 20811);
  assert.equal(dayNumber(new Date(2026, 11, 25, 0, 1)), 20812);
  assert.equal(streak(new Set([7, 8, 9]), 10), 3);
  assert.equal(streak(new Set([7, 8]), 10), 0);
  assert.equal(longest(new Set([1, 2, 3, 7, 8])), 3);
});
