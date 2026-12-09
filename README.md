# NEXORA

NEXORA is a Persian-first Android personal productivity app built natively with Kotlin and Jetpack Compose. It combines planning, money, habits, fitness and an action-capable assistant in one private app.

- Package: `com.nexora.app`
- Android 8.0+ (`minSdk 26`), target SDK 34
- Default language: Persian; calendar: Jalali; currency: Toman
- Current product line: `1.6.x`
- Design: native Liquid Glass inspired by iOS 26 and the pinned Glisse reference

## Product features

- Simple and advanced UI modes with first-run onboarding and replayable tutorials
- Dashboard, tasks, reminders, Jalali/Gregorian calendar, habits and goals
- Simple and advanced finance, budgets, savings and debt tracking in Toman
- Fitness logging, quick workouts, weekly totals and streak-oriented achievements
- Notes, journal, projects, learning and analytics
- Profile with live badges and accessibility/performance controls
- Theme accents (purple, blue, green, gold), glass strength, larger text, reduced motion and battery saver
- Persian offline speech recognition using the Apache-2.0 Vosk mobile model
- Assistant actions with confirmation for income/expense, workouts, tasks/reminders, events and goals
- Android launcher shortcuts for assistant, tasks, finance and fitness

## Design and performance

Liquid Glass is implemented in Compose. List cards avoid expensive shadows; strong glass is reserved for floating chrome. Users can reduce motion, lower glass intensity or enable battery saver without losing the glass visual language.

Glisse is a React/TypeScript reference and is not bundled into the Android runtime. See `NEXORA/GLISSE_VENDORING.md`, `NEXORA/vendor/glisse` and `AGENTS.md`.

## Build

Requirements: JDK 17 and Android SDK 34.

```bash
git clone --recurse-submodules https://github.com/mahdiata1390-droid/Apps.git
cd Apps
./gradlew assembleDebug testDebugUnitTest
```

The build downloads pinned Vazirmatn font files and the Persian Vosk model, then bundles them into the APK. The debug package is `com.nexora.app.debug`; the optimized test package is `com.nexora.app.fast`.

## CI outputs

- `Build APK`: debug APK, optimized fast APK and test reports on every push to `main`
- `Release (signed)`: signed APK and AAB after unit tests and release lint pass

## Myket signing

Create these GitHub Actions secrets:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

Run **Actions → Release (signed)**. The workflow refuses missing keys, rejects Android Debug signatures and uploads both APK and AAB. Keep the same keystore for every update.

For local release builds, create an ignored `keystore.properties`:

```properties
storeFile=release.keystore
storePassword=...
keyAlias=...
keyPassword=...
```

## Quality checks

- Unit tests cover Jalali conversion and assistant command parsing.
- Instrumented Room migration tests validate upgrades through database version 3.
- The release workflow runs unit tests and `lintRelease` before signing.
- An in-app crash report can be copied after a fatal error.

## Versioning

Increment both `versionCode` and `versionName` in `app/build.gradle.kts` before every Myket upload. Never reuse a version code.

## Licensing

Glisse remains under its upstream MIT license in the submodule. Vazirmatn and Vosk assets retain their upstream licences and attributions.
