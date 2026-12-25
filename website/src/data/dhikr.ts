import type { Dhikr, Phase } from '../core/counter.ts';

const phrase = (arabic: string, latin: string, meaning: string, target: number | null): Phase => ({ arabic, latin, meaning, target });

const subhanAllah = phrase('سُبْحَانَ ٱللَّٰهِ', 'SubhanAllah', 'Glory be to Allah', 33);
const alhamdulillah = phrase('ٱلْحَمْدُ لِلَّٰهِ', 'Alhamdulillah', 'All praise is for Allah', 33);
const allahuAkbar = phrase('ٱللَّٰهُ أَكْبَرُ', 'Allahu Akbar', 'Allah is the Greatest', 33);

const single = (id: string, phase: Phase): Dhikr => ({ id, name: phase.latin, phases: [phase] });

/** The same phrases as in the apps. Each id is also the address of its page. */
export const dhikrs: Dhikr[] = [
  { id: 'tasbih-fatimah', name: 'Tasbih Fatimah', phases: [subhanAllah, alhamdulillah, { ...allahuAkbar, target: 34 }] },
  single('subhanallah', subhanAllah),
  single('alhamdulillah', alhamdulillah),
  single('allahu-akbar', allahuAkbar),
  single('la-ilaha-illallah', phrase('لَا إِلَٰهَ إِلَّا ٱللَّٰهُ', 'La ilaha illallah', 'There is no god but Allah', 100)),
  single('astaghfirullah', phrase('أَسْتَغْفِرُ ٱللَّٰهَ', 'Astaghfirullah', 'I ask Allah for forgiveness', 100)),
  single('salawat', phrase('ٱللَّٰهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ', 'Allahumma salli ala Muhammad', 'O Allah, send blessings upon Muhammad', 100)),
  single('subhanallahi-wa-bihamdihi', phrase('سُبْحَانَ ٱللَّٰهِ وَبِحَمْدِهِ', 'SubhanAllahi wa bihamdihi', 'Glory and praise be to Allah', 100)),
  single('la-hawla-wa-la-quwwata', phrase('لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِٱللَّٰهِ', 'La hawla wa la quwwata illa billah', 'There is no power or strength except through Allah', 33)),
];

export const targets = ({ phases }: Dhikr) => phases.map(({ target }) => target ?? 'Free').join(' · ');
