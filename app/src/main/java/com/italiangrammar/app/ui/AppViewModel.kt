package com.italiangrammar.app.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.ProgressRepository
import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.data.VerbCatalog
import com.italiangrammar.app.data.VerbGroup
import com.italiangrammar.app.logic.ConjQuestion
import com.italiangrammar.app.logic.ConjQuiz
import com.italiangrammar.app.logic.CourseMigration
import com.italiangrammar.app.logic.DateClock
import com.italiangrammar.app.logic.LessonPlan
import com.italiangrammar.app.logic.LessonPlanner
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.logic.Scoring
import com.italiangrammar.app.logic.Srs
import com.italiangrammar.app.logic.SrsCard
import com.italiangrammar.app.logic.SystemClock
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Home : Screen
    data class ChapterDetail(val chapterId: String) : Screen
    data class Rule(val chapterId: String, val startStep: Int? = null) : Screen
    data class Lesson(val chapterId: String, val stepIndex: Int, val nonce: Long = System.nanoTime()) : Screen
    data object RulesList : Screen
    data object Course : Screen
    data class CourseReview(val nonce: Long = System.nanoTime()) : Screen
    data object Sources : Screen
    data object Settings : Screen
    data object TrainerSetup : Screen
    data class Drill(val mode: DrillMode, val questions: List<ConjQuestion>, val nonce: Long = System.nanoTime()) : Screen
    data class Blitz(val nonce: Long = System.nanoTime()) : Screen
    data class Result(val data: ResultData) : Screen
}

enum class DrillMode { TRAINER, REVIEW }

