# NEXORA

NEXORA is a Persian-first Android personal productivity app built natively with Kotlin and Jetpack Compose. It combines planning, money, habits, fitness and an action-capable assistant in one private app.

- Package: `com.nexora.app`
- Android 8.0+ (`minSdk 26`), target SDK 34
- Default language: Persian; calendar: Jalali; currency: Toman
- Stable release candidate: `1.8.0` (`versionCode 25`)
- Default design: detailed dark conceptual UI; optional Liquid Glass can be enabled by the user

## Product features

- Simple and advanced UI modes with first-run onboarding and replayable tutorials
- Concept dashboard with a focus card, NEXORA bank card, activity rings and AI insights
- Tasks with a daily focus card and priorities
- Jalali/Gregorian calendar with a daily timeline and coloured event cards
- Habits with momentum cards, streaks and 30-day heatmaps
- Goals with journey cards, milestones and visual progress stations
- Simple and advanced finance, budgets, savings and debt tracking in Toman
- Fitness logging, quick workouts, weekly activity rings and achievements
- Notes, journal, projects, learning and analytics
- Profile with live badges and accessibility controls
- Optional Liquid Glass inspired by iOS 26, disabled by default
- Persian offline speech recognition using the Apache-2.0 Vosk mobile model
- Assistant actions with confirmation for income/expense, workouts, tasks/reminders, events and goals
- Android launcher shortcuts for assistant, tasks, finance and fitness

## Design and performance

The default interface uses detailed, module-specific visual components rather than repeating generic cards: a bank card for finance, activity rings for fitness, a timeline for calendar, focus progress for tasks, goal journeys and habit momentum cards.

Liquid Glass remains available as an optional user setting. List cards avoid expensive shadows, while stronger effects are reserved for floating controls. Reduced-motion controls and cached drawing primitives keep the interface responsive without removing the visual identity.

Glisse is a React/TypeScript reference and is not bundled into the Android runtime. See `NEXORA/GLISSE_VENDORING.md`, `NEXORA/vendor/glisse` and `AGENTS.md`.

## Build

Requirements: JDK 17 and Android SDK 34.

```bash
git clone --recurse-submodules https://github.com/mahdiata1390-droid/Apps.git
cd Apps
./gradlew assembleDebug testDebugUnitTest
```

The build downloads pinned Vazirmatn font files and the Persian Vosk model, then bundles them into the APK. Downloads use retries to tolerate temporary network and Maven failures. The debug package is `com.nexora.app.debug`; the optimized test package is `com.nexora.app.fast`.

## CI outputs

- `Build APK`: debug APK, optimized fast APK, unit-test reports and automatic failure diagnostics on every push to `main`
- `Release (signed)`: signed APK and AAB after unit tests and release lint pass

Only `build-apk.yml` and `release.yml` are retained. Temporary patch workflows have been removed.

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

## Release checklist

1. Install the fast APK and test fresh onboarding plus simple/advanced modes.
2. Verify tasks, calendar, habits, goals, finance and fitness data creation.
3. Test typed and offline voice assistant actions, including confirmation cards.
4. Verify profile, achievements, shortcuts and back navigation.
5. Test both the default design and optional Liquid Glass mode.
6. Run the signed release workflow with the production keystore.
7. Install the signed APK as an update over the previous production build and confirm data remains intact.
8. Upload the signed AAB or APK to Myket with the 1.8.0 release notes.

## Quality checks

- Unit tests cover Jalali conversion and assistant command parsing.
- Room migration coverage validates upgrades through database version 3.
- The release workflow runs unit tests and `lintRelease` before signing.
- Build failures automatically create a diagnostics issue with the exact Gradle/Kotlin error.
- An in-app crash report can be copied after a fatal error.

## Versioning

Increment both `versionCode` and `versionName` in `app/build.gradle.kts` before every Myket upload. Never reuse a version code.

## Licensing

Glisse remains under its upstream MIT licence in the submodule. Vazirmatn and Vosk assets retain their upstream licences and attributions.
