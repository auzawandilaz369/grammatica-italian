package com.italiangrammar.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.italiangrammar.app.ui.theme.Palette

data class Feedback(
    val correct: Boolean,
    val accentNote: Boolean = false,
    val solution: String? = null,
    val explain: String? = null,
    val speak: String? = null,
    val xp: Int = 0,
)

/** Fixed bottom area: check button, or the feedback panel with "Weiter". */
@Composable
fun BottomArea(feedback: Feedback?, canCheck: Boolean, onCheck: () -> Unit, onNext: () -> Unit, checkLabel: String = "Prüfen") {
    AnimatedContent(
        targetState = feedback,
        transitionSpec = {
            (slideInVertically(tween(260)) { it / 2 } + fadeIn(tween(200))) togetherWith fadeOut(tween(120))
        },
        label = "bottom",
    ) { fb ->
        if (fb == null) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                PrimaryButton(checkLabel, onCheck, enabled = canCheck)
            }
        } else {
            FeedbackPanel(fb, onNext)
        }
    }
}

@Composable
fun FeedbackPanel(fb: Feedback, onNext: () -> Unit) {
    val color = if (fb.correct) Palette.Green else Palette.Red
    val bg = if (fb.correct) Palette.GreenSoft else Palette.RedSoft
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).background(bg).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val title = when {
                fb.correct && fb.accentNote -> "✓ Richtig – achte auf den Akzent"
                fb.correct -> listOf("✓ Esatto!", "✓ Perfetto!", "✓ Giusto!", "✓ Benissimo!").random()
                else -> "✗ Nicht ganz"
            }
            Text(title, color = color, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (fb.xp > 0) Text("+${fb.xp} XP", color = Palette.Gold, style = MaterialTheme.typography.labelLarge)
            fb.speak?.let { SpeakButton(it, tint = color) }
        }
        if (fb.solution != null && (!fb.correct || fb.accentNote)) {
            Spacer(Modifier.height(6.dp))
            Text("Richtig: ${fb.solution}", color = Palette.Text, style = MaterialTheme.typography.bodyLarge)
        }
        if (!fb.explain.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(richText(fb.explain, accent = Palette.Text), color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Weiter", onNext, color = color)
    }
}
