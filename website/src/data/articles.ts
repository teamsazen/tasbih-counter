/** What the page of each dhikr says. Every narration keeps its source, and nothing is quoted without one. */
export interface Source { name: string; url: string }
export interface Article { title: string; description: string; heading: string; intro: string; narrations: { text: string; source: Source }[]; count: string }

const bukhari = (n: number): Source => ({ name: `Sahih al-Bukhari ${n}`, url: `https://sunnah.com/bukhari:${n}` });
const muslim = (n: number, part = ''): Source => ({ name: `Sahih Muslim ${n}`, url: `https://sunnah.com/muslim:${n}${part}` });
const tirmidhi = (n: number): Source => ({ name: `Jami at-Tirmidhi ${n}`, url: `https://sunnah.com/tirmidhi:${n}` });

const fourPhrases = {
  text: 'The Prophet ﷺ called these four the phrases dearest to Allah: SubhanAllah, Alhamdulillah, La ilaha illallah and Allahu Akbar. You can begin with any of them.',
  source: muslim(2137, 'a'),
};
const afterPrayer = {
  text: 'After each prescribed prayer: SubhanAllah 33 times, Alhamdulillah 33 times and Allahu Akbar 34 times.',
  source: muslim(596, 'a'),
};

export const articles: Record<string, Article> = {
  'tasbih-fatimah': {
    title: 'Tasbih Fatimah Counter: 33, 33, 34 Online',
    description: 'Count Tasbih Fatimah online: SubhanAllah 33, Alhamdulillah 33 and Allahu Akbar 34. The counter moves to the next phrase by itself. Free, with Arabic and meaning.',
    heading: 'Tasbih Fatimah counter',
    intro: 'Tasbih Fatimah is SubhanAllah 33 times, Alhamdulillah 33 times and Allahu Akbar 34 times: a hundred in all.',
    narrations: [
      { text: 'Fatimah, the daughter of the Prophet ﷺ, had sore hands from the hand mill and hoped for a servant. He taught her and Ali something better than a servant to say when they went to bed: these three phrases, 34, 33 and 33 times.', source: muslim(2727) },
      afterPrayer,
    ],
    count: 'The counter goes from one phrase to the next on its own, with a signal at 33, at 66 and at 100.',
  },
  subhanallah: {
    title: 'SubhanAllah Counter Online: Count 33 Times',
    description: 'A free online SubhanAllah counter with the Arabic, سُبْحَانَ ٱللَّٰهِ, its meaning and a target of 33. Tap or swipe to count. No account and no ads.',
    heading: 'SubhanAllah counter',
    intro: 'SubhanAllah means “Glory be to Allah”: He is far above any fault. Saying it is called tasbih, which gave the beads their name.',
    narrations: [fourPhrases, afterPrayer],
    count: 'The target is 33. After that a new round begins, and the counter keeps the number of rounds.',
  },
  alhamdulillah: {
    title: 'Alhamdulillah Counter Online: Count 33 Times',
    description: 'A free online Alhamdulillah counter with the Arabic, ٱلْحَمْدُ لِلَّٰهِ, its meaning and a target of 33. Tap or swipe to count. No account and no ads.',
    heading: 'Alhamdulillah counter',
    intro: 'Alhamdulillah means “All praise is for Allah”. Saying it is called tahmid.',
    narrations: [
      { text: 'The Prophet ﷺ said that the best remembrance is La ilaha illallah, and the best supplication is Alhamdulillah.', source: tirmidhi(3383) },
      afterPrayer,
    ],
    count: 'The target is 33. After that a new round begins, and the counter keeps the number of rounds.',
  },
  'allahu-akbar': {
    title: 'Allahu Akbar Counter Online: Takbir Tasbih',
    description: 'A free online Allahu Akbar counter with the Arabic, ٱللَّٰهُ أَكْبَرُ, its meaning and a target of 33. Tap or swipe to count takbir. No account and no ads.',
    heading: 'Allahu Akbar counter',
    intro: 'Allahu Akbar means “Allah is the Greatest”. Saying it is called takbir.',
    narrations: [
      { text: 'The Prophet ﷺ said that saying SubhanAllah, Alhamdulillah, La ilaha illallah and Allahu Akbar was dearer to him than anything the sun rises over.', source: muslim(2695) },
      afterPrayer,
    ],
    count: 'The target here is 33. For 33, 33 and 34 together, use Tasbih Fatimah.',
  },
  'la-ilaha-illallah': {
    title: 'La ilaha illallah Counter Online: Count 100 Times',
    description: 'A free online La ilaha illallah counter with the Arabic, لَا إِلَٰهَ إِلَّا ٱللَّٰهُ, its meaning and a target of 100. Tap or swipe to count tahlil. No account and no ads.',
    heading: 'La ilaha illallah counter',
    intro: 'La ilaha illallah means “There is no god but Allah”. Saying it is called tahlil.',
    narrations: [
      { text: 'The Prophet ﷺ said that the best remembrance is La ilaha illallah.', source: tirmidhi(3383) },
      { text: 'For the longer form, which goes on “wahdahu la sharika lah, lahul-mulku wa lahul-hamd, wa huwa ala kulli shay’in qadir”, he named a great reward for saying it a hundred times in a day.', source: bukhari(3293) },
    ],
    count: 'The target is 100, with a signal at 33, at 66 and at the end.',
  },
  astaghfirullah: {
    title: 'Astaghfirullah Counter Online: Istighfar 100 Times',
    description: 'A free online istighfar counter for Astaghfirullah, أَسْتَغْفِرُ ٱللَّٰهَ, with its meaning and a target of 100. Tap or swipe to count. No account and no ads.',
    heading: 'Astaghfirullah counter',
    intro: 'Astaghfirullah means “I ask Allah for forgiveness”. Saying it is called istighfar.',
    narrations: [
      { text: 'The Prophet ﷺ said that he asked Allah for forgiveness a hundred times a day.', source: muslim(2702, 'a') },
      { text: 'In another narration he said: more than seventy times a day.', source: bukhari(6307) },
    ],
    count: 'The target is 100, with a signal at 33, at 66 and at the end.',
  },
  salawat: {
    title: 'Durood Counter Online: Count Salawat 100 Times',
    description: 'A free online durood and salawat counter: Allahumma salli ala Muhammad, ٱللَّٰهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ, with a target of 100. Tap or swipe to count. No account and no ads.',
    heading: 'Salawat and durood counter',
    intro: 'Allahumma salli ala Muhammad means “O Allah, send blessings upon Muhammad”. It is a short form of salawat, also called durood.',
    narrations: [
      { text: 'The Prophet ﷺ said that whoever sends blessings on him once, Allah blesses ten times.', source: muslim(408) },
    ],
    count: 'The target is 100, with a signal at 33, at 66 and at the end. You can count a longer durood here too: tap once for each time you say it.',
  },
  'subhanallahi-wa-bihamdihi': {
    title: 'SubhanAllahi wa bihamdihi Counter: 100 Times',
    description: 'Count SubhanAllahi wa bihamdihi, سُبْحَانَ ٱللَّٰهِ وَبِحَمْدِهِ, 100 times online, with its meaning and source. Tap or swipe to count. Free, no account and no ads.',
    heading: 'SubhanAllahi wa bihamdihi counter',
    intro: 'SubhanAllahi wa bihamdihi means “Glory and praise be to Allah”.',
    narrations: [
      { text: 'The Prophet ﷺ said that whoever says it a hundred times in a day is forgiven his sins, even if they were like the foam of the sea.', source: bukhari(6405) },
      { text: 'He also said that two phrases are light on the tongue, heavy on the scale and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-Azim.', source: bukhari(6682) },
    ],
    count: 'The target is 100, with a signal at 33, at 66 and at the end.',
  },
  'la-hawla-wa-la-quwwata': {
    title: 'La hawla wa la quwwata illa billah Counter Online',
    description: 'A free online counter for La hawla wa la quwwata illa billah, لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِٱللَّٰهِ, with its meaning and source. Tap or swipe to count. No ads.',
    heading: 'La hawla wa la quwwata illa billah counter',
    intro: 'It means “There is no power or strength except through Allah”. It is also called the hawqala.',
    narrations: [
      { text: 'The Prophet ﷺ told Abu Musa that it is one of the treasures of Paradise.', source: bukhari(6384) },
    ],
    count: 'The target is 33. Make your own dhikr in the list if you want another number.',
  },
};
