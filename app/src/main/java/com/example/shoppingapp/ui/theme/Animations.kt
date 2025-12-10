package com.example.shoppingapp.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntSize

val TweenFast = tween<Float>(durationMillis = 150, easing = FastOutSlowInEasing)
val TweenMedium = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)
val TweenSettings = tween<Float>(durationMillis = 400, easing = FastOutSlowInEasing)
val ExpandEnterSpec = tween<IntSize>(durationMillis = 150, easing = FastOutSlowInEasing)
val ExpandExitSpec = tween<IntSize>(durationMillis = 100, easing = FastOutSlowInEasing)
val FadeEnterSpec = tween<Float>(durationMillis = 150, easing = FastOutSlowInEasing)
val FadeExitSpec = tween<Float>(durationMillis = 100, easing = FastOutSlowInEasing)

fun springNoBounceMedium(): androidx.compose.animation.core.SpringSpec<Float> =
    spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
