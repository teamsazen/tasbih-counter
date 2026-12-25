// Paints the beads: the same lit spheres as BeadPainter.kt in the Android app.
// Run with `npm run beads` after changing a stone. Each file holds five beads in a row.
import sharp from 'sharp';

const SIZE = 256;
const VARIANTS = 5;
type Rgb = number[];
interface Stone { glow: number; inner: Rgb; gloss: number; shine: number; pattern: (x: number, y: number, z: number, s: number) => Rgb }

const L = [-0.46, -0.62, 0.635];
const H = [-0.254, -0.343, 0.904];
const { abs, max, min, sqrt, sin, floor } = Math;
const clamp = (v: number) => min(1, max(0, v));
const rgb = (hex: number): Rgb => [(hex >> 16 & 255) / 255, (hex >> 8 & 255) / 255, (hex & 255) / 255];
const mix = (a: Rgb, b: Rgb, t: number): Rgb => a.map((v, i) => v + (b[i] - v) * clamp(t));
const smooth = (from: number, to: number, v: number) => { const t = clamp((v - from) / (to - from)); return t * t * (3 - 2 * t); };
const ease = (t: number) => t * t * (3 - 2 * t);

function hash(x: number, y: number, z: number) {
  let h = (Math.imul(x, 374761393) + Math.imul(y, 668265263) + Math.imul(z, 1274126177)) | 0;
  h = Math.imul(h ^ (h >>> 13), 1103515245);
  return ((h ^ (h >>> 16)) & 0xffff) / 65535;
}
function noise(x: number, y: number, z: number) {
  const ix = floor(x), iy = floor(y), iz = floor(z);
  const fx = ease(x - ix), fy = ease(y - iy), fz = ease(z - iz);
  const row = (j: number, k: number) => { const a = hash(ix, iy + j, iz + k); return a + (hash(ix + 1, iy + j, iz + k) - a) * fx; };
  const face = (k: number) => { const a = row(0, k); return a + (row(1, k) - a) * fy; };
  const a = face(0);
  return a + (face(1) - a) * fz;
}
function fbm(x: number, y: number, z: number) {
  const v = noise(x, y, z) * 0.55 + noise(x * 2.1, y * 2.1, z * 2.1) * 0.29 + noise(x * 4.3, y * 4.3, z * 4.3) * 0.16;
  return clamp((v - 0.5) * 1.5 + 0.5);
}
const onyx = (stone: Rgb, vein: Rgb, shine: number): Stone => ({
  glow: 0, inner: rgb(0), gloss: 130, shine,
  pattern: (x, y, z, s) => {
    const line = y * 0.92 + x * 0.38 + (fbm(x + s, y, z) - 0.5) * 0.35 + (((s * 3.1) % 1) - 0.5) * 0.9;
    return mix(stone, vein, smooth(0.05, 0.02, abs(line)) * 0.85);
  },
});

