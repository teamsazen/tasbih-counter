import { type Dhikr, signal, stop } from '../core/counter.ts';
import { dayDate, dayNumber, longest, streak } from '../core/days.ts';
import { dhikrs, targets } from '../data/dhikr.ts';
import { currentBeads, isDark, loadBeads, onNight } from './beads.ts';
import { type Colors, drawDrape, travel } from './drape.ts';
import { listen } from './gestures.ts';
import { canVibrate, loadSounds, play, stayAwake, touch, vibrate } from './hand.ts';
import { Motion } from './motion.ts';
import { Tally } from './number.ts';
import { add, all, at, change, find, onChange, onDay, state, total } from './store.ts';

const $ = <T extends HTMLElement>(selector: string, from: ParentNode = document) => from.querySelector<T>(selector)!;
const $$ = <T extends HTMLElement>(selector: string, from: ParentNode = document) => [...from.querySelectorAll<T>(selector)];
const root = document.documentElement;
const hero = $('.hero');

/** A dhikr's own page always counts that dhikr. Home counts the one used last. */
const pageDhikr = hero.dataset.dhikr;
let dhikr: Dhikr = find(pageDhikr ?? state.current) ?? dhikrs[0];

// ---------- The cord

const canvas = $<HTMLCanvasElement>('canvas', hero);
const context = canvas.getContext('2d')!;
const size = { width: 0, height: 0 };
let atlas: HTMLImageElement | null = null;
let colors: Colors;

const paint = () => drawDrape(context, size.width, size.height, dhikr, motion, atlas, colors);
const motion = new Motion(total(dhikr.id), paint);
const tally = new Tally($('.number', hero));

function readColors() {
  const style = getComputedStyle(root);
  const get = (name: string) => style.getPropertyValue(name).trim();
  colors = {
    ink: get('--color-ink'), accent: get('--color-accent'), shade: isDark() ? get('--color-pocket') : get('--color-ink'),
    brass: [get('--color-brass'), get('--color-brass-light'), get('--color-brass-dark')],
  };
  $<HTMLMetaElement>('meta[name=theme-color]').content = get('--color-ground');
}

function measure() {
  const { width, height } = canvas.getBoundingClientRect();
  if (width === size.width && height === size.height) return;
  Object.assign(size, { width, height });
  const density = Math.min(devicePixelRatio, 3);
  canvas.width = Math.round(width * density);
  canvas.height = Math.round(height * density);
  context.setTransform(density, 0, 0, density, 0, 0);
  if (colors) paint();
}

/** Puts on the chosen beads and theme. The colours fade over, and the canvas follows them. */
async function dress(first = false) {
  root.dataset.beads = state.beads;
  if (state.theme === 'auto') delete root.dataset.theme;
  else root.dataset.theme = state.theme;
  const end = performance.now() + (first ? 0 : 500);
  const follow = () => {
    readColors();
    paint();
    if (performance.now() < end) requestAnimationFrame(follow);
  };
  if (!first) follow();
  const url = currentBeads();
  root.style.setProperty('--beads', `url("${url}")`);
  try {
    const image = await loadBeads(url);
    if (url === currentBeads()) { atlas = image; paint(); }
  } catch { /* Plain beads still count. */ }
}

// ---------- Counting

let before: number | null = null;
let beats = 0;

function react(kind: 'tick' | 'set' | 'complete') {
  motion.nudge(++beats % 2 ? -0.7 : 0.7);
  if (kind === 'tick') return;
  motion.nudge(kind === 'complete' ? 3 : 1.6);
  motion.shine(kind === 'complete' ? 1.3 : 0.75);
}

function count() {
  before = null;
  add(dhikr.id, 1);
  const now = total(dhikr.id);
  const kind = signal(dhikr, now);
  const place = stop(dhikr, now);
  vibrate(place !== null && state.quiet.includes(place) ? 'tick' : kind);
  play(kind);
  react(kind);
  void stayAwake();
}

function undo() {
  if (total(dhikr.id) === 0) { touch(10, 60, 10); return; }
  add(dhikr.id, -1);
  touch(24);
}

function take(step: 1 | -1 | 0 | null) {
  if (step === 1) count();
  else if (step !== null) undo();
}

const surface = $<HTMLButtonElement>('.surface', hero);
listen(surface, {
  travel: () => travel(size.width, size.height),
  tap: count,
  grab: () => motion.grab(),
  drag: beads => take(motion.drag(beads)),
  release: speed => take(motion.release(speed)),
  cancel: () => motion.cancel(),
});
// A pointer has counted already. This is for keyboards and screen readers.
surface.addEventListener('click', event => { if (event.detail === 0) count(); });
surface.addEventListener('keyup', event => { if (event.key === ' ') event.preventDefault(); });

