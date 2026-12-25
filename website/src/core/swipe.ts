/** Half a bead of travel takes it past the thumb. */
const EDGE = 0.5;
/** How long a flick would have gone on, in seconds. */
const GLIDE = 0.12;
/** Gives less and less, up to a third of a bead. */
const resist = (over: number) => over / (1 + 3 * over);

/** One swipe moves one bead, however far or fast the finger goes. Everything is in beads. */
export class Swipe {
  private travel = 0;
  private readonly canGoBack: boolean;
  /** The bead this swipe moved: 1, -1, or 0 when there was none to take back. */
  step: 1 | -1 | 0 | null = null;

  constructor(canGoBack: boolean) {
    this.canGoBack = canGoBack;
  }

  /** How far the beads have moved since the swipe began. */
  get shown(): number {
    const low = this.canGoBack && this.step !== 1 ? -1 : 0;
    const high = this.step === -1 ? 0 : 1;
    if (this.travel > high) return high + resist(this.travel - high);
    if (this.travel < low) return low - resist(low - this.travel);
    return this.travel;
  }

  /** Follows the finger. Returns the step at the moment the bead slips past, once in a swipe. */
  move(by: number) {
    this.travel += by;
    return this.settle(this.travel);
  }

  /** A short flick counts too, if that is where it was going. */
  lift(velocity: number) {
    return this.settle(this.travel + velocity * GLIDE);
  }

  private settle(place: number) {
    if (this.step !== null || Math.abs(place) < EDGE || place * this.travel <= 0) return null;
    return (this.step = place > 0 ? 1 : this.canGoBack ? -1 : 0);
  }
}
