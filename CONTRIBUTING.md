# Contributing to Tasbih Counter

Thank you for wanting to help. Tasbih Counter is small, free and open source.
People count their dhikr with it, so every change is checked carefully.

## What helps

- **A bug you found and fixed**, on a phone you can name
- **Vibration on other phones**: motors differ a lot, so tell us how the signals
  feel on yours
- **Accessibility**: TalkBack, large text, contrast
- **A correction to a phrase**, its transliteration or its meaning, with a
  reliable source
- **A clear improvement** you can show before and after

Please do **not** send:

- Renaming, reformatting or rewriting code that already works
- New libraries or SDKs, ads, trackers, or anything that needs an account or the
  internet
- Religious content without a source
- Changes to the name, logo, icon or branding (see [BRANDING.md](BRANDING.md))

Not sure? [Open an issue](https://github.com/teamsazen/tasbih-counter/issues) first.

## Rules for a pull request

1. `cd android && ./gradlew test :app:lintRelease` passes. Counting rules live in
   `core`; a change there needs a test. GitHub runs the
   same checks on your pull request.
1. For the iPhone app, `cd ios/TasbihCore && swift test` passes. The counting and swipe
   rules are the same on both phones, so change them in both places.
1. Add a line to `CHANGELOG.md` if people will notice the change.
2. You used the change on a **real phone**, in **light and dark**. Vibration
   cannot be judged on an emulator.
3. Counts, history and settings still there after an update. Keep the application
   ID `app.khafi` and the way data is saved.
4. One change per pull request, small and focused.

Say what you changed, why, how you tested it (phone and Android version), and add
before and after screenshots for anything visible.

## Reporting a problem

Open an [issue](https://github.com/teamsazen/tasbih-counter/issues) with what
happened, what you expected, the steps to make it happen again, your phone and
Android version, and the app version from the bottom of Settings.

By contributing, you agree that your contribution is licensed under the
[MIT License](LICENSE).

Thank you, and may Allah reward you.
