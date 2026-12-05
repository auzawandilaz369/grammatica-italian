# Grammatica! – changelog and notes (German, historical)

Italian grammar trainer (German UI) for Android – black/green, made for the Galaxy S24 Ultra.

## Build
```
./gradlew testDebugUnitTest assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

Toolchain: Kotlin 2.2.20, Compose BOM 2025.12.01, AGP 8.13.2, Gradle 8.13, compile/target SDK 36,
min SDK 26, JDK 17–21 (JDK 25 does not work with Gradle 8.13).

## v1.1: Kurs A1
New **Kurs** (home screen → "Kurs A1 → C1"): 5 A1 units based on the topics of *Spunti: Italiano elementare 1* (Leisawitz & Viale, Muhlenberg College, CC BY-NC-SA), solo exercises only (vocab intro + quiz, gap fill, translation DE↔IT, word order, TTS listening/dictation, short readings). Units link to the matching grammar chapters. Sources screen with attribution. Data model in `data/course/` – add A2–C1 by adding units.

## Features (v1.0)
* Learning path with 10 chapters (Artikel → Futuro semplice), each with a rule card and 3–4 steps.
* Exercise types: multiple choice, typed gap fill, conjugation table (6 persons), sentence
  transformation, find-the-error, word ordering. Wrong answers come back later in the same session.
  Pass = 70 % correct on the first try; stars at 70/85/95 %.
* Typed answers ignore case, extra spaces and final punctuation; a missing accent is accepted with a hint.
* Konjugationstrainer (free choice of unlocked tenses + verb groups, 84 verbs).
* Wiederholen: Leitner spaced repetition (1/3/7/14/30/60 days) for irregular forms + your mistakes.
* Blitzrunde: 60-second multiple-choice conjugation sprint with high score.
* XP, levels, daily streak, combo counter, confetti for 3 stars, Italian TTS for examples.
* "Regeln" lookup area with all rule cards.

## Structure
* `data/` – content model, DSL, chapters (`data/content/`), verbs, DataStore repository
* `logic/` – answer checking, session queue, SRS, progress/unlock rules, quiz generation (pure Kotlin, unit-tested)
* `ui/` – Compose screens

**Before changing anything persistent read [KEYS.md](KEYS.md).**


## v1.2 – Lernfluss
* **Kein Wörter-Überblick mehr vorab.** Jeder Wortschritt zeigt 5–8 neue Wörter, jedes auf einer eigenen Karte (Italienisch, Deutsch, Vorlesen),
  übt sie in Runden von 3–4 Wörtern gleich danach (Auswahl, Hören, Tippen) und fragt nur bereits gezeigte Wörter.
  Lücken-/Satz-Schritte beginnen mit ihren Grammatik-Karten, Lese-Schritte mit dem Text.
* **Wiederholen (Abstände):** jedes gelernte Wort und jede Satzaufgabe hat einen Termin (Leitner, 1·2·4·8·16·32 Tage, `course_srs`).
  Falsch → heute wieder fällig, richtig → weiter nach hinten. Jede Lektion mischt ca. ⅓ Wiederholungsfragen früherer Lektionen/Units ein;
  „Wiederholen“ auf Home und im Kurs startet eine kurze Runde nur mit Fälligem.
* **Migration v1.1 → v1.2:** bestandene Units bleiben bestanden, Teilfortschritt wird auf denselben Inhalt abgebildet, Sterne wandern mit,
  Bereits-Gelerntes landet gestaffelt im Wiederholungsplan. Siehe KEYS.md.


## v1.3 – Nochmal üben & Fortschritt zurücksetzen
* Ein abgeschlossener Schritt oder ein abgeschlossenes Kapitel öffnet den Schritt selbst (Wortkarten und Aufgaben),
  nicht den Modus „Wiederholen“. Fällige Wiederholungen kommen nur über den Knopf „Wiederholen · N fällig“.
* Unter ⚙ Einstellungen kannst du den Fortschritt zurücksetzen (eine Unit, den ganzen Kurs, nur die Grammatik, oder alles),
  jeweils mit einer zweistufigen Bestätigung. Es wird nichts von allein gelöscht, und die Speicher-Schlüssel bleiben dieselben.

## v1.4 – A1 nach dem Buch
Kurs A1 folgt jetzt Kapitel für Kapitel dem PDF von *Spunti: Italiano elementare 1* (Unità 1–6, CC BY-NC-SA): Wortschatz, Tabellen,
Regeln und Beispielsätze aus dem Buch, deutsche Erklärungen/Übersetzungen und Solo-Übungen eigene Arbeit; Lesetexte „Davide“,
„Sara e Valeria“ und „Amadou“ sind gekürzte Buchtexte. Neue Unit 6 (passato prossimo, Urlaub, Feiertage). Lernfluss, SRS, Replay, Reset unverändert.
