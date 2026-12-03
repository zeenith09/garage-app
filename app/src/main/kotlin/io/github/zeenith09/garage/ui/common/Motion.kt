package io.github.zeenith09.garage.ui.common

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// Shared easing from the design's motion tokens (cubic-bezier(0.22, 1, 0.36, 1)).
private val EnterEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

// When the user turns animations off in system settings, motion is skipped.
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

// Rows fade and rise in one after another, capped so long lists don't wait too long.
@Composable
fun Modifier.staggeredEnter(index: Int): Modifier {
    val reduceMotion = rememberReduceMotion()
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        if (!reduceMotion) {
            // Short delay and duration so rows that scroll into view don't make the user wait.
            delay(index.coerceAtMost(5) * 20L)
            progress.animateTo(1f, tween(durationMillis = 250, easing = EnterEasing))
        }
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * with(density) { 12.dp.toPx() }
    }
}

fun Modifier.shimmer(): Modifier = composed {
    val reduceMotion = rememberReduceMotion()
    val base = io.github.zeenith09.garage.ui.theme.LocalGarageColors.current
    if (reduceMotion) {
        return@composed background(base.surface2)
    }
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offsetX by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerOffset",
    )
    background(
        Brush.linearGradient(
            colors = listOf(base.surface2, base.line, base.surface2),
            start = Offset(offsetX, 0f),
            end = Offset(offsetX + 400f, 0f),
        ),
    )
}
