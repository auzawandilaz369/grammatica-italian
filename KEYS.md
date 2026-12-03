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

## v1.2 – Lernfluss (Bok!-style) + course spaced repetition – NEW keys, nothing renamed

New DataStore keys (added, existing ones untouched):

| Key | Type | Meaning |
|---|---|---|
| `course_srs` | StringSet | spaced-repetition items of the course, each `"<itemId>\|<box 1-6>\|<yyyy-MM-dd due>\|<lapses>"` (the 4th field is optional when reading) |
| `course_layout` | Int | step layout of the course: missing = v1.1 layout, `2` = v1.2 chunk layout (set once by the migration) |

SRS item ids (stable; never reuse):
* `w:<unitId>:<italian word>` – one vocabulary word (asked as IT→DE, DE→IT, listening, typing – rotates with box + lapses)
* `e:<exerciseId>` – one sentence exercise of a course step (gap / translate / order / dictation / listening)

Schedule (`logic/CourseSrs.kt`): intervals per box `1, 2, 4, 8, 16, 32` days. First contact: correct → box 1, due tomorrow; wrong → box 1, due today.
Due review: correct → one box up, due in that box's interval; wrong → two boxes down (min 1), due today, `lapses+1`.
Items not yet due may be mixed in as extra practice (a mistake counts as a lapse, a hit changes nothing).

### Course step layout changed (v1.1 → v1.2) – migrated, ids of units unchanged
A word group is now cut into `ceil(n/8)` steps of 5-8 words (`CourseLayout.chunkSizes`), so the units have 9-10 steps (v1.1: 6):
`a1uN_s1…` = word chunk steps (one card per word → practice in rounds of 3-4 words), then "Lücken & Sätze", "Übersetzen & Hören", "Lesen".
The one-time migration (`logic/CourseMigration.kt`, marker `course_layout = 2`) maps v1.1 progress onto the same CONTENT:
`steps_passed_<unit>` (a completed unit stays completed; a passed word group = all its chunks passed; never lower),
`best_stars_<unit>_s<k>` follow their content, everything already passed is seeded into `course_srs` (box 2/3, staggered over 6 days).
From now on the rule is again: **append only** – never reorder/insert/delete words in a group or steps in a unit (item ids, step ids and
exercise ids are positional). A new layout needs a new `course_layout` number and a new migration.
Exercises must only ask words that were taught (card shown) earlier in the course – enforced by `CourseLearningTest.introduceBeforeAsk`.

## v1.3 – Replay of completed steps + user-triggered reset – no new DataStore keys

* Replaying a completed step (course unit or grammar chapter) shows that step's own content only.
  Due review items are mixed only into a course step that is being done for the first time.
  "Wiederholen · N fällig" remains the only entry to review mode. Replays never lower `steps_passed_*` / `best_stars_*`;
  answers still update `course_srs` / `srs_cards`.
* Progress reset lives in Einstellungen. It is **user-triggered only** (never automatic) and only **clears values**
  of existing keys (0, empty string, empty set). Keys are never renamed, reused or removed; ids stay unchanged.
  Scopes: one course unit, the whole course (`course_srs` included), grammar chapters (`srs_cards` included),
  or everything (XP, streak, `streak_last_day`, blitz/combo records too). `course_layout` is left as-is so the
  v1.1→v1.2 migration does not run again.

## v1.4 – A1 content follows the Spunti book (Unità 1–6) – no new DataStore keys, `course_layout` = 3

* Unit ids stay `a1u1`…`a1u5`; **NEW unit `a1u6`** (book unit 6: passato prossimo, Urlaub, Feiertage, Zeitadverbien).
  Word groups, steps and exercises were rewritten from the book chapters, so step counts changed again
  (a1u1 13 … see `CourseCatalog`). Step ids stay `a1uN_sK`, SRS ids stay `w:<unit>:<italian>` / `e:<exerciseId>`.
* One-time migration (`logic/CourseMigration.kt`, marker `course_layout` 2 → 3, v1.1 layout 0 is mapped directly):
  `steps_passed_<unit>` / `best_stars_<unit>_s<k>` are mapped by SHARE of the unit (completed stays completed, partial keeps
  at least its share rounded up but never "completed", stars follow position, never lowered).
  `course_srs`: items of words that still exist are kept untouched, items of removed words and all old `e:` items
  (positional ids that now point to other exercises) are dropped, everything inside the passed steps is seeded again.
  Grammar progress, XP, streak, unlocks, rules_seen, records are untouched. Nothing renamed or removed.
* Rule from now on: append-only per layout; a new layout needs a new `course_layout` number + migration.
