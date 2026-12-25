import { Swipe } from '../core/swipe.ts';
import { calm, Spring } from './spring.ts';

/** Everything that moves on the cord. It only runs while something moves. */
export class Motion {
  readonly place: Spring;
  readonly swing = new Spring(0, 90, 0.2);
  /** The beads' way in, and the light that runs out at the end of a set, from 0 to 1. */
  entered = calm.matches ? 1 : 0;
  flood = 1;
  private floodLength = 0.75;
  private total: number;
  private swipe: Swipe | null = null;
  private frame = 0;
  private last = 0;
  private slow = 0;
  private readonly draw: () => void;

  constructor(total: number, draw: () => void) {
    this.total = total;
    this.place = new Spring(total);
    this.draw = draw;
  }

  get value() {
    return this.place.value + (this.swipe ? this.swipe.shown - (this.swipe.step ?? 0) : 0);
  }

  follow(total: number, jump = false) {
    this.total = total;
    if (jump) this.place.jump(total);
    // A reset runs the beads back in one sweep instead of a snap.
    else if (Math.abs(total - this.place.value) > 4) this.place.aim(total, 45, 1);
    else this.place.aim(total, 520, 0.68);
    this.wake();
  }

  nudge(force: number) {
    if (calm.matches) return;
    this.swing.kick(force * 5);
    this.wake();
  }

  shine(seconds: number) {
    if (calm.matches) return;
    this.flood = 0;
    this.floodLength = seconds;
    this.wake();
  }

  grab() {
    this.swipe = new Swipe(this.total > 0);
  }

  /** Returns 1 or -1 when the bead slips past the thumb, and 0 when there is none to take back. */
  drag(beads: number) {
    const step = this.accept(this.swipe?.move(beads) ?? null);
    this.wake();
    return step;
  }

  /** Lets the bead go at the finger's speed, in beads a second. */
  release(velocity: number) {
    const step = this.accept(this.swipe?.lift(velocity) ?? null);
    this.cancel();
    this.place.kick(Math.max(-12, Math.min(12, velocity)));
    return step;
  }

  cancel() {
    this.place.value = this.value;
    this.swipe = null;
    this.wake();
  }

  /** The total is about to follow, so the beads already stand one further. */
  private accept(step: 1 | -1 | 0 | null) {
    if (step) {
      this.place.value += step;
      this.total += step;
      this.place.aim(this.total, 520, 0.68);
    }
    return step;
  }

  wake() {
    if (this.frame) return;
    this.last = 0;
    this.frame = requestAnimationFrame(this.tick);
  }

  private tick = (now: number) => {
    // The first frame already moves, or a bead would stop for a moment when a finger lets go.
    const seconds = this.last ? (now - this.last) / 1000 : 1 / 90;
    this.last = now;
    this.place.step(seconds);
    this.swing.step(seconds);
    // A phone that cannot keep up with the way in gets the beads at once.
    if (this.entered < 1 && seconds > 0.09 && ++this.slow > 1) this.entered = 1;
    this.entered = Math.min(1, this.entered + Math.min(seconds, 0.05) / 0.95);
    this.flood = Math.min(1, this.flood + seconds / this.floodLength);
    this.draw();
    const resting = this.place.resting && this.swing.resting && this.entered === 1 && this.flood === 1;
    this.frame = resting ? 0 : requestAnimationFrame(this.tick);
  };
}
