export const repo = 'https://github.com/teamsazen/tasbih-counter';
export const changelog = `${repo}/blob/main/CHANGELOG.md`;

export const materials = [
  ['onyx', 'Black and white'], ['jade', 'Jade'], ['amber', 'Amber'], ['carnelian', 'Carnelian'],
  ['turquoise', 'Turquoise'], ['olive', 'Olive wood'], ['rose', 'Rose quartz'], ['lapis', 'Lapis'],
] as const;

export const questions = [
  ['How do I count here?', 'Tap anywhere on the first screen, or press the space bar. You can also swipe: left counts one, right takes one back. One swipe always moves one bead.'],
  ['What are 33, 33 and 34?', 'That is Tasbih Fatimah: SubhanAllah 33 times, Alhamdulillah 33 times and Allahu Akbar 34 times, at bedtime (Sahih Muslim 2727) and after the prescribed prayers (Sahih Muslim 596). In another narration all three are 33, and La ilaha illallah wahdahu la sharika lah completes the hundred (Sahih Muslim 597).'],
  ['Is my count saved?', 'Yes, in this browser on this device. It is not sent to us, and clearing the browser’s data deletes it. The apps keep their own count.'],
  ['Does this page vibrate?', 'Where the browser allows it, such as Chrome on Android. Safari on iPhone does not let websites vibrate. There, turn on the sound in settings, or use the iPhone app.'],
  ['Does it work offline?', 'Yes. Open it once with a connection and it opens without one after that. On your home screen it looks and works like an app.'],
  ['Can I use a counter instead of my fingers?', 'The Prophet ﷺ told the women of the emigrants to count on their fingers (Sunan Abi Dawud 1501). A counter only helps you keep the number. For a ruling, ask a scholar you trust.'],
  ['Is it free?', 'Yes. The website and both apps are free and open source, with no ads and no account.'],
] as const;
