import { type Dhikr, signal } from '../core/counter.ts';
import type { Motion } from './motion.ts';

/** The thumb's place on the screen, and how far a bead goes to pass it, in beads. */
const THUMB = 0.7;
const GAP = 1.5;
export const VARIANTS = 5;

export interface Colors { ink: string; accent: string; shade: string; brass: string[] }

/** The bead's size for a screen, in CSS pixels. */
export const beadSize = (width: number, height: number) =>
  Math.min(78 + Math.max(0, width - 420) * 0.035, 108, Math.max(44, height * 0.125));

/** How far a finger takes one bead. */
export const travel = (width: number, height: number) => beadSize(width, height) * GAP;

const settle = (t: number) => (t >= 1 ? 1 : 1 - Math.exp(-6 * t) * Math.cos(7 * t) * (1 - t * t * t));

/** The line of a hanging cord, measured along its length from its lowest point. */
function curve(x: number, y: number, half: number, sag: number) {
  const STEPS = 60;
  const lengths = [0];
  for (let i = 1; i <= STEPS; i++) {
    const [a, b] = [(i - 1) / STEPS, i / STEPS];
    lengths.push(lengths[i - 1] + Math.hypot(half / STEPS, sag * (b * b - a * a)));
  }
  const length = lengths[STEPS];
  const side = (distance: number) => {
    const along = Math.abs(distance);
    let i = 1;
    while (i < STEPS && lengths[i] < along) i++;
    const out = along > length ? half + along - length : (half * (i - 1 + (along - lengths[i - 1]) / (lengths[i] - lengths[i - 1]))) / STEPS;
    return Math.sign(distance) * out;
  };
  return {
    length,
    point(distance: number): [number, number] {
      const out = side(distance);
      return [x + out, y - sag * (out / half) ** 2];
    },
    angle: (distance: number) => Math.atan((-2 * sag * side(distance)) / (half * half)),
  };
}

let shadow: HTMLCanvasElement | undefined;
let shadowOf = '';
/** One soft shadow, drawn again only when the colours change. */
function softShadow(color: string) {
  if (shadow && shadowOf === color) return shadow;
  shadow = Object.assign(document.createElement('canvas'), { width: 128, height: 128 });
  shadowOf = color;
  const context = shadow.getContext('2d')!;
  const light = context.createRadialGradient(64, 64, 0, 64, 64, 64);
  for (let i = 0; i <= 8; i++) {
    const a = 1 - i / 8;
    light.addColorStop(i / 8, `rgb(0 0 0 / ${a * a * (3 - 2 * a)})`);
  }
  context.fillStyle = light;
  context.fillRect(0, 0, 128, 128);
  context.globalCompositeOperation = 'source-in';
  context.fillStyle = color;
  context.fillRect(0, 0, 128, 128);
  return shadow;
}

/** Beads wait on the right, pass the thumb at the lowest point, and rest on the left. */
export function drawDrape(
  context: CanvasRenderingContext2D, width: number, height: number,
  dhikr: Dhikr, motion: Motion, atlas: HTMLImageElement | null, colors: Colors,
) {
  context.clearRect(0, 0, width, height);
  const near = beadSize(width, height);
  const { value } = motion;
  const swing = motion.swing.value;
  // On the way in the cord is let down from above and settles into its curve.
  const lift = 1 - settle(motion.entered);
  const x = width / 2 + swing * 5;
  const y = height * (THUMB - 0.5 * lift) + Math.abs(swing) * 5;
  const cord = curve(x, y, width * 0.56, height * 0.19 * (1 - 0.6 * lift) + Math.abs(swing) * 5);
  // On a wide screen the beads get smaller more slowly, so they still reach the sides.
  const depth = Math.max(7, (cord.length / near) * 1.6);

  if (motion.flood < 1) {
    // A set sends one ring of light out from the thumb.
    const t = motion.flood;
    context.globalAlpha = 0.22 * (1 - t);
    context.fillStyle = colors.accent;
    context.beginPath();
    context.arc(width / 2, height * THUMB, Math.max(width, height) * 0.95 * (1 - (1 - t) ** 2), 0, Math.PI * 2);
    context.fill();
  }

  context.globalAlpha = 0.55;
  context.strokeStyle = colors.ink;
  context.lineWidth = 2.5;
  context.beginPath();
  for (let i = -40; i <= 40; i++) context.lineTo(...cord.point((cord.length * i) / 40));
  context.stroke();
  context.globalAlpha = 1;

  const length = (beads: number) => depth * (1 - Math.exp(-beads / depth));
  const offset = (distance: number) =>
    distance >= 0 ? GAP / 2 + length(distance)
      : distance <= -1 ? -GAP / 2 - length(-distance - 1)
        // Even, so the bead stays exactly under the finger.
        : GAP / 2 + GAP * distance;

  const bead = (index: number) => {
    if (index < 0) return;
    const distance = index - value;
    const along = near * offset(distance);
    if (Math.abs(along) > cord.length + near) return;
    const size = near * Math.exp(-Math.max(0, distance, -distance - 1) / depth);
    const [cx, cy] = cord.point(along);
    context.globalAlpha = 0.42;
    const spread = size * 1.35;
    context.drawImage(softShadow(colors.shade), cx + size * 0.13 - spread / 2, cy + size * 0.2 - spread / 2, spread, spread);
    context.globalAlpha = 1;
    if (atlas) {
      const variant = (index * 7 + Math.floor(index / 5)) % VARIANTS;
      const cut = atlas.naturalHeight;
      context.drawImage(atlas, variant * cut, 0, cut, cut, cx - size / 2, cy - size / 2, size, size);
    } else {
      context.fillStyle = colors.ink;
      context.beginPath();
      context.arc(cx, cy, size / 2, 0, Math.PI * 2);
      context.fill();
    }

    // Brass collars mark the end of a set, so the eye can find it too.
    const mark = signal(dhikr, index + 1);
    if (mark === 'tick') return;
    const wide = size * (mark === 'complete' ? 0.86 : 0.62);
    for (let ring = 0; ring < (mark === 'complete' ? 2 : 1); ring++) {
      const spot = along + size / 2 + ring * size * 0.12;
      const w = ring ? wide * 0.6 : wide;
      const h = size * 0.11;
      context.save();
      context.translate(...cord.point(spot));
      context.rotate(cord.angle(spot) + Math.PI / 2);
      const bar = (color: string, left: number, top: number, barWidth: number, barHeight: number) => {
        context.fillStyle = color;
        context.beginPath();
        context.roundRect(left, top, barWidth, barHeight, barHeight / 2);
        context.fill();
      };
      bar(colors.brass[2], -w / 2, -h / 2 + h * 0.14, w, h);
      bar(colors.brass[0], -w / 2, -h / 2, w, h);
      bar(colors.brass[1], -w / 2 + w * 0.14, -h / 2 + h * 0.18, w * 0.4, h * 0.24);
      context.restore();
    }
  };

  // Far beads first, so the near ones lie over them.
  const nearest = Math.round(value);
  for (let away = Math.ceil(depth * 1.3); away >= 0; away--) {
    bead(nearest - 1 - away);
    bead(nearest + away);
  }
}