document.addEventListener('keydown', event => {
  if (event.repeat || event.metaKey || event.ctrlKey || event.altKey) return;
  if (document.querySelector('dialog[open]:not(.pocket)')) return;
  const target = event.target as HTMLElement;
  if (target !== surface && target.closest('a, button, input, summary, select, textarea') && !target.closest('.pocket')) return;
  // Below the counter these keys belong to the page.
  const seen = $<HTMLDialogElement>('.pocket').open || scrollY < size.height * 0.6;
  if (!seen) return;
  if (event.key === ' ' || event.key === 'ArrowRight') {
    event.preventDefault();
    count();
  } else if (event.key === 'Backspace' || event.key === 'ArrowLeft') {
    event.preventDefault();
    undo();
  }
});

$('[data-do=undo]').addEventListener('click', undo);
const reset = $<HTMLButtonElement>('[data-do=reset]');
reset.addEventListener('click', () => {
  if (before !== null) {
    const back = before;
    before = null;
    change(s => { s.totals[dhikr.id] = back; });
    touch(20, 40, 30);
  } else if (total(dhikr.id) > 0) {
    before = total(dhikr.id);
    change(s => { s.totals[dhikr.id] = 0; });
    touch(12, 24, 12, 30, 12, 40, 12);
    setTimeout(() => { before = null; showControls(); }, 6000);
  } else touch(10, 60, 10);
});

function showControls() {
  $<HTMLButtonElement>('[data-do=undo]').disabled = total(dhikr.id) === 0;
  reset.classList.toggle('restore', before !== null);
  reset.setAttribute('aria-label', before === null ? 'Reset' : `Restore ${before}`);
  $('.restore-label', reset).textContent = before === null ? '' : `Restore ${before}`;
}

// ---------- What the screen shows

const words = $('.words', hero);
const bars = $('.bars', hero);
const live = $('[role=status]', hero);
let shownPhase = '';
let speaking = 0;

function show(jump = false) {
  const place = at(dhikr);
  const phase = dhikr.phases[place.phase];
  const now = total(dhikr.id);

  const key = `${dhikr.id}/${place.phase}`;
  if (key !== shownPhase) {
    $('.arabic', words).textContent = phase.arabic;
    $('.latin', words).textContent = phase.latin;
    $('.meaning', words).textContent = phase.meaning;
    if (shownPhase && !matchMedia('(prefers-reduced-motion: reduce)').matches) {
      $('.phrase', words).animate({ opacity: [0, 1], transform: ['translateY(33%)', 'none'] }, { duration: 360, easing: 'cubic-bezier(.2,.9,.3,1)' });
    }
    bars.replaceChildren(...(place.target === null ? [] : dhikr.phases.map(() => document.createElement('i'))));
    shownPhase = key;
  }
  $$('i', bars).forEach((bar, i) => {
    const done = i < place.phase ? 1 : i > place.phase ? 0 : place.count / place.target!;
    bar.style.setProperty('--done', `${done}`);
  });

  tally.show(place, dhikr.phases.length, jump);
  hero.classList.toggle('wide-number', place.count >= 1000);
  const rounds = place.rounds ? `, ${place.rounds} ${place.rounds === 1 ? 'round' : 'rounds'}` : '';
  $('.target', hero).textContent = (place.target === null ? 'Free count' : `of ${place.target}`) + rounds;
  $('.today b', document).textContent = `${onDay(dayNumber())}`;
  surface.setAttribute('aria-label', `Count one. ${phase.latin}, ${place.count}${place.target === null ? '' : ` of ${place.target}`}`);
  clearTimeout(speaking);
  speaking = window.setTimeout(() => { live.textContent = `${phase.latin}, ${place.count}`; }, 900);
  motion.follow(now, jump);
  showControls();
  if (pocket.open) pocketTally.show(place, dhikr.phases.length);
}

function choose(id: string) {
  // The words on a dhikr's page are about that dhikr, so another one has its own page.
  if (pageDhikr && id !== pageDhikr) {
    change(s => { s.current = id; });
    location.href = dhikrs.some(known => known.id === id) ? `/${id}` : '/';
    return;
  }
  dhikr = find(id) ?? dhikrs[0];
  before = null;
  change(s => { s.current = dhikr.id; });
  show(true);
  motion.entered = matchMedia('(prefers-reduced-motion: reduce)').matches ? 1 : 0.25;
  motion.wake();
  // The next press of the space bar counts, instead of opening the list again.
  surface.focus({ preventScroll: true });
}

