# Grammatica! – stable identifiers (DO NOT BREAK)

Future updates must keep the user's progress. Everything listed here is persisted
(directly or indirectly) and must **never be renamed, reused or removed**. Only add.

## App identity
| What | Value |
|---|---|
| applicationId / namespace | `com.italiangrammar.app` |
| Signing | default debug keystore `~/.android/debug.keystore` (Kali machine) |
| DataStore file | `grammatica_progress` (Preferences DataStore) |

`versionCode` must increase with every release (v1.0 = 1).

## DataStore keys (`data/ProgressRepository.kt`, object `Keys`)
| Key | Type | Meaning |
|---|---|---|
| `xp_total` | Int | total XP |
| `streak_count` | Int | current daily streak |
| `streak_best` | Int | longest streak |
| `streak_last_day` | String `yyyy-MM-dd` | last day with a finished activity |
| `manual_unlocks` | StringSet | chapter ids unlocked via "Kapitel überspringen" |
| `rules_seen` | StringSet | chapter ids whose rule card was shown |
| `srs_cards` | StringSet | Leitner cards, each `"<verbId>:<tenseId>|<box 1-6>|<yyyy-MM-dd due>"` |
| `blitz_best` | Int | Blitzrunde high score |
| `combo_best` | Int | best combo ever |
| `steps_passed_<chapterId>` | Int | number of passed steps (steps are passed in order) |
| `best_stars_<stepId>` | Int 0-3 | best star rating of a step |

The repository never deletes keys; unknown keys (e.g. from future versions) are ignored.

## Chapter ids (`data/Catalog.kt`, order = path order)
`articoli`, `preposizioni`, `presente_regolare`, `presente_irregolare`, `riflessivi`,
`aggettivi_possessivi`, `passato_avere`, `passato_essere`, `imperfetto`, `futuro`

* Chapters may be **inserted anywhere** in the path later – progress is keyed by id.
  Unlocking: chapter is open if it is the first one, the previous one is completed,
  it was manually unlocked, or it already has progress (so inserting never re-locks).
* Planned ids (reserve, don't reuse for anything else): `pronomi_diretti`, `pronomi_indiretti`,
  `ci_ne`, `pronomi_combinati`, `condizionale`, `imperativo`, `trapassato`, `comparativi`,
  `relativi`, `congiuntivo_presente`, `congiuntivo_passato`, `congiuntivo_imperfetto`,
  `periodo_ipotetico`, `passato_remoto`, `gerundio`, `passivo`, `si_impersonale`, `discorso_indiretto`.

## Step ids
`<chapterId>_s<n>` (n starts at 1). `steps_passed_<chapterId>` counts steps in order, so
**steps may only be appended** at the end of a chapter, never inserted or removed.

## Exercise ids
`<stepId>_<nn>` – generated from the position inside the step (`data/Dsl.kt`).
Not persisted in v1.0, but keep them stable anyway: **append** new exercises at the end of a step.

## Verb ids (`data/VerbCatalog.kt`)
Verb id = infinitive (`andare`, `alzarsi`, …). Used in SRS cards. Only append verbs.

## Tense ids (`data/Verbs.kt`, enum `Tense`)
`presente`, `passato_prossimo`, `imperfetto`, `futuro` – used in SRS cards.
Future tenses get new ids (e.g. `condizionale`, `congiuntivo_presente`, `imperativo`, `trapassato`).

## Verb group ids (enum `VerbGroup`)
`are`, `ere`, `ire`, `isc`, `irregolari`, `riflessivi`.

## v1.1 – Kurs (course path A1 → C1) – only ADDED ids, no new DataStore keys
Course units are `Chapter`s wrapped in `CourseUnit` (`data/course/`), so they reuse the existing key families
with NEW ids. **Never rename/reuse these; steps and exercises are append-only, exactly like grammar chapters.**

| Id | Used in keys |
|---|---|
| `a1u1` … `a1u5` (Kurs A1, Spunti elementare 1, Unità 1–5) | `steps_passed_<unitId>`, `rules_seen` (unit id = "Überblick" card seen), `manual_unlocks` (skipped unit) |
| `a1u<n>_s<k>` (step ids: vocabulary groups first, then "Lücken & Sätze", "Übersetzen & Hören", "Lesen") | `best_stars_<stepId>` |

* Future levels: `a2u1…`, `b1u1…`, `b2u1…`, `c1u1…` (reserved prefixes) – add `CourseLevel(...)` entries in `CourseCatalog`.
* Course ids never collide with grammar ids (tested). Grammar chapter ids/keys are unchanged.
* Exercise ids of vocabulary steps are generated deterministically from the word list order:
  **only append words to the end of a group / new groups at the end of a unit's vocabulary – never reorder or delete words**
  (a new vocabulary group must be added after existing steps, as a new unit, or the step ids would shift).
