/** Travel before a touch becomes a swipe, and before it is no longer a tap. */
const SLOP = 10;
const TAP_REACH = 24;

interface Finger { startX: number; startY: number; x: number; time: number; speed: number }
interface Hand {
  /** How far a finger takes one bead, in pixels. */
  travel(): number;
  tap(): void;
  grab(): void;
  drag(beads: number): void;
  release(beadsPerSecond: number): void;
  cancel(): void;
}

/** A tap counts as the finger lifts, and two thumbs can take turns. Only one finger swipes. */
export function listen(surface: HTMLElement, hand: Hand) {
  const fingers = new Map<number, Finger>();
  let swiper: number | null = null;

  surface.addEventListener('pointerdown', event => {
    if (event.button !== 0) return;
    surface.setPointerCapture(event.pointerId);
    fingers.set(event.pointerId, { startX: event.clientX, startY: event.clientY, x: event.clientX, time: event.timeStamp, speed: 0 });
  });

  surface.addEventListener('pointermove', event => {
    const finger = fingers.get(event.pointerId);
    if (!finger) return;
    const distance = event.clientX - finger.x;
    const passed = (event.timeStamp - finger.time) / 1000;
    if (passed > 0) {
      // Evens out the jumps between single touches.
      finger.speed += (distance / passed - finger.speed) * Math.min(1, passed / 0.03);
      finger.time = event.timeStamp;
    }
    finger.x = event.clientX;
    if (event.pointerId === swiper) hand.drag(-distance / hand.travel());
    else if (swiper === null && Math.abs(event.clientX - finger.startX) >= SLOP) {
      swiper = event.pointerId;
      hand.grab();
    }
  });

  surface.addEventListener('pointerup', event => {
    const finger = fingers.get(event.pointerId);
    if (!finger) return;
    fingers.delete(event.pointerId);
    if (event.pointerId === swiper) {
      swiper = null;
      // A finger that stood still before it lifted has no speed left.
      const speed = event.timeStamp - finger.time > 80 ? 0 : finger.speed;
      hand.release(-speed / hand.travel());
    } else if (Math.hypot(event.clientX - finger.startX, event.clientY - finger.startY) < TAP_REACH) hand.tap();
  });

  // The browser took the touch over, for example to scroll.
  surface.addEventListener('pointercancel', event => {
    fingers.delete(event.pointerId);
    if (event.pointerId !== swiper) return;
    swiper = null;
    hand.cancel();
  });
}