// ---------- Sheets

function open(name: string) {
  const sheet = $<HTMLDialogElement>(`dialog[data-sheet=${name}]`);
  fill[name]?.();
  sheet.showModal();
  touch(8);
}
const close = (from: Element) => from.closest('dialog')!.close();

document.addEventListener('click', event => {
  const target = event.target as HTMLElement;
  const opener = target.closest<HTMLElement>('[data-open]');
  if (opener) {
    if (opener.closest('dialog')) close(opener);
    open(opener.dataset.open!);
  }
  if (target.closest('[data-close]') || (target instanceof HTMLDialogElement && !target.matches('.pocket'))) close(target);
});

const row = (item: Dhikr) => {
  const button = document.createElement('button');
  button.type = 'button';
  button.className = 'choice';
  button.setAttribute('aria-pressed', `${item.id === dhikr.id}`);
  const name = document.createElement('span');
  name.textContent = item.name;
  const detail = document.createElement('span');
  const arabic = item.phases.length === 1 && item.phases[0].arabic;
  detail.textContent = arabic || targets(item);
  if (arabic) Object.assign(detail, { className: 'kufi', lang: 'ar', dir: 'rtl' });
  button.append(name, detail);
  button.addEventListener('click', () => { close(button); touch(12); choose(item.id); });
  return button;
};

let day = dayNumber();
const fill: Record<string, () => void> = {
  dhikr() {
    $('.choices').replaceChildren(...all().map(row));
    $('[data-open=edit][data-which=this]').hidden = !state.own.some(own => own.id === dhikr.id);
  },
  edit() {
    const own = editing ? state.own.find(item => item.id === editing) : undefined;
    form.reset();
    $('h2', form).textContent = own ? 'Edit dhikr' : 'New dhikr';
    $<HTMLInputElement>('[name=name]', form).value = own?.name ?? '';
    $<HTMLInputElement>('[name=arabic]', form).value = own?.arabic ?? '';
    const known = own ? $<HTMLInputElement>(`[name=target][value="${own.target ?? 'free'}"]`, form) : null;
    if (known) known.checked = true;
    else if (own) {
      $<HTMLInputElement>('[name=target][value=other]', form).checked = true;
      $<HTMLInputElement>('[name=other]', form).value = `${own.target}`;
    }
    $('[data-do=remove]', form).hidden = !own;
  },
  history() {
    day = dayNumber();
    showHistory();
  },
  settings: showSettings,
};

const form = $<HTMLFormElement>('.edit');
let editing: string | null = null;
$$('[data-open=edit]').forEach(button => button.addEventListener('click', () => {
  editing = button.dataset.which === 'this' ? dhikr.id : null;
}, { capture: true }));
$<HTMLInputElement>('[name=other]', form).addEventListener('focus', () => { $<HTMLInputElement>('[value=other]', form).checked = true; });
form.addEventListener('submit', event => {
  event.preventDefault();
  const data = new FormData(form);
  const name = `${data.get('name')}`.trim();
  if (!name) return;
  const choice = `${data.get('target')}`;
  const number = choice === 'other' ? Math.floor(Number(data.get('other'))) : Number(choice);
  const target = choice === 'free' ? null : Math.min(100_000, Math.max(1, number || 33));
  const id = editing ?? `own-${Date.now().toString(36)}`;
  change(s => {
    const own = { id, name, arabic: `${data.get('arabic')}`.trim(), target };
    const place = s.own.findIndex(item => item.id === id);
    if (place < 0) s.own.push(own);
    else {
      // The old total means nothing against another target.
      if (s.own[place].target !== target) s.totals[id] = 0;
      s.own[place] = own;
    }
  });
  close(form);
  shownPhase = '';
  choose(id);
});
$('[data-do=remove]', form).addEventListener('click', () => {
  const id = editing!;
  change(s => { s.own = s.own.filter(own => own.id !== id); delete s.totals[id]; });
  close(form);
  choose(dhikrs[0].id);
});

// ---------- History

const locale = navigator.language;
const weekStart = (() => {
  const info = new Intl.Locale(locale) as Intl.Locale & { getWeekInfo?: () => { firstDay: number }; weekInfo?: { firstDay: number } };
  return ((info.getWeekInfo?.() ?? info.weekInfo)?.firstDay ?? 7) % 7;
})();
const dayName = (n: number) => {
  const today = dayNumber();
  if (n === today) return 'Today';
  if (n === today - 1) return 'Yesterday';
  return dayDate(n).toLocaleDateString(locale, { weekday: 'long', day: 'numeric', month: 'long', timeZone: 'UTC' });
};

