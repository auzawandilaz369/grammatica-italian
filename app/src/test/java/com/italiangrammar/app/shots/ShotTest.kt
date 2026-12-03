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
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.ui.*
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

    private fun progress(): ProgressState {
        var s = ProgressState(xp = 840, streak = 5, streakBest = 9, lastActiveDay = java.time.LocalDate.now(), stepsPassed = mapOf("articoli" to 3, "preposizioni" to 3, "presente_regolare" to 1))
        a1[0].steps.indices.forEach { s = Progress.applyStepResult(s, a1[0], it, true, if (it % 2 == 0) 3 else 2) }
        s = Progress.applyStepResult(s, a1[1], 0, true, 2)
        return s.copy(rulesSeen = s.rulesSeen + setOf("a1u1", "a1u2"))
    }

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

    private fun step(unit: Int, step: Int) = a1[unit].steps[step].exercises

    @Test fun shots() {
        val vm = AppViewModel(app)
        val s = progress()
        shot("01_home_kurs") { HomeScreen(vm, s) }
        shot("02_kurs_uebersicht") { CourseScreen(vm, s) }
        shot("03_unit_detail") { ChapterScreen(vm, a1[0], s) }
        shot("04_unit2_detail_grammatiklinks") { ChapterScreen(vm, a1[1], s) }
        shot("05_unit_intro_woerter") { RuleScreen(vm, a1[0], startStep = 0) }

        val vocab = step(0, 0)
        val itde = vocab.filterIsInstance<Exercise.Choice>().first { it.prompt.startsWith("Was bedeutet") }
        val deit = vocab.filterIsInstance<Exercise.Choice>().first { it.prompt.startsWith("Wie sagt man") }
        val listen = vocab.filterIsInstance<Exercise.Listen>().first()
        exercise("06_vokabel_it_de", itde, { selected = 1 })
        exercise("07_vokabel_de_it_richtig", deit, { selected = deit.correct }, Feedback(true, solution = deit.answer, explain = deit.explain, speak = deit.answer, xp = 11))
        exercise("08_hoeren_auswahl", listen, { selected = 2 })
        val gap = step(0, 3).filterIsInstance<Exercise.Gap>().first()
        exercise("09_luecke_falsch", gap, { text = "sei" }, Feedback(false, solution = "Io sono Marco.", explain = gap.explain, speak = "Io sono Marco."))
        val order = step(0, 3).filterIsInstance<Exercise.Order>().first()
        exercise("10_satz_bauen", order, { built.addAll(listOf(0, 1)) })
        val trans = step(0, 4).filterIsInstance<Exercise.Transform>().first()
        exercise("11_uebersetzen_de_it", trans, { text = "Sono tedesco" })
        val dict = step(0, 4).filterIsInstance<Exercise.Dictation>().first()
        exercise("12_diktat", dict, { text = "Buongiorno come" })
        val reading = step(0, 5).filterIsInstance<Exercise.Choice>().first()
        exercise("13_lesen_frage", reading, { selected = 0 })
        shot("14_quellen") { SourcesScreen(vm) }
    }
}
