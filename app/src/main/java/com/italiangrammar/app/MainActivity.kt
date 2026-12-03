package com.italiangrammar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.ui.AppViewModel
import com.italiangrammar.app.ui.BlitzScreen
import com.italiangrammar.app.ui.CourseReviewScreen
import com.italiangrammar.app.ui.CourseScreen
import com.italiangrammar.app.ui.SourcesScreen
import com.italiangrammar.app.ui.SettingsScreen
import com.italiangrammar.app.ui.ChapterScreen
import com.italiangrammar.app.ui.DrillScreen
import com.italiangrammar.app.ui.HomeScreen
import com.italiangrammar.app.ui.LessonScreen
import com.italiangrammar.app.ui.LocalSpeaker
import com.italiangrammar.app.ui.ResultScreen
import com.italiangrammar.app.ui.RuleScreen
import com.italiangrammar.app.ui.RulesListScreen
import com.italiangrammar.app.ui.Screen
import com.italiangrammar.app.ui.Speaker
import com.italiangrammar.app.ui.TrainerSetupScreen
import com.italiangrammar.app.ui.theme.GrammaticaTheme
import com.italiangrammar.app.ui.theme.Palette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Palette.Bg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Palette.Bg.toArgb()),
        )
        setContent { GrammaticaTheme { App() } }
    }
}

@Composable
fun App(vm: AppViewModel = viewModel()) {
    val context = LocalContext.current
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    val state by vm.state.collectAsStateWithLifecycle()

    BackHandler(enabled = vm.stack.size > 1) { vm.back() }

    CompositionLocalProvider(LocalSpeaker provides speaker) {
        Box(Modifier.fillMaxSize().background(Palette.Bg)) {
            val s = state ?: return@Box
            AnimatedContent(
                targetState = vm.top,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                contentKey = { it },
                label = "nav",
            ) { screen ->
                when (screen) {
                    Screen.Home -> HomeScreen(vm, s)
                    is Screen.ChapterDetail -> ChapterScreen(vm, Catalog.any(screen.chapterId), s)
                    is Screen.Rule -> RuleScreen(vm, Catalog.any(screen.chapterId), screen.startStep)
                    is Screen.Lesson -> LessonScreen(vm, Catalog.any(screen.chapterId), screen.stepIndex, screen.nonce)
                    Screen.RulesList -> RulesListScreen(vm, s)
                    Screen.Course -> CourseScreen(vm, s)
                    is Screen.CourseReview -> CourseReviewScreen(vm, screen.nonce)
                    Screen.Sources -> SourcesScreen(vm)
                    Screen.Settings -> SettingsScreen(vm, s)
                    Screen.TrainerSetup -> TrainerSetupScreen(vm, s)
                    is Screen.Drill -> DrillScreen(vm, screen.mode, screen.questions, screen.nonce)
                    is Screen.Blitz -> BlitzScreen(vm, screen.nonce, s.blitzBest)
                    is Screen.Result -> ResultScreen(vm, screen.data)
                }
            }
        }
    }
}
