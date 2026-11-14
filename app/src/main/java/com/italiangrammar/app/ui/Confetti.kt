package com.italiangrammar.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import com.italiangrammar.app.ui.theme.Palette
import kotlin.random.Random

private data class Piece(val x: Float, val delay: Float, val speed: Float, val drift: Float, val spin: Float, val color: Int, val w: Float)

/** Lightweight falling confetti in the app colours. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val pieces = remember {
        List(90) {
            Piece(Random.nextFloat(), Random.nextFloat() * 0.35f, 0.6f + Random.nextFloat() * 0.8f,
                (Random.nextFloat() - 0.5f) * 0.25f, Random.nextFloat() * 720f, Random.nextInt(4), 8f + Random.nextFloat() * 10f)
        }
    }
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(3200, easing = LinearEasing)) }
    val colors = listOf(Palette.Green, Palette.Gold, Palette.Text, Palette.Orange)
    Canvas(modifier) {
        val time = t.value
        if (time >= 1f) return@Canvas
        pieces.forEach { p ->
            val local = ((time - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (local <= 0f) return@forEach
            val y = -40f + local * p.speed * size.height * 1.3f
            val x = (p.x + p.drift * local) * size.width
            val alpha = if (local > 0.85f) (1f - local) / 0.15f else 1f
            rotate(p.spin * local, Offset(x, y)) {
                drawRect(colors[p.color].copy(alpha = alpha), Offset(x, y), Size(p.w, p.w * 0.45f))
            }
        }
    }
}
