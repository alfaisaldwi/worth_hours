package com.elumi.worthittho.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.elumi.worthittho.R

val Bg = Color(0xFFFAF9F6)
val Ink = Color(0xFF1C1C1C)
val Muted = Color(0xFF5A5750)
val Line = Color(0xFFE4E0D6)
val ChipLine = Color(0xFFCFCABD)
val Accent = Color(0xFFB4400D)
val Green = Color(0xFF2F6B4F)

// Taruh file Manrope (OFL) di app/src/main/res/font/ dengan nama di bawah.
val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

object Ty {
    private fun s(size: Int, w: FontWeight, c: Color = Ink, ls: Double = 0.0, lh: Int = 0) = TextStyle(
        fontFamily = Manrope, fontSize = size.sp, fontWeight = w, color = c,
        letterSpacing = ls.sp, lineHeight = if (lh > 0) lh.sp else TextStyle.Default.lineHeight,
    )
    val h1 = s(30, FontWeight.Bold, ls = -0.6, lh = 36)
    val body = s(16, FontWeight.Normal)
    val bodyBold = s(16, FontWeight.Bold)
    val label = s(14, FontWeight.SemiBold)
    val small = s(14, FontWeight.Normal, Muted)
    val kicker = s(13, FontWeight.Bold, Accent, ls = 0.8)
    val input = s(28, FontWeight.Bold, ls = -0.5)
    val hero = s(68, FontWeight.ExtraBold, ls = -2.7)
    val big = s(52, FontWeight.ExtraBold, ls = -2.0)
    val price = s(56, FontWeight.ExtraBold, ls = -2.0)
    val value = s(20, FontWeight.Bold)
    val button = s(16, FontWeight.SemiBold, Color.White)
    val chip = s(14, FontWeight.SemiBold)
    val nav = s(13, FontWeight.SemiBold, Muted)
    val navOn = s(13, FontWeight.SemiBold, Ink)
}

@Composable
fun JamKerjaTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(
        primary = Ink, onPrimary = Color.White, background = Bg, onBackground = Ink,
        surface = Bg, onSurface = Ink,
    ),
    content = content,
)