function showHistory() {
  const sheet = $('dialog[data-sheet=history]');
  const today = dayNumber();
  const into = (dayDate(today).getUTCDay() - weekStart + 7) % 7;
  const first = today - into - 28;
  const most = Math.max(33, ...Array.from({ length: 35 }, (_, i) => onDay(first + i)));
  $('.day-count', sheet).textContent = `${onDay(day)}`;
  $('.day-name', sheet).textContent = dayName(day);
  $('.weekdays', sheet).replaceChildren(...Array.from({ length: 7 }, (_, i) => {
    const label = document.createElement('span');
    label.textContent = dayDate(first + i).toLocaleDateString(locale, { weekday: 'narrow', timeZone: 'UTC' });
    return label;
  }));
  $$('.week', sheet).forEach((week, w) => {
    $$('button', week).forEach((button, d) => {
      const n = first + w * 7 + d;
      const counted = onDay(n);
      button.hidden = n > today;
      button.setAttribute('aria-pressed', `${n === day}`);
      button.setAttribute('aria-label', `${dayName(n)}, ${counted} counted`);
      button.classList.toggle('counted', counted > 0);
      button.style.setProperty('--full', `${Math.min(1, Math.sqrt(counted / most))}`);
      button.style.setProperty('--which', `${n % 5}`);
      button.onclick = () => { if (day !== n) touch(6); day = n; showHistory(); };
    });
  });
  const rows = Object.entries(state.days[day] ?? {}).filter(([, n]) => n > 0).sort((a, b) => b[1] - a[1]);
  $('.day-rows', sheet).replaceChildren(...(rows.length ? rows.map(([id, n]) => {
    const line = document.createElement('p');
    const name = document.createElement('span');
    name.textContent = find(id)?.name ?? 'Removed';
    const value = document.createElement('b');
    value.textContent = `${n}`;
    line.append(name, value);
    return line;
  }) : [Object.assign(document.createElement('p'), { textContent: day === today ? 'Nothing yet today. One is enough to begin.' : 'Nothing counted this day.' })]));
  const counted = Object.keys(state.days).map(Number).filter(n => onDay(n) > 0);
  const days = new Set(counted);
  const run = streak(days, today);
  const values: Record<string, number> = {
    week: counted.filter(n => n > today - 7).reduce((sum, n) => sum + onDay(n), 0),
    all: counted.reduce((sum, n) => sum + onDay(n), 0),
    run, best: longest(days),
  };
  for (const [name, value] of Object.entries(values)) $(`[data-stat=${name}]`, sheet).textContent = `${value}`;
  $('[data-stat=run] + span', sheet).textContent = run === 1 ? 'day in a row' : 'days in a row';
}

// ---------- Settings

function showSettings() {
  $$('[data-bead]').forEach(button => button.setAttribute('aria-pressed', `${button.dataset.bead === state.beads}`));
  $$<HTMLInputElement>('[name=theme]').forEach(input => { input.checked = input.value === state.theme; });
  $$<HTMLInputElement>('[data-switch]').forEach(input => {
    const name = input.dataset.switch!;
    input.checked = name.startsWith('stop-') ? !state.quiet.includes(Number(name.slice(5))) : Boolean(state[name as 'sound']);
  });
  $('.stops').hidden = !state.vibration;
}
$$('[data-bead]').forEach(button => button.addEventListener('click', () => {
  change(s => { s.beads = button.dataset.bead!; });
  touch(12);
  showSettings();
  void dress();
}));
$$<HTMLInputElement>('[name=theme]').forEach(input => input.addEventListener('change', () => {
  change(s => { s.theme = input.value as typeof s.theme; });
  touch(8);
  void dress();
}));
$$<HTMLInputElement>('[data-switch]').forEach(input => input.addEventListener('change', () => {
  const name = input.dataset.switch!;
  change(s => {
    if (name.startsWith('stop-')) {
      const place = Number(name.slice(5));
      s.quiet = input.checked ? s.quiet.filter(n => n !== place) : [...s.quiet, place];
    } else s[name as 'sound'] = input.checked;
  });
  touch(12);
  if (name === 'sound' && input.checked) loadSounds();
  showSettings();
}));
$('.no-vibration').hidden = canVibrate;
$('.vibration').hidden = !canVibrate;

