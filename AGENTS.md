# Repository instructions for coding agents

## NEXORA Android app
- This repository is a native Android Kotlin/Jetpack Compose app. Preserve the existing architecture and working features.
- Before changing UI, inspect the current screens, theme, navigation, localization, and performance characteristics.
- For the Glisse design reference, read `NEXORA/GLISSE_VENDORING.md` and initialize the submodule with `git submodule update --init --recursive` if it is missing.
- Read `NEXORA/vendor/glisse/skills/glisse/SKILL.md`, `NEXORA/vendor/glisse/skills/glisse/components.md`, and relevant theming/rules documentation before using Glisse as a reference.
- Inspect upstream source only as needed. Glisse is React/TypeScript/CSS; do not import TSX into Kotlin or assume it is a native Android dependency.
- Do not introduce a WebView solely to embed Glisse. Prefer performant native Jetpack Compose implementations inspired by its visual system unless a WebView is explicitly justified and approved.
- Preserve MIT license notices and attribution for any reused upstream code. Keep the submodule contents untouched and update its pinned commit only deliberately.
- Validate Persian RTL and English LTR, light/dark behavior if supported, accessibility, navigation, state restoration, and build/tests. Avoid heavy blur/animation effects that cause jank on mid-range devices.
