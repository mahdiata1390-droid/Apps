# Changelog

## 1.8.0

### Added
- New detailed conceptual design as the default interface
- Optional Liquid Glass setting, disabled by default
- NEXORA bank card for finance balances, income and expenses
- Fitness activity rings for weekly minutes, calories and sessions
- Daily calendar timeline with coloured event cards, times and locations
- Goal journey cards with milestone stations and visual progress
- Daily focus card for tasks with completion and overdue status
- Habit momentum cards with streak, weekly completion and heatmap context
- Assistant command deck with local, cloud and listening states
- Conceptual module launch cards in the More screen
- Dashboard AI insights combining tasks, habits and financial state

### Improved
- Dashboard now acts as a command centre with focus, finance, activity and AI sections
- Assistant message bubbles, status presentation and action discovery
- Module-specific visuals replace repeated generic cards
- Simple and advanced modes retain their distinct information density
- Network retry handling for font, voice-model and dependency downloads
- Automatic CI failure diagnostics and cleaner workflows

### Preserved
- Persian-first onboarding, Jalali calendar and Toman formatting
- Offline Persian Vosk speech recognition
- Confirmed assistant actions for finance, fitness, tasks, events and goals
- Achievements, Android shortcuts, haptics, sound and reduced motion
- Existing Room data, reminders, recurrence and conflict handling

## 1.6.0

### Added
- Simple and advanced experiences with onboarding and guided tutorials
- Fitness module, quick workout logging and assistant workout actions
- Persian offline voice input with bundled Vosk model
- Assistant actions for finance, tasks/reminders, calendar events and goals
- Profile achievements calculated from real app data
- Android launcher shortcuts for assistant, tasks, finance and fitness

### Improved
- Native Liquid Glass visuals with cached reflections and lightweight scrolling cards
- Premium dashboard, tasks, calendar, habits, goals, settings, profile and More screens
- Simple finance flow with quick income/expense and recent activity
- Persian defaults, Toman formatting and Jalali conversion accuracy
- Motion, typewriter responses, typing indicator, Lottie feedback, haptics and sound controls
- Back navigation throughout internal screens
- Signed APK/AAB workflow for Myket

### Fixed
- Jalali conversion crash caused by floor division in the reference algorithm
- Assistant input being obscured by bottom navigation
- Compose performance regressions caused by shadows on list cards
- Currency selection and dashboard profile routing
- Multiple historical compile failures in Assistant, More and Simple Finance screens
