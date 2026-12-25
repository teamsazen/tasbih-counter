import type { Position } from '../core/counter.ts';
import { calm, Spring } from './spring.ts';

/**
 * A number on wheels, like an old tally clicker. Inside a phrase the wheels turn.
 * Between phrases the old number finishes on its target and leaves while a zero arrives.
 */
export class Tally {
  private readonly host: HTMLElement;
  private wheels!: HTMLElement;
  private places: { box: HTMLElement; now: HTMLElement; next: HTMLElement }[] = [];
  private spring = new Spring(0, 600, 0.8);
  private stage = NaN;
  private target: number | null = null;
  private frame = 0;
  private last = 0;

  constructor(host: HTMLElement) {
    this.host = host;
  }

  show(position: Position, phases: number, jump = false) {
    const stage = (position.complete ? position.rounds - 1 : position.rounds) * phases + position.phase;
    if (jump || Number.isNaN(this.stage)) { this.host.replaceChildren(); this.build(position.count); }
    else if (stage !== this.stage) {
      const up = stage > this.stage ? 1 : -1;
      if (up > 0 && this.target !== null) { this.spring.jump(this.target); this.paint(); }
      const old = this.wheels;
      const still = calm.matches;
      old.animate({ opacity: [1, 0], transform: ['none', still ? 'none' : `translateY(${-up * 40}%) scale(.9)`] }, { duration: 300, easing: 'ease-in', fill: 'forwards' })
        .finished.then(() => old.remove());
      this.build(up > 0 ? 0 : position.count);
      this.wheels.animate({ opacity: [0, 1], transform: [still ? 'none' : `translateY(${up * 40}%) scale(.8)`, 'none'] }, { duration: 420, delay: 80, easing: 'cubic-bezier(.2,.9,.3,1)', fill: 'backwards' });
    }
    this.stage = stage;
    this.target = position.target;
    if (calm.matches) { this.spring.jump(position.count); this.paint(); return; }
    const far = Math.abs(position.count - this.spring.value) > 4;
    this.spring.aim(position.count, far ? 45 : 600, far ? 1 : 0.8);
    if (!this.frame) { this.last = 0; this.frame = requestAnimationFrame(this.tick); }
  }

  private build(count: number) {
    this.wheels = document.createElement('span');
    this.wheels.className = 'wheels';
    this.places = [];
    // Only the number that is leaving may still be there.
    while (this.host.childElementCount > 1) this.host.firstElementChild!.remove();
    this.host.append(this.wheels);
    this.spring.jump(count);
    this.paint();
  }

  private tick = (now: number) => {
    this.spring.step(this.last ? (now - this.last) / 1000 : 1 / 90);
    this.last = now;
    this.paint();
    this.frame = this.spring.resting ? 0 : requestAnimationFrame(this.tick);
  };

  private paint() {
    const value = Math.max(0, this.spring.value);
    const digits = String(Math.ceil(value)).length;
    while (this.places.length < digits) {
      const box = document.createElement('span');
      const now = document.createElement('i');
      const next = document.createElement('i');
      box.append(now, next);
      this.wheels.prepend(box);
      this.places.push({ box, now, next });
    }
    this.places.forEach(({ box, now, next }, place) => {
      const unit = 10 ** place;
      const shown = place === 0 ? 1 : Math.max(0, Math.min(1, value - (unit - 1)));
      box.style.display = shown > 0 ? '' : 'none';
      // A new place opens up from the middle, so the number stays centred.
      box.style.marginInline = `${(shown - 1) / 2}ch`;
      if (!shown) return;
      // Higher wheels only turn when the ones below roll over.
      const roll = place === 0 ? value % 1 : Math.max(0, Math.min(1, (value % unit) - (unit - 1)));
      const digit = Math.floor(value / unit) % 10;
      this.digit(now, digit, roll, shown);
      this.digit(next, (digit + 1) % 10, roll - 1, shown);
    });
  }

  private digit(element: HTMLElement, digit: number, offset: number, shown: number) {
    if (element.textContent !== `${digit}`) element.textContent = `${digit}`;
    element.style.transform = `translateY(${-offset * 72}%)`;
    element.style.opacity = `${Math.max(0, 1 - Math.abs(offset) * 1.8) * shown}`;
  }
}
