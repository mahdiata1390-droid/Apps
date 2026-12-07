# NEXORA

NEXORA is a native Android personal productivity app built with Kotlin and Jetpack Compose. It brings tasks, calendar, habits, goals, finance, notes, projects, learning, journal, analytics and an AI assistant into one app, with a Persian (RTL) first interface and an English (LTR) option.

- Package: `com.nexora.app`
- Min SDK 26 (Android 8.0), target/compile SDK 34
- Default language: Persian, default currency: Toman, default calendar: Jalali
- Design: native Compose "liquid glass" material inspired by iOS 26 and the [Glisse](https://github.com/0kzh/glisse) design reference

## Features

| Area | What it does |
|---|---|
| Dashboard | Daily progress, quick access, today's tasks, next event, habits, goals, finance summary, weekly chart |
| Tasks | Lists with filters (today, overdue, done), checklists, reminders |
| Calendar | Jalali and Gregorian month grid, events with reminders and recurrence |
| Habits | Daily check-ins, streaks, completion rate |
| Goals | Goals with milestones and progress |
| Finance | Transactions, budgets, balance, income and expense in Toman |
| Notes, Journal, Projects, Learning | Personal knowledge and planning modules |
| Assistant | Built-in AI chat |
| Profile | Name and bio, shown in the dashboard greeting |
| Settings | Language, currency, calendar, theme, backup and restore |

## Project structure

```
app/src/main/java/com/nexora/app/
  data/        Room database, DAOs, repositories, DataStore settings
  design/      Theme, LiquidGlass material, shared components, premium screen parts
  ui/          Screens and navigation (AppNav)
  util/        Date, Jalali calendar and number formatting (Time.kt)
NEXORA/
  GLISSE_VENDORING.md   How the Glisse reference is used
  vendor/glisse         Glisse source as a pinned Git submodule (reference only)
```

Glisse is a React/TypeScript library. It is kept only as a design reference; NEXORA implements the same visual language natively in Compose. See `NEXORA/GLISSE_VENDORING.md` and `AGENTS.md`.

## Build

Requirements: JDK 17 and the Android SDK (platform 34).

```bash
git clone --recurse-submodules https://github.com/mahdiata1390-droid/Apps.git
cd Apps
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The debug build installs as `com.nexora.app.debug`, so it can sit next to the store version.

## Continuous integration

| Workflow | Trigger | Output |
|---|---|---|
| `Build APK` (`build-apk.yml`) | Every push to `main`, or manual | Debug APK artifact `Apps-debug-apk` plus unit test reports |
| `Release (signed)` (`release.yml`) | Manual run, or pushing a tag like `v1.2.3` | Signed release APK `NEXORA-release-apk` and AAB `NEXORA-release-aab` |

## Signed release for Myket

The release workflow refuses to build if signing secrets are missing, and it fails if the APK ends up signed with the debug key. Add these in **Settings > Secrets and variables > Actions > New repository secret**:

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | Your `.jks` or `.keystore` file encoded as base64 |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias |
| `KEY_PASSWORD` | Key password |

Encode the keystore:

```bash
base64 -w 0 release.keystore      # Linux
base64 -i release.keystore        # macOS
```

Then open **Actions > Release (signed) > Run workflow**. Download the APK or AAB from the run's Artifacts.

Keep the same keystore forever. Updates signed with a different key cannot be installed over the existing app, and Myket will reject them. Never commit the keystore or `keystore.properties`; both are in `.gitignore`.

For local release builds, create `keystore.properties` in the project root:

```
storeFile=release.keystore
storePassword=...
keyAlias=...
keyPassword=...
```

## Versioning

Bump `versionCode` and `versionName` in `app/build.gradle.kts` before every store upload. `versionCode` must always increase.

## License and attribution

Glisse is MIT licensed by its authors; its license is kept inside the submodule.