data class ResultData(
    val title: String,
    val subtitle: String,
    val stars: Int,
    val ratio: Double?,
    val xp: Int,
    val bestCombo: Int,
    val score: Int? = null,
    val record: Boolean = false,
    val retry: Screen? = null,
    val continueTo: Screen = Screen.Home,
    val continueLabel: String = "Weiter",
)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ProgressRepository(app)
    val clock: DateClock = SystemClock
    val chapters: List<Chapter> = Catalog.chapters
    val courseLevels = com.italiangrammar.app.data.course.CourseCatalog.levels

    /** Emits nothing until the one-time v1.1 -> v1.2 course migration has run (see [CourseMigration]). */
    val state: StateFlow<ProgressState?> =
        repo.state.map { if (it.layout >= CourseMigration.LAYOUT) it else null }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val current: ProgressState get() = state.value ?: ProgressState()

    init {
        viewModelScope.launch {
            repo.update { CourseMigration.migrate(it, com.italiangrammar.app.data.course.CourseCatalog.units, clock.today()) }
        }
    }

    val stack = mutableStateListOf<Screen>(Screen.Home)
    val top: Screen get() = stack.last()

    fun push(s: Screen) { stack += s }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun replaceTop(s: Screen) { stack[stack.lastIndex] = s }
    fun home() { while (stack.size > 1) stack.removeAt(stack.lastIndex) }

    /** Leaves a result screen towards [target]. */
    fun continueTo(target: Screen) {
        when (target) {
            Screen.Home -> home()
            is Screen.ChapterDetail -> {
                back()
                if (stack.last() != target) {
                    if (target in stack) while (stack.last() != target) back() else push(target)
                }
            }
            else -> replaceTop(fresh(target))
        }
    }

    /** New instance so that per-session state is recreated. */
    fun fresh(s: Screen): Screen = when (s) {
        is Screen.Lesson -> s.copy(nonce = System.nanoTime())
        is Screen.Blitz -> Screen.Blitz()
        is Screen.Drill -> s.copy(nonce = System.nanoTime())
        is Screen.CourseReview -> Screen.CourseReview()
        else -> s
    }

    // ---------------- lessons ----------------

    fun startStep(ch: Chapter, stepIndex: Int) {
        val isUnit = com.italiangrammar.app.data.course.CourseCatalog.isUnit(ch.id)
        if (!isUnit && ch.id !in current.rulesSeen && stepIndex == 0) push(Screen.Rule(ch.id, startStep = 0))
        else push(Screen.Lesson(ch.id, stepIndex))
    }

    fun ruleDone(chapterId: String, startStep: Int?) {
        viewModelScope.launch { repo.update { it.copy(rulesSeen = it.rulesSeen + chapterId) } }
        if (startStep != null) replaceTop(Screen.Lesson(chapterId, startStep)) else back()
    }

    fun unlockChapter(chapterId: String) {
        viewModelScope.launch { repo.update { it.copy(manualUnlocks = it.manualUnlocks + chapterId) } }
    }

    /** User-triggered progress reset only (v1.3). Never called automatically. */
    fun resetProgress(transform: (ProgressState) -> ProgressState) {
        viewModelScope.launch { repo.update(transform) }
    }

    /** The exercises of one lesson step incl. ~1/3 spaced-repetition review for course units. */
    fun planFor(ch: Chapter, stepIndex: Int): LessonPlan {
        val step = ch.steps[stepIndex]
        val mix = LessonPlanner.shouldMix(
            com.italiangrammar.app.data.course.CourseCatalog.isUnit(ch.id),
            stepIndex,
            Progress.stepsPassed(current, ch),
        )
        return LessonPlanner.forStep(step, current, clock.today(), mix = mix)
    }

    fun courseDue(s: ProgressState?): Int = LessonPlanner.dueCount(s ?: current, clock.today())

    fun startCourseReview() {
        if (courseDue(current) > 0) push(Screen.CourseReview())
    }

    fun reviewPlan(): LessonPlan = LessonPlanner.forReview(current, clock.today())

    fun finishCourseReview(plan: LessonPlan, outcomes: Map<String, Boolean>, ratio: Double, xp: Int, bestCombo: Int) {
        val today = clock.today()
        viewModelScope.launch {
            repo.update {
                Progress.registerActivity(it.copy(courseSrs = LessonPlanner.applyOutcomes(it.courseSrs, plan, outcomes, today)), today)
                    .copy(xp = it.xp + xp, comboBest = maxOf(it.comboBest, bestCombo))
            }
        }
        val after = plan.exercises.size
        val newSrs = LessonPlanner.applyOutcomes(current.courseSrs, plan, outcomes, today)
        val left = newSrs.values.count { !it.due.isAfter(today) && it.id in com.italiangrammar.app.data.course.CourseCatalog.itemIds }
        replaceTop(
            Screen.Result(
                ResultData(
                    title = "Wiederholung fertig",
                    subtitle = "$after Fragen. Richtig Gewusstes kommt erst in ein paar Tagen wieder, Unsicheres schon heute." + if (left > 0) " Noch fällig: $left." else " Alles erledigt!",
                    stars = Scoring.stars(ratio), ratio = ratio, xp = xp, bestCombo = bestCombo,
                    retry = if (left > 0) Screen.CourseReview() else null,
                    continueTo = Screen.Home,
                )
            )
        )
    }

    fun finishLesson(ch: Chapter, stepIndex: Int, passed: Boolean, stars: Int, ratio: Double, xpAnswers: Int, bestCombo: Int, plan: LessonPlan? = null, outcomes: Map<String, Boolean> = emptyMap()) {
        val before = current
        val today = clock.today()
        val wasCompleted = Progress.isCompleted(before, ch)
        val gained = xpAnswers + Scoring.lessonBonus(passed, stars)
        fun apply(s: ProgressState): ProgressState {
            val was = Progress.isCompleted(s, ch)
            var a = Progress.applyStepResult(s, ch, stepIndex, passed, stars)
            if (Progress.isCompleted(a, ch) && !was && ch.srsSeeds.isNotEmpty()) {
                a = a.copy(srs = Srs.seed(a.srs, ch.srsSeeds.map { SrsCard.idFor(it.first, it.second) }, today))
            }
            if (plan != null && outcomes.isNotEmpty()) a = a.copy(courseSrs = LessonPlanner.applyOutcomes(a.courseSrs, plan, outcomes, today))
            return Progress.registerActivity(a, today).copy(xp = a.xp + gained, comboBest = maxOf(a.comboBest, bestCombo))
        }
        val nowCompleted = Progress.isCompleted(apply(before), ch)
        viewModelScope.launch { repo.update(::apply) }

        val chapterJustDone = nowCompleted && !wasCompleted
        val nextStep = stepIndex + 1
        val title = when (stars) { 3 -> "Fantastico!"; 2 -> "Bravissimo!"; 1 -> "Bene!"; else -> "Quasi…" }
        val subtitle = when {
            !passed -> "Du brauchst 70 % beim ersten Versuch. Gleich nochmal?"
            chapterJustDone -> (if (com.italiangrammar.app.data.course.CourseCatalog.isUnit(ch.id)) "Unit „${ch.title}“ geschafft!" else "Kapitel „${ch.title}“ geschafft!") + if (ch.srsSeeds.isNotEmpty()) " Die schwierigen Formen landen jetzt in „Wiederholen“." else ""
            else -> "Schritt ${stepIndex + 1} von ${ch.steps.size} bestanden." + if ((plan?.reviewCount ?: 0) > 0) " Dazu ${plan!!.reviewCount} Wiederholungsfragen." else ""
        }
        val continueTo: Screen = when {
            passed && nextStep < ch.steps.size -> Screen.Lesson(ch.id, nextStep)
            else -> Screen.ChapterDetail(ch.id)
        }
        val label = if (continueTo is Screen.Lesson) "Nächster Schritt" else "Weiter"
        replaceTop(
            Screen.Result(
                ResultData(
                    title, subtitle, stars, ratio, gained, bestCombo,
                    retry = Screen.Lesson(ch.id, stepIndex),
                    continueTo = continueTo, continueLabel = label,
                )
            )
        )
    }

    // ---------------- conjugation ----------------

    fun unlockedTenses() = Progress.unlockedTenses(current, chapters)
    fun unlockedGroups() = Progress.unlockedGroups(current, chapters)

    fun startTrainer(groups: Set<VerbGroup>, tenses: Set<Tense>, count: Int) {
        val pool = ConjQuiz.pool(VerbCatalog.verbs, groups, tenses)
        val qs = ConjQuiz.questions(pool, count)
        if (qs.isNotEmpty()) push(Screen.Drill(DrillMode.TRAINER, qs))
    }

    fun dueCards(s: ProgressState?): List<SrsCard> = Srs.due((s ?: current).srs.values, clock.today())

    fun startReview() {
        val qs = dueCards(current).take(20).mapNotNull { card ->
            val verb = VerbCatalog.find(card.verbId) ?: return@mapNotNull null
            val tense = card.tense ?: return@mapNotNull null
            ConjQuestion(verb, tense, (0..5).random(), srsCardId = card.id)
        }
        if (qs.isNotEmpty()) push(Screen.Drill(DrillMode.REVIEW, qs))
    }

    /** Called on the FIRST answer to a question (SRS update / weak-form capture). */
    fun drillFirstAnswer(mode: DrillMode, q: ConjQuestion, correct: Boolean) {
        val today = clock.today()
        viewModelScope.launch {
            repo.update { s ->
                when (mode) {
                    DrillMode.REVIEW -> {
                        val card = q.srsCardId?.let { s.srs[it] } ?: return@update s
                        s.copy(srs = s.srs + (card.id to Srs.review(card, correct, today)))
                    }
                    DrillMode.TRAINER -> if (correct) s else
                        s.copy(srs = Srs.seed(s.srs, listOf(SrsCard.idFor(q.verb.id, q.tense)), today))
                }
            }
        }
    }

    fun finishDrill(mode: DrillMode, ratio: Double, xp: Int, bestCombo: Int, retryGroups: Screen?) {
        val today = clock.today()
        viewModelScope.launch {
            repo.update { Progress.registerActivity(it, today).copy(xp = it.xp + xp, comboBest = maxOf(it.comboBest, bestCombo)) }
        }
        val stars = Scoring.stars(ratio)
        val left = dueCards(current).size
        replaceTop(
            Screen.Result(
                ResultData(
                    title = if (mode == DrillMode.REVIEW) "Wiederholung fertig" else when (stars) { 3 -> "Perfetto!"; 2 -> "Ottimo!"; 1 -> "Bene!"; else -> "Dranbleiben!" },
                    subtitle = if (mode == DrillMode.REVIEW) "Noch fällig: ${maxOf(left, 0)}. Richtige Karten kommen erst in ein paar Tagen wieder." else "Falsche Formen kommen in „Wiederholen“.",
                    stars = stars, ratio = ratio, xp = xp, bestCombo = bestCombo,
                    retry = retryGroups,
                    continueTo = Screen.Home,
                )
            )
        )
    }

    fun blitzPool(): List<Pair<com.italiangrammar.app.data.Verb, Tense>> =
        ConjQuiz.pool(VerbCatalog.verbs, unlockedGroups(), unlockedTenses())

    fun finishBlitz(score: Int, bestCombo: Int) {
        val record = score > current.blitzBest
        val xp = score * 3 + if (record && score > 0) 25 else 0
        val today = clock.today()
        viewModelScope.launch {
            repo.update {
                Progress.registerActivity(it, today).copy(
                    xp = it.xp + xp, blitzBest = maxOf(it.blitzBest, score), comboBest = maxOf(it.comboBest, bestCombo),
                )
            }
        }
        replaceTop(
            Screen.Result(
                ResultData(
                    title = if (record && score > 0) "Neuer Rekord!" else "Zeit um!",
                    subtitle = if (record && score > 0) "Bisheriger Rekord: ${current.blitzBest}" else "Rekord: ${current.blitzBest}",
                    stars = when { score >= 25 -> 3; score >= 15 -> 2; score >= 8 -> 1; else -> 0 },
                    ratio = null, xp = xp, bestCombo = bestCombo, score = score, record = record && score > 0,
                    retry = Screen.Blitz(), continueTo = Screen.Home,
                )
            )
        )
    }
}
