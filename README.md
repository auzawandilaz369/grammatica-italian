# Grammatica! 🇮🇹

An Android app for learning **Italian from A1 up**: a step-by-step course with spaced repetition,
plus a grammar trainer with 10 chapters, a conjugation trainer and a 60-second blitz round.
The UI is in German (it was built for a German-speaking learner), the content is Italian.

<p align="center">
  <img src="docs/screenshots/01-course-overview.png" width="22%" alt="Course overview">
  <img src="docs/screenshots/02-explanation-card.png" width="22%" alt="Explanation card">
  <img src="docs/screenshots/03-new-word-card.png" width="22%" alt="New word card">
  <img src="docs/screenshots/04-exercise.png" width="22%" alt="Exercise">
</p>

## Features

- **Course A1 → C1** (A1 is complete: 6 units following the open textbook *Spunti: Italiano elementare 1*;
  A2–C1 are planned and the data model is ready for them).
- **Gradual teaching, no big vocabulary dump:** every step shows 5–8 new words, one card per word, and practises
  them right away. Only words you have already seen are quizzed.
- **Spaced repetition:** every learned word and sentence has a due date (Leitner boxes, 1/2/4/8/16/32 days).
  Each lesson mixes in about a third of review questions from earlier lessons; a "Wiederholen" button runs a review round.
- **Solo exercises only:** multiple choice, typed answers, gap fill, DE↔IT translation, word ordering,
  text-to-speech listening and dictation, short reading texts.
- **Grammar trainer:** 10 chapters (articles → futuro semplice), rule cards, 84 verbs, conjugation trainer, blitz round.
- XP, levels, daily streak, combo counter, Italian TTS.
- Progress is stored locally (Preferences DataStore). A two-step-confirmed reset is available in the settings; nothing is ever deleted automatically.
- Typed answers ignore case and extra spaces; a missing accent is accepted with a hint.

<p align="center">
  <img src="docs/screenshots/05-grammar-passato-prossimo.png" width="22%" alt="Grammar card: passato prossimo">
  <img src="docs/screenshots/06-sources-and-license.png" width="22%" alt="Sources and license screen">
</p>

## Tech stack

| | |
|---|---|
| Language / UI | Kotlin 2.2.20, Jetpack Compose (BOM 2025.12.01), Material 3 |
| Persistence | Preferences DataStore |
| Speech | Android TextToSpeech (Italian) |
| Build | Android Gradle Plugin 8.13.2, Gradle 8.13 |
| SDK | minSdk 26, compileSdk / targetSdk 36 |
| Tests | JUnit unit tests for answer checking, session logic, SRS, progress migration; Robolectric screenshot tests (opt-in) |

Architecture: `data/` (content model, DSL, chapters, course units, verbs, repository), `logic/` (pure, unit-tested Kotlin:
answer checking, session queue, SRS, unlock rules), `ui/` (Compose screens).
Identifiers that must stay stable so that users keep their progress are documented in [KEYS.md](KEYS.md).

## Build

Requires **JDK 21** (JDK 25 does not work with Gradle 8.13) and the Android SDK (Android Studio creates `local.properties` for you).

```bash
./gradlew testDebugUnitTest assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Screenshot tests (optional): `./gradlew testDebugUnitTest -Pshots`

## About this project

A personal project, built with AI assistance (**Grok Bot**): I describe what I want, the assistant writes and tests the code,
and I review and use the result. Fully AI-assisted – including the course data, so please expect the occasional error in the
content and report it as an issue.

## License

- **Source code:** [Apache License 2.0](LICENSE), Copyright 2026 Fabian Morgenstern (see [NOTICE](NOTICE)).
- **Course content** in [`app/src/main/java/com/italiangrammar/app/data/course/`](app/src/main/java/com/italiangrammar/app/data/course/): **CC BY-NC-SA 4.0** (not Apache-2.0), see below. It is for non-commercial use only; this applies to the course content, not to the code around it.

## Content license and attribution

The course content in [`app/src/main/java/com/italiangrammar/app/data/course/`](app/src/main/java/com/italiangrammar/app/data/course/)
is partly derived from

> **Spunti: Italiano elementare 1** – Daniel Leisawitz & Daniela Viale, Muhlenberg College.
> <https://open.muhlenberg.pub/italiano-elementare-1/>
> Licensed under [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 (CC BY-NC-SA 4.0)](https://creativecommons.org/licenses/by-nc-sa/4.0/).

Vocabulary, tables, rules and example sentences follow the textbook chapters; some reading texts are shortened versions of the
authors' texts. German explanations, translations and the exercises are my own work. **Changes were made** (selection, shortening,
translation into German, conversion into app exercises).
Because of this, the course content in that directory is licensed under **CC BY-NC-SA 4.0** as well (non-commercial use, attribution, share alike).
The app itself shows this attribution under *Quellen & Lizenz*.

Planned later levels may use other open materials (Torniamo a tavola!, D'accordo!, Perfetto!); they will be listed here when used.
The other content (grammar chapters, verb data) is original work.
