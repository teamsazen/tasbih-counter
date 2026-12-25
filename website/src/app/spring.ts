/** A weight on a spring. It can be moved, kicked and aimed again at any moment. */
export class Spring {
  value: number;
  goal: number;
  private velocity = 0;
  private stiffness: number;
  private damping: number;

  constructor(start: number, stiffness = 520, damping = 0.68) {
    this.value = this.goal = start;
    this.stiffness = stiffness;
    this.damping = damping;
  }

  aim(goal: number, stiffness = this.stiffness, damping = this.damping) {
    this.goal = goal;
    this.stiffness = stiffness;
    this.damping = damping;
  }

  jump(to: number) {
    this.value = this.goal = to;
    this.velocity = 0;
  }

  kick(speed: number) {
    this.velocity += speed;
  }

  get resting() {
    return this.value === this.goal && this.velocity === 0;
  }

  step(seconds: number) {
    const friction = 2 * this.damping * Math.sqrt(this.stiffness);
    for (let left = Math.min(seconds, 0.05); left > 0; left -= 1 / 480) {
      const dt = Math.min(left, 1 / 480);
      this.velocity += (-this.stiffness * (this.value - this.goal) - friction * this.velocity) * dt;
      this.value += this.velocity * dt;
    }
    if (Math.abs(this.value - this.goal) < 0.001 && Math.abs(this.velocity) < 0.02) this.jump(this.goal);
  }
}

export const calm = matchMedia('(prefers-reduced-motion: reduce)');
