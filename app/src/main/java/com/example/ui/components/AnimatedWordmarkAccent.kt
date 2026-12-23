package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun AnimatedWordmarkAccent(
    width: Dp = 68.dp,
    height: Dp = 27.dp,
    baseAlpha: Float = 0.92f,
    enableFloat: Boolean = true,
    modifier: Modifier = Modifier
) {
    val enterAlpha = remember { Animatable(0f) }
    val enterScale = remember { Animatable(0.95f) }

    LaunchedEffect(Unit) {
        enterAlpha.animateTo(
            targetValue = baseAlpha,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
    }
    LaunchedEffect(Unit) {
        enterScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "wordmark_float")
    val floatOffsetY by infiniteTransition.animateFloat(
        initialValue = -1.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wordmark_offset_y"
    )
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.99f,
        targetValue = 1.01f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wordmark_breathe_scale"
    )

    Image(
        painter = painterResource(id = R.drawable.avenote_wordmark),
        contentDescription = "Avenote",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                alpha = enterAlpha.value
                val scale = enterScale.value * if (enableFloat) breatheScale else 1f
                scaleX = scale
                scaleY = scale
                translationY = if (enableFloat) floatOffsetY * density else 0f
            }
    )
}
