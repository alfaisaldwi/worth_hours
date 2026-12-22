package com.elumi.worthhours.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elumi.worthhours.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val LightSplashBackground = Color(0xFFFFFCF8)
private val DarkSplashBackground = Color(0xFF171715)
private val LightSplashInk = Color(0xFF242C31)
private val DarkSplashInk = Color(0xFFF5F3EE)
private val LightDotInactive = Color(0xFFD9D9D9)
private val DarkDotInactive = Color(0xFF666158)

@Composable
fun BrandSplash(darkMode: Boolean, onFinished: () -> Unit) {
    val background = if (darkMode) DarkSplashBackground else LightSplashBackground
    val ink = if (darkMode) DarkSplashInk else LightSplashInk
    val inactiveDot = if (darkMode) DarkDotInactive else LightDotInactive
    val brandMark = if (darkMode) R.drawable.brand_mark_dark else R.drawable.brand_mark
    val brandAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(-24f) }
    var activeDot by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        launch { brandAlpha.animateTo(1f, tween(260)) }
        launch {
            delay(160)
            launch { titleAlpha.animateTo(1f, tween(620)) }
            titleOffset.animateTo(0f, tween(620))
        }
        repeat(7) { step ->
            activeDot = step % 3
            delay(280)
        }
        onFinished()
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(background)) {
        Row(
            modifier = Modifier.align(Alignment.Center)
                .offset(y = maxHeight * 0.025f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(brandMark),
                contentDescription = "Worth Hours",
                modifier = Modifier.size(72.dp).alpha(brandAlpha.value),
            )
            Text(
                "Worth Hours",
                modifier = Modifier.offset(x = titleOffset.value.dp).alpha(titleAlpha.value),
                style = TextStyle(
                    fontFamily = Manrope,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.7).sp,
                    color = ink,
                ),
            )
        }

        Row(
            modifier = Modifier.align(Alignment.TopCenter)
                .offset(y = maxHeight * 0.82f),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(3) { index ->
                val color by animateColorAsState(
                    targetValue = if (index == activeDot) ink else inactiveDot,
                    animationSpec = tween(220),
                    label = "splashDot",
                )
                Box(Modifier.size(7.dp).background(color, CircleShape))
            }
        }

        Row(
            modifier = Modifier.align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.elumi_mark),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
            )
            Text(
                "Elumi",
                style = TextStyle(
                    fontFamily = Manrope,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ink,
                ),
            )
        }
    }
}