const clear = $<HTMLButtonElement>('[data-do=clear]');
clear.addEventListener('click', () => {
  if (clear.dataset.sure) {
    change(s => { s.days = {}; });
    delete clear.dataset.sure;
    clear.textContent = 'History cleared';
  } else {
    clear.dataset.sure = 'yes';
    clear.textContent = 'Clear every day? Tap again';
  }
});
clear.addEventListener('blur', () => { delete clear.dataset.sure; clear.textContent = 'Clear history'; });

/** Press to feel each signal. A light runs along its shape. */
$$('[data-feel]').forEach(button => button.addEventListener('click', () => {
  const kind = button.dataset.feel as 'tick';
  vibrate(kind);
  play(kind);
  if (button.closest('main')) react(kind);
  $('.lit', button).animate({ clipPath: ['inset(0 100% 0 0)', 'inset(0 0 0 0)'] }, { duration: Math.max(200, Number(button.dataset.ms)) });
}));

// ---------- Pocket mode: a black screen that counts

const pocket = $<HTMLDialogElement>('.pocket');
const pocketTally = new Tally($('.number', pocket));
$('[data-do=pocket]').addEventListener('click', () => {
  pocket.showModal();
  touch(20);
  document.documentElement.requestFullscreen?.().catch(() => {});
  void stayAwake();
  pocketTally.show(at(dhikr), dhikr.phases.length, true);
  $('.hint', pocket).animate({ opacity: [1, 0] }, { delay: 5000, duration: 900, fill: 'both' });
});
pocket.addEventListener('close', () => { if (document.fullscreenElement) void document.exitFullscreen(); });
document.addEventListener('fullscreenchange', () => {
  // The browser keeps the first Esc for itself and only ends full screen, so pocket mode ends with it.
  if (!document.fullscreenElement) { if (pocket.open) pocket.close(); }
  // Left before full screen had even begun.
  else if (!pocket.open) void document.exitFullscreen();
});
{
  const held = new Set<number>();
  let most = 0;
  let timer = 0;
  let left = false;
  const done = (event: PointerEvent, counts: boolean) => {
    held.delete(event.pointerId);
    clearTimeout(timer);
    pocket.classList.remove('holding');
    if (held.size) return;
    if (counts && !left) { if (most >= 2) undo(); else count(); }
    most = 0;
  };
  pocket.addEventListener('pointerdown', event => {
    if (event.button !== 0) return;
    held.add(event.pointerId);
    most = Math.max(most, held.size);
    left = false;
    clearTimeout(timer);
    if (held.size > 1) { pocket.classList.remove('holding'); return; }
    pocket.classList.add('holding');
    timer = window.setTimeout(() => { left = true; touch(20, 40, 30); pocket.classList.remove('holding'); pocket.close(); }, 900);
  });
  pocket.addEventListener('pointerup', event => done(event, true));
  pocket.addEventListener('pointercancel', event => done(event, false));
  // Esc can come while a finger or the mouse is still down.
  pocket.addEventListener('close', () => { held.clear(); most = 0; clearTimeout(timer); pocket.classList.remove('holding'); });
  pocket.addEventListener('contextmenu', event => event.preventDefault());
}

// ---------- Installing, and working without a connection

let install: (Event & { prompt(): Promise<void> }) | null = null;
addEventListener('beforeinstallprompt', event => {
  event.preventDefault();
  install = event as typeof install;
  $$('[data-do=install]').forEach(button => { button.hidden = false; });
});
$$('[data-do=install]').forEach(button => button.addEventListener('click', () => void install?.prompt()));
addEventListener('appinstalled', () => $$('[data-do=install]').forEach(button => { button.hidden = true; }));

if ('serviceWorker' in navigator && import.meta.env.PROD) {
  addEventListener('load', async () => {
    await navigator.serviceWorker.register('/sw.js');
    const worker = (await navigator.serviceWorker.ready).active;
    const used = performance.getEntriesByType('resource').map(entry => entry.name).filter(name => new URL(name).origin === location.origin);
    worker?.postMessage([...new Set([...used, location.pathname])]);
  });
}

// ---------- Begin

new ResizeObserver(measure).observe(canvas);
onNight(() => void dress());
onChange(() => show());
// The day may have changed while the page was in the background.
document.addEventListener('visibilitychange', () => { if (!document.hidden) show(); });
readColors();
show(true);
measure();
void dress(true);
showSettings();
requestAnimationFrame(() => root.classList.add('ready'));
