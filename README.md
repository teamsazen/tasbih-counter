# Khafi

A tasbih you don't have to look at. Your thumb counts, and vibration tells you where you are.

*Khafi* means hidden or quiet, as in dhikr khafi, remembrance said silently.

## What you feel

| Moment | Signal |
| --- | --- |
| Each count | one short click |
| Set done | two medium pulses |
| Round complete | three long pulses |

## Two designs, one app

- **Strand**: a cord of beads you pull with your thumb. The screen takes the colour of the beads.
- **Ring**: a progress ring with soft cards, in evergreen and brass.

Switch between them in Settings.

## Android

Kotlin and Jetpack Compose, Android 8.0 and up. No account, no tracking, and no internet permission.

```
cd android
./gradlew installDebug        # run it
./gradlew test                # counting rules, streaks, reminder times
```

- `core`: counting rules in plain Kotlin
- `app/data`: Room, settings, presets
- `app/feel`: vibration and sound
- `app/ui/strand`, `app/ui/ring`: the two designs
- `app/widget`, `app/remind`: home screen widget and daily reminder

## iOS

Comes next, in `ios/`.

Fonts are under the Open Font License, see `licenses/`.
