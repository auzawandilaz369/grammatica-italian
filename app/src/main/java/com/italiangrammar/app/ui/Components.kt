package com.italiangrammar.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.italiangrammar.app.ui.theme.Palette

/** "**bold**" markup -> AnnotatedString with green bold spans. */
fun richText(text: String, accent: Color = Palette.Green): AnnotatedString = buildAnnotatedString {
    val parts = text.split("**")
    parts.forEachIndexed { i, part ->
        if (i % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = accent)) { append(part) } else append(part)
    }
}

/** Sentence with "___" rendered as a highlighted blank. */
fun blankText(sentence: String, filled: String? = null, ok: Boolean? = null): AnnotatedString = buildAnnotatedString {
    val idx = sentence.indexOf("___")
    if (idx < 0) { append(sentence); return@buildAnnotatedString }
    append(sentence.substring(0, idx))
    val color = when (ok) { true -> Palette.Green; false -> Palette.Red; null -> Palette.Green }
    withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) {
        append(filled ?: "\u2009_____\u2009")
    }
    append(sentence.substring(idx + 3))
}

val SpeakerIcon: ImageVector by lazy {
    ImageVector.Builder("speaker", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(3f, 9f); lineTo(7f, 9f); lineTo(12f, 4f); lineTo(12f, 20f); lineTo(7f, 15f); lineTo(3f, 15f); close()
        }
        path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(15.5f, 8.5f); curveTo(17.5f, 10.5f, 17.5f, 13.5f, 15.5f, 15.5f)
            moveTo(18.5f, 5.5f); curveTo(22.5f, 9.5f, 22.5f, 14.5f, 18.5f, 18.5f)
        }
    }.build()
}

@Composable
fun SpeakButton(text: String, modifier: Modifier = Modifier, tint: Color = Palette.Muted) {
    val speaker = LocalSpeaker.current
    IconButton(onClick = { speaker?.speak(text) }, modifier = modifier.size(36.dp)) {
        Icon(SpeakerIcon, contentDescription = "Vorlesen", tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color = Palette.Green) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color(0xFF04140B),
            disabledContainerColor = Palette.SurfaceHigh,
            disabledContentColor = Palette.Locked,
        ),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Palette.Outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Palette.Text),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun Card(modifier: Modifier = Modifier, color: Color = Palette.Surface, border: Color? = null, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    var m = modifier.clip(shape).background(color)
    if (border != null) m = m.border(1.5.dp, border, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Box(m.padding(16.dp)) { content() }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, height: Dp = 12.dp, color: Color = Palette.Green) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(450), label = "progress")
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(Palette.SurfaceHigh)) {
        Box(
            Modifier.fillMaxWidth(animated).height(height).clip(CircleShape).background(color)
        )
    }
}

/** Top bar for exercise screens: close, progress, combo. */
@Composable
fun SessionTopBar(progress: Float, combo: Int, onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Beenden", tint = Palette.Muted) }
        ProgressBar(progress, Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        ComboBadge(combo)
        Spacer(Modifier.width(8.dp))
    }
}

@Composable
fun ComboBadge(combo: Int) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(combo) {
        if (combo >= 2) {
            scale.snapTo(1.45f)
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }
    val active = combo >= 2
    Box(
        Modifier.scale(scale.value).clip(RoundedCornerShape(12.dp))
            .background(if (active) Palette.Orange.copy(alpha = 0.18f) else Palette.SurfaceHigh)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            if (active) "🔥 ×$combo" else "🔥 0",
            color = if (active) Palette.Orange else Palette.Locked,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun StatChip(icon: String, value: String, label: String, modifier: Modifier = Modifier, color: Color = Palette.Text) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Palette.Surface).padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("$icon $value", color = color, style = MaterialTheme.typography.titleMedium)
        Text(label, color = Palette.Muted, style = MaterialTheme.typography.labelMedium)
    }
}
