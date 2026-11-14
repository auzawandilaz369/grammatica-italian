package com.italiangrammar.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object Palette {
    val Bg = Color(0xFF0D0D12)
    val Surface = Color(0xFF16161E)
    val SurfaceHigh = Color(0xFF1F1F2B)
    val Outline = Color(0xFF2C2C3A)
    val Green = Color(0xFF3DDC84)
    val GreenDark = Color(0xFF1E8C52)
    val GreenGlow = Color(0x333DDC84)
    val GreenSoft = Color(0xFF12301F)
    val Red = Color(0xFFFF5C6C)
    val RedSoft = Color(0xFF3A1519)
    val Gold = Color(0xFFFFC94D)
    val Orange = Color(0xFFFF8A3D)
    val Text = Color(0xFFF2F2F7)
    val Muted = Color(0xFF9A9AA8)
    val Locked = Color(0xFF4A4A58)
}

private val scheme = darkColorScheme(
    primary = Palette.Green,
    onPrimary = Color(0xFF04140B),
    secondary = Palette.Gold,
    background = Palette.Bg,
    onBackground = Palette.Text,
    surface = Palette.Surface,
    onSurface = Palette.Text,
    surfaceVariant = Palette.SurfaceHigh,
    onSurfaceVariant = Palette.Muted,
    outline = Palette.Outline,
    error = Palette.Red,
)

private val typography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun GrammaticaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}
