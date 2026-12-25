<div align="center">
  <p><a href="https://github.com/teamsazen/tasbih-counter/releases/latest"><img src=".github/readme/icon.png" alt="Tasbih Counter app icon: a loop of white prayer beads on black" width="112" height="112"></a></p>
  <h1>Tasbih Counter</h1>
  <p>A tasbih you don't have to look at.<br>Your thumb counts, and vibration tells you where you are.</p>
  <p><a href="https://github.com/teamsazen/tasbih-counter/releases/latest"><img src="https://img.shields.io/badge/Download%20APK-111113?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK" height="44"></a>
  <a href="https://tasbihcounter.teamsazen.com"><img src="https://img.shields.io/badge/Open%20the%20web%20counter-E5E6E8?style=for-the-badge" alt="Open the web counter" height="44"></a></p>
  <p>
    <a href="https://github.com/teamsazen/tasbih-counter/releases/latest"><img src="https://img.shields.io/github/v/release/teamsazen/tasbih-counter?label=release&color=111113" alt="Latest release"></a>
    <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0 and up">
    <img src="https://img.shields.io/badge/iPhone-iOS%2026%2B-111113?logo=apple&logoColor=white" alt="iPhone, iOS 26 and up">
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
    <img src="https://img.shields.io/badge/Swift-SwiftUI-F05138?logo=swift&logoColor=white" alt="Swift and SwiftUI">
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-green" alt="MIT License"></a>
  </p>
  <p>
    <a href="#what-you-feel">What you feel</a> ·
    <a href="#features">Features</a> ·
    <a href="#install">Install</a> ·
    <a href="CHANGELOG.md">What's new</a> ·
    <a href="#build">Build</a> ·
    <a href="#contributing">Contributing</a>
  </p>
</div>

<p align="center">
  <b>Android</b><br><br>
  <img src=".github/readme/screens/android/counter-light.png" alt="Android. The counter at 24 of 33, over a hanging cord of black beads" width="19%">
  <img src=".github/readme/screens/android/dhikr-light.png" alt="Android. The list of dhikr to choose from" width="19%">
  <img src=".github/readme/screens/android/history-light.png" alt="Android. History: today, the last weeks and all time" width="19%">
  <img src=".github/readme/screens/android/settings-light.png" alt="Android. Settings: beads, theme and vibration" width="19%">
  <img src=".github/readme/screens/android/counter-lapis.png" alt="Android. The counter with lapis beads, the whole app in blue" width="19%">
</p>

<p align="center">
  <b>iPhone</b><br><br>
  <img src=".github/readme/screens/iphone/counter-light.png" alt="iPhone. The counter at 24 of 33, over a hanging cord of black beads" width="19%">
  <img src=".github/readme/screens/iphone/dhikr-light.png" alt="iPhone. The list of dhikr to choose from" width="19%">
  <img src=".github/readme/screens/iphone/history-light.png" alt="iPhone. History: today, the last weeks and all time" width="19%">
  <img src=".github/readme/screens/iphone/settings-light.png" alt="iPhone. Settings: beads, theme and vibration" width="19%">
  <img src=".github/readme/screens/iphone/counter-lapis.png" alt="iPhone. The counter with lapis beads, the whole app in blue" width="19%">
</p>

## What you feel

<img src=".github/readme/feel-light.svg" alt="Each count: one short click. 33 and 66: two medium pulses. 100, or the end of your round: three long pulses." width="100%">

These are the app's real patterns. The three long pulses also mark the end of a
round of any other size.

You can turn off the signal at 33, 66 or 100 in Settings. That bead then feels
like any other. Vibration can be soft, medium or strong.

## Features

- **Opens ready to count**, on the dhikr you used last
- **One swipe, one bead**: it stays under your finger all the way. Swipe left to
  count, right to take one back. Or just tap anywhere
- **Pocket mode**: a black screen that counts. One finger counts, two undo, and
  holding leaves
- **Volume buttons** on Android: up counts, down undoes
- **Action button, Back Tap and Siri** on iPhone count without the screen
- **Tasbih Fatimah** in 33, 33 and 34, moving to the next phrase by itself
- **Ready phrases**: tap the words to change them. Or add your own, with
  a target of 33, 99, 100, any number, or none
- **Eight kinds of beads**: black and white, jade, amber, carnelian, turquoise,
  olive wood, rose quartz and lapis. The whole app takes their colour
- **Light and dark**: black beads by day, white ones in the dark
- **History**, with the days you counted in a row
- **Home screen widget** that counts, a daily reminder, and bead sounds if you want them
- **Fully offline**: no account, no ads, no tracking

## Install

**Android.** Download the APK from the [latest release](https://github.com/teamsazen/tasbih-counter/releases/latest)
and open it on your phone. Android may ask you to allow installs from your
browser. Newer versions install over the old one and keep your counts.

**iPhone.** It is not in the App Store yet. With a Mac and Xcode you can
[build it](#iphone) and put it on your own iPhone. Or open the web counter in
Safari and tap Share, then Add to Home Screen.

**Any browser.** [tasbihcounter.teamsazen.com](https://tasbihcounter.teamsazen.com)
is the same counter with nothing to install, and it works offline after the first visit.

What changed in each version is in the [changelog](CHANGELOG.md).

## Build

### Android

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
    ├── ui/        Screens and theme, with the beads in ui/drape
    ├── widget/    Home screen widget
    └── remind/    Daily reminder
```

Every push to `main` that changes `android/` is tested, built, signed and
published as a release by GitHub Actions. The last number of the version goes up
by itself; for a bigger step, change `khafi.version` in
`android/gradle.properties`.

### iPhone

You need Xcode 26, [XcodeGen](https://github.com/yonaskolb/XcodeGen), and an Apple
Developer team that can use App Groups: the app and its widget share the counts
through one.

```bash
cd tasbih-counter/ios
(cd TasbihCore && swift test)                                # counting rules, swipes and streaks
cp Config/Local.xcconfig.example Config/Local.xcconfig       # put your team ID in it
xcodegen && open TasbihCounter.xcodeproj
```

```text
ios/
├── TasbihCore/       Counting rules, in plain Swift
├── TasbihCounter/    The iPhone app, a folder for each feature
└── TasbihWidget/     Home Screen and Lock Screen widget
```

### Website

Needs Node 22.23.4 or newer. It is made with Astro and plain TypeScript.

```sh
cd website
npm install
npm run dev
npm test
```

## Privacy

Nothing you count is sent anywhere by the app. On Android it goes online for one
thing: once a day it asks GitHub for the number of the newest version, and you can
turn that off in Settings. The iPhone app never goes online.
Your counts stay on your phone, and your phone's own backup may keep a copy. On the website they stay in your browser. The full text is in the
[privacy policy](https://tasbihcounter.teamsazen.com/privacy).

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
