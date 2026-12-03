package com.italiangrammar.app.data

/**
 * Content model. All ids are STABLE and persisted indirectly (see KEYS.md):
 *  - Chapter.id  -> never rename, never reuse.
 *  - Step index  -> steps are only ever APPENDED to a chapter.
 *  - Exercise.id -> "<chapterId>_s<step>_<nn>", positional: only append exercises at the end of a step.
 */

data class Chapter(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val rule: RuleCard,
    val steps: List<Step>,
    /** Tenses that become available in the Konjugationstrainer once step 1 is passed. */
    val unlocksTenses: List<Tense> = emptyList(),
    /** Verb groups that become available in the Konjugationstrainer once step 1 is passed. */
    val unlocksGroups: List<VerbGroup> = emptyList(),
    /** Spaced-repetition cards added when the chapter is completed: verbId to tense. */
    val srsSeeds: List<Pair<String, Tense>> = emptyList(),
)

data class Step(
    val id: String,
    val title: String,
    val exercises: List<Exercise>,
    /** Course (v1.2): exercise id -> spaced-repetition item id ("w:<unit>:<word>" / "e:<exerciseId>"). */
    val srs: Map<String, String> = emptyMap(),
)

data class RuleCard(
    val title: String,
    val blocks: List<RuleBlock>,
)

sealed interface RuleBlock {
    /** Paragraph; supports **bold** markup. */
    data class Text(val text: String) : RuleBlock
    data class Heading(val text: String) : RuleBlock
    data class Table(val header: List<String>, val rows: List<List<String>>) : RuleBlock
    data class Examples(val items: List<Pair<String, String>>) : RuleBlock
    data class Tip(val text: String) : RuleBlock
}

sealed interface Exercise {
    val id: String

    /** Multiple choice: pick the right form for the blank. */
    data class Choice(
        override val id: String,
        val prompt: String,
        val sentence: String,
        val options: List<String>,
        val correct: Int,
        val explain: String,
        /** Course: reading text shown above the question (Lesen). */
        val context: String? = null,
        /** Course: German translation of [context], shown on demand. */
        val contextDe: String? = null,
    ) : Exercise {
        val answer: String get() = options[correct]
    }

    /** Typed gap fill. sentence contains "___". answers[0] is the canonical answer. */
    data class Gap(
        override val id: String,
        val prompt: String,
        val sentence: String,
        val answers: List<String>,
        val explain: String,
    ) : Exercise

    /** Fill all six persons of one verb in one tense. Forms come from VerbCatalog. */
    data class ConjTable(
        override val id: String,
        val verbId: String,
        val tense: Tense,
    ) : Exercise

    /** Rewrite the source sentence (e.g. Präsens -> Futuro). answers[0] is canonical. */
    data class Transform(
        override val id: String,
        val instruction: String,
        val source: String,
        val answers: List<String>,
        val explain: String,
        /** Course: false when the source is German (translation into Italian) – then no speaker button. */
        val sourceIsItalian: Boolean = true,
    ) : Exercise

    /** Course: Italian audio (TTS) is played, the learner picks the matching option. */
    data class Listen(
        override val id: String,
        val spoken: String,
        val prompt: String,
        val options: List<String>,
        val correct: Int,
        val explain: String,
    ) : Exercise {
        val answer: String get() = options[correct]
    }

    /** Course: Italian audio (TTS) is played, the learner types what they hear. answers[0] is canonical. */
    data class Dictation(
        override val id: String,
        val spoken: String,
        val answers: List<String>,
        val explain: String,
    ) : Exercise

    /** Course (v1.2): teaching card for ONE new word – "answered" by tapping Weiter, never scored. */
    data class Teach(
        override val id: String,
        val italian: String,
        val german: String,
        val example: String? = null,
        val exampleDe: String? = null,
    ) : Exercise

    /** Course (v1.2): explanation card (grammar note or reading text) shown before questions – never scored. */
    data class Note(
        override val id: String,
        val title: String,
        val blocks: List<RuleBlock>,
        /** Reading: Italian text (with speaker + on-demand translation). */
        val italian: String? = null,
        val german: String? = null,
    ) : Exercise

    /** Tap the wrong word. wrong must appear exactly once as a token in sentence. */
    data class FindError(
        override val id: String,
        val sentence: String,
        val wrong: String,
        val corrected: String,
        val explain: String,
    ) : Exercise

    /** Build the Italian sentence from shuffled tiles. Compared without punctuation/case. */
    data class Order(
        override val id: String,
        val german: String,
        val italian: String,
        val alternatives: List<String> = emptyList(),
    ) : Exercise {
        val tiles: List<String> get() = italian.split(" ").filter { it.isNotBlank() }
    }
}

/** Teaching cards (Teach / Note) are shown but not scored. */
val Exercise.isTeaching: Boolean get() = this is Exercise.Teach || this is Exercise.Note

/** Fills the blank of a sentence with an answer (handles elided forms like "l'"). */
fun fillBlank(sentence: String, answer: String): String = sentence.replace("___", answer)
