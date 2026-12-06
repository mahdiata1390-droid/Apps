# Glisse UI reference for NEXORA

Glisse is included as a pinned Git submodule for design research and component reference.

- Upstream: https://github.com/0kzh/glisse
- Pinned upstream commit: `91ea5e93786588b57c952ba28add1a4192caecc0`
- Submodule path: `NEXORA/vendor/glisse`
- License: MIT (retain upstream license and attribution when reusing code)

## Initialize

```bash
git submodule update --init --recursive
```

Or clone with submodules:

```bash
git clone --recurse-submodules https://github.com/mahdiata1390-droid/Apps.git
```

## Important Android integration note

Glisse is a React/TypeScript/CSS library, while NEXORA is a native Android Kotlin/Jetpack Compose application. Do not import TSX components directly into Kotlin, and do not add a WebView or ship the Glisse demo by default. Read the upstream Agent Skill and component/theming documentation, inspect relevant source, then implement native Compose equivalents that preserve the intended visual language and interactions. Prioritize smooth performance, accessibility, RTL/Persian and LTR/English layouts, and existing app architecture. Keep the upstream submodule intact; do not copy or modify its files in place.
