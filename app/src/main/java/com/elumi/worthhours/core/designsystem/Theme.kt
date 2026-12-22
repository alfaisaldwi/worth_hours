package com.elumi.worthhours.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.elumi.worthhours.R

private data class AppPalette(
    val bg: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val chipLine: Color,
    val accent: Color,
    val green: Color,
)

private val LightPalette = AppPalette(
    bg = Color(0xFFFAF9F6),
    ink = Color(0xFF1C1C1C),
    muted = Color(0xFF5A5750),
    line = Color(0xFFE4E0D6),
    chipLine = Color(0xFFCFCABD),
    accent = Color(0xFFB4400D),
    green = Color(0xFF2F6B4F),
)

private val DarkPalette = AppPalette(
    bg = Color(0xFF171715),
    ink = Color(0xFFF5F3EE),
    muted = Color(0xFFBAB5AA),
    line = Color(0xFF3A3935),
    chipLine = Color(0xFF666158),
    accent = Color(0xFFFF9868),
    green = Color(0xFF8BD4A6),
)

private val LocalAppPalette = staticCompositionLocalOf { LightPalette }

val Bg: Color @Composable get() = LocalAppPalette.current.bg
val Ink: Color @Composable get() = LocalAppPalette.current.ink
val Muted: Color @Composable get() = LocalAppPalette.current.muted
val Line: Color @Composable get() = LocalAppPalette.current.line
val ChipLine: Color @Composable get() = LocalAppPalette.current.chipLine
val Accent: Color @Composable get() = LocalAppPalette.current.accent
val Green: Color @Composable get() = LocalAppPalette.current.green

val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

object Ty {
    @Composable
    private fun s(size: Int, w: FontWeight, c: Color = Ink, ls: Double = 0.0, lh: Int = 0) = TextStyle(
        fontFamily = Manrope, fontSize = size.sp, fontWeight = w, color = c,
        letterSpacing = ls.sp, lineHeight = if (lh > 0) lh.sp else TextStyle.Default.lineHeight,
    )

    val h1: TextStyle @Composable get() = s(30, FontWeight.Bold, ls = -0.6, lh = 36)
    val body: TextStyle @Composable get() = s(16, FontWeight.Normal)
    val bodyBold: TextStyle @Composable get() = s(16, FontWeight.Bold)
    val label: TextStyle @Composable get() = s(14, FontWeight.SemiBold)
    val small: TextStyle @Composable get() = s(14, FontWeight.Normal, Muted)
    val kicker: TextStyle @Composable get() = s(13, FontWeight.Bold, Accent, ls = 0.8)
    val input: TextStyle @Composable get() = s(28, FontWeight.Bold, ls = -0.5)
    val hero: TextStyle @Composable get() = s(68, FontWeight.ExtraBold, ls = -2.7)
    val big: TextStyle @Composable get() = s(52, FontWeight.ExtraBold, ls = -2.0)
    val price: TextStyle @Composable get() = s(56, FontWeight.ExtraBold, ls = -2.0)
    val value: TextStyle @Composable get() = s(20, FontWeight.Bold)
    val button: TextStyle @Composable get() = s(16, FontWeight.SemiBold, Bg)
    val chip: TextStyle @Composable get() = s(14, FontWeight.SemiBold)
    val nav: TextStyle @Composable get() = s(13, FontWeight.SemiBold, Muted)
    val navOn: TextStyle @Composable get() = s(13, FontWeight.SemiBold)
}

@Composable
fun WorthItThoTheme(darkMode: Boolean, content: @Composable () -> Unit) {
    val palette = if (darkMode) DarkPalette else LightPalette
    val colors = if (darkMode) {
        darkColorScheme(
            primary = palette.ink, onPrimary = palette.bg,
            background = palette.bg, onBackground = palette.ink,
            surface = palette.bg, onSurface = palette.ink,
            surfaceVariant = palette.line, onSurfaceVariant = palette.muted,
            outline = palette.chipLine,
        )
    } else {
        lightColorScheme(
            primary = palette.ink, onPrimary = palette.bg,
            background = palette.bg, onBackground = palette.ink,
            surface = palette.bg, onSurface = palette.ink,
            surfaceVariant = palette.line, onSurfaceVariant = palette.muted,
            outline = palette.chipLine,
        )
    }
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}
