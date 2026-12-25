// Draws the pictures people see when a link is shared, and the small icon in the browser tab.
// Run with `npm run pictures`. It needs Google Chrome, because the letters are set the way the site sets them.
import { execFileSync } from 'node:child_process';
import { mkdirSync, mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import sharp from 'sharp';
import { dhikrs } from '../src/data/dhikr.ts';

const CHROME = process.env.CHROME_PATH ?? '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const [WIDTH, HEIGHT] = [1200, 630];
const work = mkdtempSync(join(tmpdir(), 'tasbih-'));
const file = (path: string) => `file://${resolve(path)}`;
mkdirSync('public/share', { recursive: true });

// ---------- Shared links

/** Beads on both sides of the thumb, biggest in the middle. */
function cord() {
  const near = 152;
  const at = (x: number) => 508 - 150 * (x / 600) ** 2;
  const beads: string[] = [];
  for (const side of [-1, 1]) {
    let x = near * 0.68;
    for (let i = 0; i < 9 && x < 700; i++) {
      const size = near * Math.exp(-i / 8);
      const next = near * Math.exp(-(i + 1) / 8);
      const style = `width:${size}px;height:${size}px;left:${600 + side * x - size / 2}px;top:${at(x) - size / 2}px;background-position:${((i * 2 + (side > 0 ? 1 : 0)) % 5) * 25}% 0;z-index:${20 - i}`;
      beads.push(`<i style="${style}"></i>`);
      // The next bead touches this one along the slope.
      const slope = (300 * x) / 600 ** 2;
      x += (size + next) / 2 / Math.hypot(1, slope);
    }
  }
  const line = Array.from({ length: 41 }, (_, i) => `${i * 30},${at(i * 30 - 600)}`).join(' ');
  return `<svg width="${WIDTH}" height="${HEIGHT}"><polyline points="${line}" fill="none" stroke="#131316" stroke-opacity=".55" stroke-width="4"/></svg>${beads.join('')}`;
}

/** Everything that matters stays in the middle square, because chats often cut the sides off. */
const card = (words: string) => `<!doctype html><meta charset="utf-8"><style>
@font-face { font-family: Instrument; src: url(${file('public/fonts/instrument-sans.woff2')}); font-weight: 400 700; font-stretch: 75% 100%; }
@font-face { font-family: Kufi; src: url(${file('public/fonts/reem-kufi.woff2')}); font-weight: 400 700; }
* { margin: 0; box-sizing: border-box; }
body { position: relative; width: ${WIDTH}px; height: ${HEIGHT}px; overflow: hidden; background: #d3d4d8; color: #131316; font-family: Instrument; text-align: center; }
i { position: absolute; border-radius: 50%; background: url(${file('src/assets/beads/onyx.webp')}) 0 0 / 500% 100%; filter: drop-shadow(0 20px 18px rgb(19 19 22 / .34)); }
svg { position: absolute; inset: 0; }
main { position: absolute; inset: 0 0 auto; height: 400px; display: grid; place-content: center; justify-items: center; }
h1 { font: 700 128px/1 Instrument; font-stretch: 75%; letter-spacing: -.02em; white-space: nowrap; }
p { max-width: 600px; font-size: 38px; line-height: 1.3; text-wrap: balance; }
.arabic { max-width: none; font: 400 112px/1.6 Kufi; white-space: nowrap; }
.long { font-size: 84px; }
h1.small { font-size: 58px; line-height: 1.15; }
</style>${cord()}<main>${words}</main>`;

function shoot(name: string, words: string) {
  const [page, png] = [join(work, `${name}.html`), join(work, `${name}.png`)];
  writeFileSync(page, card(words));
  execFileSync(CHROME, ['--headless=new', '--hide-scrollbars', '--allow-file-access-from-files', '--virtual-time-budget=3000', `--window-size=${WIDTH},${HEIGHT}`, `--screenshot=${png}`, file(page)], { stdio: 'ignore' });
  // WhatsApp leaves out pictures that are too heavy, and a JPEG this size is far below its limit.
  return sharp(png).extract({ left: 0, top: 0, width: WIDTH, height: HEIGHT }).jpeg({ quality: 86, mozjpeg: true }).toFile(`public/share/${name}.jpg`);
}

await shoot('home', '<h1>Tasbih Counter</h1><p>Count your dhikr without looking</p>');
for (const { id, name, phases } of dhikrs) {
  await shoot(id, phases.length > 1
    ? `<h1>${name}</h1><p>${phases.map(({ target }) => target).join(', ').replace(/, (\d+)$/, ' and $1')}, one bead at a time</p>`
    : `<p class="arabic${phases[0].arabic.length > 24 ? ' long' : ''}" lang="ar" dir="rtl">${phases[0].arabic}</p><h1 class="small">${name}</h1><p>${phases[0].meaning}</p>`);
}

// ---------- The browser tab

/** The app icon's loop with fewer, bigger beads, so it still reads as a tasbih at 16 pixels. */
const loop = [[54, 70.31], [46.82, 67.89], [41.32, 61], [37.85, 52.83], [37.64, 44.1], [41.91, 36.45], [49.6, 32.31], [58.34, 32.29], [66.05, 36.41], [70.34, 44.04], [70.17, 52.77], [66.71, 60.94], [61.22, 67.84], [54, 70.31]].map(([x, y]) => [x, y]);
const lengths = loop.map((_, i) => loop.slice(0, i).reduce((sum, p, j) => sum + Math.hypot(loop[j + 1][0] - p[0], loop[j + 1][1] - p[1]), 0));
const point = (d: number) => {
  const i = lengths.findIndex(length => length >= d);
  const t = (d - lengths[i - 1]) / (lengths[i] - lengths[i - 1]);
  return [0, 1].map(axis => (loop[i - 1][axis] + (loop[i][axis] - loop[i - 1][axis]) * t).toFixed(1));
};
const [COUNT, LARGE, GAP] = [8, 7, 1.6];
const whole = lengths.at(-1)!;
const radius = (whole - 2 * LARGE - (COUNT + 1) * GAP) / (2 * COUNT);
const beads = Array.from({ length: COUNT }, (_, i) => point(LARGE + GAP + radius + i * (2 * radius + GAP)));
const shape = `${beads.map(([x, y]) => `<circle cx="${x}" cy="${y}" r="${radius.toFixed(2)}"/>`).join('')}<circle cx="54" cy="70.3" r="${LARGE}"/><path d="M52.6 78.6h2.8l3.6 8.4h-10z"/>`;
writeFileSync('public/favicon.svg', `<svg xmlns="http://www.w3.org/2000/svg" viewBox="23.5 26.5 61 61"><style>g{fill:#131316}@media (prefers-color-scheme:dark){g{fill:#fff}}</style><g>${shape}</g></svg>\n`);

// Browsers and search engines that take no SVG get the app icon, which shows on any colour.
const sizes = [16, 32, 48];
const images = await Promise.all(sizes.map(size => sharp(readFileSync('public/icon-192.png')).resize(size).png().toBuffer()));
const head = Buffer.alloc(6 + 16 * sizes.length);
head.writeUInt16LE(1, 2);
head.writeUInt16LE(sizes.length, 4);
let offset = head.length;
sizes.forEach((size, i) => {
  const at = 6 + 16 * i;
  head.set([size, size, 0, 0, 1, 0, 32, 0], at);
  head.writeUInt32LE(images[i].length, at + 8);
  head.writeUInt32LE(offset, at + 12);
  offset += images[i].length;
});
writeFileSync('public/favicon.ico', Buffer.concat([head, ...images]));
