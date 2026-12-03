package com.italiangrammar.app.shots

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.logic.LessonPlan
import com.italiangrammar.app.logic.LessonPlanner
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.SrsItem
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.ui.*
import com.italiangrammar.app.ui.SettingsScreen
import com.italiangrammar.app.ui.ResetRequest
import com.italiangrammar.app.ui.ResetKind
import com.italiangrammar.app.ui.ResetConfirmPreview
import com.italiangrammar.app.logic.CourseMigration
import com.italiangrammar.app.ui.theme.GrammaticaTheme
import com.italiangrammar.app.ui.theme.Palette
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/** Run with: ./gradlew testDebugUnitTest -Pshots   (excluded from normal test runs) */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w384dp-h760dp-port-xxhdpi")
class ShotTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val out = File("/workspace/gr_shots").apply { mkdirs() }
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val a1 = CourseCatalog.a1.chapters

    private var current by androidx.compose.runtime.mutableStateOf<@Composable () -> Unit>({})
    private var started = false

    private fun shot(name: String, content: @Composable () -> Unit) {
        if (!started) {
            rule.setContent { GrammaticaTheme { Box(Modifier.fillMaxSize().background(Palette.Bg)) { key(current) { current() } } } }
            rule.mainClock.autoAdvance = false
            started = true
        }
        current = content
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
        repeat(5) { rule.mainClock.advanceTimeByFrame() }
        repeat(30) { rule.mainClock.advanceTimeByFrame() }
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        val view = rule.activity.window.decorView.rootView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        FileOutputStream(File(out, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val today = java.time.LocalDate.now()

    /** A v1.2 learner: unit 1 steps 1-3 done, their words in the schedule, a few due today. */
    private fun progress(): ProgressState {
        var s = ProgressState(xp = 840, streak = 5, streakBest = 9, lastActiveDay = today, layout = 2,
            stepsPassed = mapOf("articoli" to 3, "preposizioni" to 3, "presente_regolare" to 1))
        (0..2).forEach { s = Progress.applyStepResult(s, a1[0], it, true, if (it % 2 == 0) 3 else 2) }
        val ids = a1[0].steps.take(3).flatMap { it.srs.values }.distinct()
        val srs = ids.mapIndexed { i, id -> id to SrsItem(id, 1 + i % 3, if (i % 3 == 0) today.minusDays(1) else today.plusDays(1L + i % 4)) }.toMap()
        return s.copy(courseSrs = srs)
    }

    private fun lesson(name: String, plan: LessonPlan, review: Boolean = false) {
        shot(name) { SessionRunner(plan, 1L, scoreReviews = review, onClose = {}) {} }
    }

    private val noMix = { step: com.italiangrammar.app.data.Step -> LessonPlanner.forStep(step, ProgressState(), today, mix = false) }

    private fun exercise(name: String, ex: Exercise, answer: AnswerState.() -> Unit = {}, fb: Feedback? = null, progress: Float = 0.35f) {
        shot(name) {
            val a = AnswerState().apply(answer)
            Column(Modifier.fillMaxSize().background(Palette.Bg).systemBarsPadding().imePadding()) {
                SessionTopBar(progress = progress, combo = 3, onClose = {})
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
                    ExerciseView(ex, a, locked = fb != null, onSubmit = {})
                }
                BottomArea(feedback = fb, canCheck = canCheck(ex, a), onCheck = {}, onNext = {})
            }
        }
    }

    @Test fun shots() {
        val vm = AppViewModel(app)
        val s = progress()
        shot("v12_01_home_wiederholen") { HomeScreen(vm, s) }
        shot("v12_02_kurs_wiederholen_karte") { CourseScreen(vm, s) }
        shot("v12_03_unit_schritte_ohne_ueberblick") { ChapterScreen(vm, a1[0], s) }

        // step 4 = next new chunk: first the new word cards ...
        val chunk = a1[0].steps[3]
        val first = noMix(chunk)
        lesson("v12_04_neues_wort_karte", first)
        // ... then the 2nd card of the round (drop the first teach card from the plan)
        lesson("v12_05_neues_wort_zweite_karte", first.copy(exercises = first.exercises.drop(1)))
        // right after the cards of a round: practice (cards dropped until the first question)
        val firstQ = first.exercises.indexOfFirst { !it.isTeachingCard() }
        lesson("v12_06_sofort_ueben", first.copy(exercises = first.exercises.drop(firstQ)))
        val itde = chunk.exercises.filterIsInstance<Exercise.Choice>().first { it.prompt.startsWith("Wie sagt man") }
        exercise("v12_07_richtig_feedback", itde, { selected = itde.correct }, Feedback(true, solution = itde.answer, explain = itde.explain, speak = itde.answer, xp = 11), progress = 0.5f)

        // a normal lesson of step 4: the mix starts with a review question from earlier lessons
        val mixed = LessonPlanner.forStep(chunk, s, today)
        lesson("v12_08_lektion_mit_wiederholung_eingestreut", mixed)
        // quick "Wiederholen" round
        val round = LessonPlanner.forReview(s, today)
        lesson("v12_09_wiederholen_runde", round, review = true)
        val other = round.exercises.dropWhile { it is Exercise.Choice }.ifEmpty { round.exercises.drop(2) }
        lesson("v12_10_wiederholen_runde_andere_form", round.copy(exercises = other), review = true)

        // grammar note before the sentence exercises, reading text before the questions
        val sentenceStep = a1[0].steps[a1[0].vocabSteps()]
        lesson("v12_11_grammatik_karte_vor_aufgaben", noMix(sentenceStep).let { it.copy(exercises = it.exercises.drop(1)) })
        lesson("v12_12_lesetext_vor_fragen", noMix(a1[0].steps.last()))
        shot("v12_13_quellen") { SourcesScreen(vm) }
    }

    private fun Exercise.isTeachingCard() = this is Exercise.Teach || this is Exercise.Note
    private fun com.italiangrammar.app.data.Chapter.vocabSteps() = CourseCatalog.unit(id)!!.vocabSteps

    @Test fun shotsV13() {
        val vm = AppViewModel(app)
        // completed unit 1, many items due today – replay must still open the step, not review mode
        var s = ProgressState(xp = 840, streak = 5, streakBest = 9, lastActiveDay = today, layout = CourseMigration.LAYOUT,
            stepsPassed = mapOf("articoli" to 3, "preposizioni" to 3, "presente_regolare" to 1, "a1u1" to a1[0].steps.size))
        a1[0].steps.indices.forEach { s = Progress.applyStepResult(s, a1[0], it, true, 3) }
        val ids = a1[0].steps.flatMap { it.srs.values }.distinct()
        val srs = ids.mapIndexed { i, id -> id to SrsItem(id, 2, today.minusDays(1), 0) }.toMap()
        s = s.copy(courseSrs = srs, rulesSeen = setOf("articoli", "a1u1"))

        shot("v13_01_home_einstellungen") { HomeScreen(vm, s) }
        shot("v13_02_einstellungen") { SettingsScreen(vm, s) }
        shot("v13_03_reset_bestaetigung_schritt1") { ResetConfirmPreview(ResetRequest(ResetKind.Course), 1) }
        shot("v13_04_reset_bestaetigung_schritt2") { ResetConfirmPreview(ResetRequest(ResetKind.All), 2) }
        shot("v13_05_unit_nochmal_ueben") { ChapterScreen(vm, a1[0], s) }

        val step = a1[0].steps[3] // later vocab chunk: starts with a word card, not a review question
        val mix = LessonPlanner.shouldMix(true, 3, Progress.stepsPassed(s, a1[0]))
        val plan = LessonPlanner.forStep(step, s, today, mix)
        require(plan.reviewCount == 0 && plan.exercises.first() is Exercise.Teach)
        lesson("v13_06_replay_startet_mit_wortkarte", plan)

        // grammar chapter replay
        val art = com.italiangrammar.app.data.Catalog.chapters[0]
        var g = s
        art.steps.indices.forEach { g = Progress.applyStepResult(g, art, it, true, 2) }
        shot("v13_07_grammatik_kapitel_nochmal") { ChapterScreen(vm, art, g) }
        val gPlan = LessonPlanner.forStep(art.steps[0], g, today, LessonPlanner.shouldMix(false, 0, Progress.stepsPassed(g, art)))
        lesson("v13_08_grammatik_replay_eigene_aufgaben", gPlan)

        shot("v13_09_kurs_wiederholen_bleibt_eigener_knopf") { CourseScreen(vm, s) }
    }

    @Test fun shotsV14() {
        val vm = AppViewModel(app)
        // a v1.3 learner (layout 2): unit 1 done, unit 2 five of ten steps -> migrated to the book layout
        var old = ProgressState(xp = 2210, streak = 5, streakBest = 9, lastActiveDay = today, layout = 2,
            stepsPassed = mapOf("articoli" to 3, "a1u1" to 9, "a1u2" to 5),
            bestStars = (1..9).associate { "a1u1_s$it" to 3 } + (1..5).associate { "a1u2_s$it" to 2 },
            courseSrs = mapOf("w:a1u1:buongiorno" to SrsItem("w:a1u1:buongiorno", 3, today.minusDays(1), 0)))
        val s = CourseMigration.migrate(old, CourseCatalog.units, today)
        shot("v14_01_kurs_sechs_units_nach_migration") { CourseScreen(vm, s) }
        shot("v14_02_unit1_schritte") { ChapterScreen(vm, a1[0], s) }
        val u1 = CourseCatalog.units[0]
        val sent = u1.chapter.steps[u1.vocabSteps]
        lesson("v14_03_unit1_buch_erklaerung_aussprache", noMix(sent))
        lesson("v14_04_unit1_buch_erklaerung_essere_stare", noMix(sent).let { it.copy(exercises = it.exercises.drop(1)) })
        val numbers = u1.chapter.steps.first { st -> st.exercises.any { it is Exercise.Teach && it.italian == "quattro" } }
        lesson("v14_05_unit1_zahlen_wortkarten", noMix(numbers))
        val u4 = CourseCatalog.units[3]
        val sent4 = u4.chapter.steps[u4.vocabSteps]
        lesson("v14_06_unit4_buch_erklaerung_uhrzeit", noMix(sent4))
        lesson("v14_07_unit4_lesetext_davide", noMix(u4.chapter.steps.first { it.title.contains("Davide") }))
        lesson("v14_08_unit4_lesetext_sara_valeria", noMix(u4.chapter.steps.first { it.title.contains("Sara") }))
        shot("v14_09_unit6_passato_prossimo_schritte") { ChapterScreen(vm, a1[5], s) }
        val u6 = CourseCatalog.units[5]
        lesson("v14_10_unit6_buch_erklaerung_passato_prossimo", noMix(u6.chapter.steps[u6.vocabSteps]))
        shot("v14_11_quellen_buchabdeckung") { SourcesScreen(vm) }
    }
}
