<div align="center">
  <p><a href="https://github.com/teamsazen/tasbih-counter/releases/latest"><img src=".github/readme/icon.png" alt="Tasbih Counter app icon: a loop of white prayer beads on black" width="112" height="112"></a></p>
  <h1>Tasbih Counter</h1>
  <p>A tasbih you don't have to look at.<br>Your thumb counts, and vibration tells you where you are.</p>
  <p><a href="https://github.com/teamsazen/tasbih-counter/releases/latest"><img src="https://img.shields.io/badge/Download%20APK-111113?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK" height="44"></a></p>
  <p>
    <a href="https://github.com/teamsazen/tasbih-counter/releases/latest"><img src="https://img.shields.io/github/v/release/teamsazen/tasbih-counter?label=release&color=111113" alt="Latest release"></a>
    <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0 and up">
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-green" alt="MIT License"></a>
  </p>
  <p>
    <a href="#what-you-feel">What you feel</a> ·
    <a href="#features">Features</a> ·
    <a href="#install">Install</a> ·
    <a href="#build">Build</a> ·
    <a href="#contributing">Contributing</a>
  </p>
</div>

<p align="center">
  <img src=".github/readme/screens/home-light.png" alt="Home in light mode: a loop of black beads around Alhamdulillah" width="24%">
  <img src=".github/readme/screens/counter-light.png" alt="The counter at 24 of 33, beside a cord of black beads" width="24%">
  <img src=".github/readme/screens/history-light.png" alt="History: today, the last weeks and all time" width="24%">
  <img src=".github/readme/screens/home-lapis.png" alt="Home with lapis beads, the whole app in blue" width="24%">
</p>
<p align="center">
  <img src=".github/readme/screens/home-dark.png" alt="Home in dark mode with white beads" width="24%">
  <img src=".github/readme/screens/counter-dark.png" alt="The counter in dark mode" width="24%">
  <img src=".github/readme/screens/dhikr-list-dark.png" alt="The list of dhikr to choose from" width="24%">
  <img src=".github/readme/screens/settings-dark.png" alt="Settings: beads, theme and vibration" width="24%">
</p>

## What you feel

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/readme/feel-dark.svg">
  <img src=".github/readme/feel-light.svg" alt="Each count: one short click. 33 and 66: two medium pulses. 100, or the end of your round: three long pulses." width="100%">
</picture>

These are the app's real patterns. The three long pulses also mark the end of a
round of any other size.

You can turn off the signal at 33, 66 or 100 in Settings. That bead then feels
like any other. Vibration can be soft, medium or strong.

## Features

- **Beads you pull with your thumb**, or tap anywhere to count. Pull back to undo
- **Pocket mode**: a black screen that counts. One finger counts, two undo, and
  holding leaves
- **Volume buttons**: up counts, down undoes
- **Tasbih Fatimah** in 33, 33 and 34, moving to the next phrase by itself
- **Ready phrases**: tap the words on home to change them. Or add your own, with
  a target of 33, 99, 100, any number, or none
- **Eight kinds of beads**: black and white, jade, amber, carnelian, turquoise,
  olive wood, rose quartz and lapis. The whole app takes their colour
- **Light and dark**: black beads by day, white ones in the dark
- **History**, with the days you counted in a row
- **Home screen widget**, a daily reminder, and bead sounds if you want them
- **Fully offline**: no account, no ads, no tracking

## Install

Download the APK from the [latest release](https://github.com/teamsazen/tasbih-counter/releases/latest)
and open it on your phone. Android may ask you to allow installs from your
browser. Newer versions install over the old one and keep your counts.

## Build

You need JDK 21 and the Android SDK.

```bash
git clone https://github.com/teamsazen/tasbih-counter.git
cd tasbih-counter/android
./gradlew test             # counting rules, streaks and reminder times
./gradlew installDebug     # run it on your phone
```

```text
android/
├── core/          Counting rules, in plain Kotlin
└── app/           The Android app, in app/khafi
    ├── data/      Saved counts, settings and the ready phrases
    ├── feel/      Vibration and sound
    ├── ui/        Screens and theme, with the beads in ui/strand
    ├── widget/    Home screen widget
    └── remind/    Daily reminder
```

Every push to `main` that changes `android/` is tested, built, signed and
published as a release by GitHub Actions. The last number of the version goes up
by itself; for a bigger step, change `khafi.version` in
`android/gradle.properties`.

An iPhone app in Swift is planned.

## Privacy

The app has no internet permission, so nothing you count is sent anywhere by it.
Your counts stay on your phone, and your phone's own backup may keep a copy.

## Credits

**Arabic** · [Reem Kufi](https://fonts.google.com/specimen/Reem+Kufi) · SIL OFL 1.1<br>
**Interface** · [Instrument Sans](https://fonts.google.com/specimen/Instrument+Sans) · SIL OFL 1.1

The font licenses are in [`licenses/`](licenses).

## License & Branding

The source code is licensed under [MIT](LICENSE). The **Tasbih Counter name, logo
and app icons are not licensed for reuse as your own branding**; see the
[branding policy](BRANDING.md).

## Contributing

Tested fixes, corrections and clear improvements are welcome. Please read
[CONTRIBUTING.md](CONTRIBUTING.md) first.

## More from us

Free and open source, with no ads.

<table>
  <tr>
    <td align="center" valign="top" width="25%">
      <br>
      <a href="https://github.com/teamsazen/rafeeq"><img src=".github/readme/apps/rafeeq.png" alt="Rafeeq app icon" width="96" height="96"></a><br><br>
      <a href="https://github.com/teamsazen/rafeeq"><b>Rafeeq</b></a><br>
      <b>Quran &amp; Prayer Times</b><br><br>
      Quran, prayer times with adhan, Qibla and Hijri calendar<br><br>
    </td>
    <td align="center" valign="top" width="25%">
      <br>
      <a href="https://github.com/teamsazen/asmaulhusna"><img src=".github/readme/apps/asmaulhusna.png" alt="Asma'ul Husna app icon" width="96" height="96"></a><br><br>
      <a href="https://github.com/teamsazen/asmaulhusna"><b>Asma'ul Husna</b></a><br>
      <b>99 Names</b><br><br>
      Learn the 99 Names of Allah with flashcards and tasbih<br><br>
    </td>
    <td align="center" valign="top" width="25%">
      <br>
      <a href="https://github.com/teamsazen/urdu-audio-quran"><img src=".github/readme/apps/urdu-audio-quran.png" alt="Urdu Audio Quran app icon" width="96" height="96"></a><br><br>
      <a href="https://github.com/teamsazen/urdu-audio-quran"><b>Urdu Audio Quran</b></a><br>
      <b>Shamshad Ali Khan</b><br><br>
      Hear the Urdu translation and read each word as it is spoken<br><br>
    </td>
    <td align="center" valign="top" width="25%">
      <br>
      <a href="https://github.com/teamsazen/fajrbuddy"><img src=".github/readme/apps/fajrbuddy.png" alt="FajrBuddy app icon" width="96" height="96"></a><br><br>
      <a href="https://github.com/teamsazen/fajrbuddy"><b>FajrBuddy</b></a><br>
      <b>Mission Alarms</b><br><br>
      A Fajr alarm that stops only when you are truly awake<br><br>
    </td>
  </tr>
</table>
