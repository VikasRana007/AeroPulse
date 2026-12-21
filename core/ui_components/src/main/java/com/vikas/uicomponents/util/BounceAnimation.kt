package com.vikas.uicomponents.util

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Stable
class BounceAnimationState(
    val offsetY: Animatable<Float, AnimationVector1D> = Animatable(0f),
    val scale: Animatable<Float, AnimationVector1D> = Animatable(1f)
)

@Composable
fun rememberBounceAnimationState(
    totalCycles: Int = 5,
    initialAmplitudeDp: Float = 22f,
    cycleDurationMs: Long = 320L,
    pauseBetweenBouncesMs: Long = 150L
): BounceAnimationState {
    val state = remember { BounceAnimationState() }

    LaunchedEffect(Unit) {
        repeat(totalCycles) { cycle ->
            val amplitudeFactor = 1f - (cycle * 0.12f)
            val targetY = -initialAmplitudeDp * amplitudeFactor
            val targetScale = 1f + (0.12f * amplitudeFactor)

            state.offsetY.animateTo(
                targetValue = targetY,
                animationSpec = tween(durationMillis = cycleDurationMs.toInt(), easing = FastOutSlowInEasing)
            )
            state.scale.animateTo(
                targetValue = targetScale,
                animationSpec = tween(durationMillis = cycleDurationMs.toInt(), easing = FastOutSlowInEasing)
            )

            state.offsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            state.scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )

            delay(pauseBetweenBouncesMs)
        }
    }

    return state
}

fun Modifier.bounceEffect(state: BounceAnimationState): Modifier {
    return this.graphicsLayer {
        translationY = state.offsetY.value.dp.toPx()
        scaleX = state.scale.value
        scaleY = state.scale.value
    }
}
