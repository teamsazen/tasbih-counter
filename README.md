# Tasbih Counter

A tasbih you don't have to look at. Your thumb counts, and vibration tells you where you are.

**[Download for Android](https://github.com/teamsazen/tasbih-counter/releases/latest)**

## What you feel

| Moment | Signal |
| --- | --- |
| Each count | one short click |
| Set done | two medium pulses |
| Round complete | three long pulses |

The signals at 33, 66 and 100 can each be turned off in Settings. That bead then feels like any other.

## How it looks

A cord of beads you pull with your thumb. Black and white by default: black beads by day, white ones in the dark. Settings has seven more kinds, and the whole app takes their colour.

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
- `app/ui/strand`: the beads and the cord
- `app/widget`, `app/remind`: home screen widget and daily reminder

## iOS

Comes next, in `ios/`.

Fonts are under the Open Font License, see `licenses/`.

## Releases

Every push to `main` that touches `android/` is tested, built, signed, tagged and published on the releases page. The last number goes up by itself. For a bigger step, change `khafi.version` in `android/gradle.properties`.
