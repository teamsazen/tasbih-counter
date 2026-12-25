import { beadUrl } from '../data/beads.ts';
import { state } from './store.ts';

const night = matchMedia('(prefers-color-scheme: dark)');
export const isDark = () => state.theme === 'dark' || (state.theme === 'auto' && night.matches);
export const onNight = (listener: () => void) => night.addEventListener('change', listener);

/** Only onyx changes with the theme: black beads by day, white ones in the dark. */
export const currentBeads = () => beadUrl(state.beads === 'onyx' && isDark() ? 'onyx-white' : state.beads);

const loaded = new Map<string, HTMLImageElement>();
export async function loadBeads(url: string): Promise<HTMLImageElement> {
  const known = loaded.get(url);
  if (known) return known;
  const image = new Image();
  image.src = url;
  await image.decode();
  loaded.set(url, image);
  return image;
}