/** The number seeds the pattern. */
const stones: Record<string, [number, Stone]> = {
  onyx: [0, onyx(rgb(0x17171c), rgb(0xd9d2c6), 1)],
  'onyx-white': [0, onyx(rgb(0xededf0), rgb(0x26262c), 0.5)],
  jade: [1, { glow: 0.42, inner: rgb(0x8fe3b4), gloss: 70, shine: 0.85, pattern: (x, y, z, s) =>
    mix(rgb(0x1e7f55), rgb(0x79c79d), fbm(x * 1.7 + s, y * 1.7, z * 1.7) ** 1.4) }],
  amber: [2, { glow: 0.95, inner: rgb(0xffb43a), gloss: 90, shine: 0.95, pattern: (x, y, z, s) => {
    const cloud = fbm(x * 1.5 + s, y * 1.5, z * 1.5 + s);
    const fleck = smooth(0.7, 0.8, fbm(x * 6 + s, y * 6, z * 6));
    return mix(mix(rgb(0xb24a05), rgb(0xf09a1e), cloud), rgb(0xffe09a), fleck * 0.55);
  } }],
  carnelian: [3, { glow: 0.7, inner: rgb(0xff6a3a), gloss: 90, shine: 0.9, pattern: (x, y, z, s) =>
    mix(rgb(0x97200e), rgb(0xd84a26), (0.5 + 0.5 * sin((y * 1.2 + x * 0.5 + fbm(x + s, y, z) * 1.6) * 7 + s)) * 0.75) }],
  turquoise: [4, { glow: 0.08, inner: rgb(0x9af0ea), gloss: 45, shine: 0.6, pattern: (x, y, z, s) => {
    const vein = smooth(0.035, 0.008, abs(fbm(x * 1.9 + s, y * 1.9, z * 1.9 + s) - 0.5));
    return mix(mix(rgb(0x139a9c), rgb(0x4cc7c2), fbm(x * 2.4, y * 2.4 + s, z * 2.4)), rgb(0x3f2a1c), vein * 0.8);
  } }],
  olive: [5, { glow: 0, inner: rgb(0), gloss: 16, shine: 0.22, pattern: (x, y, z, s) => {
    const warp = fbm(x * 1.1 + s, y * 0.5, z * 1.1) * 1.3;
    const ring = 0.5 + 0.5 * sin((sqrt((x + 0.7) ** 2 + (z - 0.3) ** 2) + warp) * 16);
    return mix(mix(rgb(0x7e5126), rgb(0xd3a663), ring), rgb(0x55330f), smooth(0.62, 0.78, fbm(x * 11 + s, y * 2.2, z * 11)) * 0.5);
  } }],
  rose: [6, { glow: 0.5, inner: rgb(0xffd9e2), gloss: 80, shine: 0.85, pattern: (x, y, z, s) =>
    mix(rgb(0xd0708b), rgb(0xf7c6d2), fbm(x * 1.6 + s, y * 1.6, z * 1.6) ** 1.2) }],
  lapis: [7, { glow: 0.1, inner: rgb(0x6f8df2), gloss: 60, shine: 0.75, pattern: (x, y, z, s) => {
    const blue = mix(rgb(0x142a8c), rgb(0x3e63d8), fbm(x * 2.2 + s, y * 2.2, z * 2.2));
    const calcite = smooth(0.66, 0.8, fbm(x * 2.8, y * 2.8 + s, z * 2.8));
    return mix(mix(blue, rgb(0xb9c6ee), calcite * 0.5), rgb(0xe9c35b), smooth(0.72, 0.78, fbm(x * 9 + s, y * 9, z * 9)));
  } }],
};

for (const [name, [order, stone]] of Object.entries(stones)) {
  const width = SIZE * VARIANTS;
  const pixels = Buffer.alloc(width * SIZE * 4);
  const radius = SIZE / 2 - 1.5;
  const center = (SIZE - 1) / 2;
  for (let variant = 0; variant < VARIANTS; variant++) {
    const seed = 155 + order * 31 + variant * 9.7;
    for (let y = 0; y < SIZE; y++) for (let x = 0; x < SIZE; x++) {
      const nx = (x - center) / radius, ny = (y - center) / radius;
      const rr = nx * nx + ny * ny;
      const edge = clamp((1 - sqrt(rr)) * radius + 0.5);
      if (edge <= 0) continue;
      const nz = sqrt(max(0, 1 - rr));
      const wrap = clamp((nx * L[0] + ny * L[1] + nz * L[2]) * 0.5 + 0.5);
      const rim = (1 - nz) ** 3;
      const inside = max(0, -(nx * L[0] + ny * L[1])) ** 1.6 * (0.35 + 0.65 * nz);
      const color = stone.pattern(nx, ny, nz, seed);
      const shade = 0.26 + 0.92 * wrap ** 1.5;
      const gloss = max(0, nx * H[0] + ny * H[1] + nz * H[2]) ** stone.gloss * stone.shine;
      // A soft window reflected on the upper left.
      const wx = nx * 0.8 - ny * 0.6 + 0.02, wy = nx * 0.6 + ny * 0.8 + 0.62;
      const window = smooth(0.2, 0.12, abs(wx)) * smooth(0.13, 0.06, abs(wy)) * stone.shine * 0.35;
      // The drilled hole, seen from the side.
      const hole = smooth(0.2, 0.05, abs(nx)) * smooth(0.86, 0.97, abs(ny)) * 0.5;
      const at = (y * width + variant * SIZE + x) * 4;
      for (let c = 0; c < 3; c++) {
        const lit = color[c] * shade * (1 - 0.42 * rim) + stone.inner[c] * stone.glow * inside + rim * 0.1;
        pixels[at + c] = clamp(lit * (1 - hole) + gloss + window) * 255;
      }
      pixels[at + 3] = edge * 255;
    }
  }
  const { size } = await sharp(pixels, { raw: { width, height: SIZE, channels: 4 } })
    .webp({ quality: 86, alphaQuality: 90, effort: 6 }).toFile(`src/assets/beads/${name}.webp`);
  console.log(name, `${(size / 1024).toFixed(0)} KB`);
}
