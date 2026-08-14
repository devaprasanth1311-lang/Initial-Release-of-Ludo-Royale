package com.example.ludogame.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.ludogame.utils.Constants
import kotlinx.coroutines.delay

@Composable
fun Dice(
    value: Int,
    onRoll: () -> Unit,
    modifier: Modifier = Modifier,
    isRolling: Boolean = false
) {
    var displayValue by remember { mutableStateOf(value) }
    val haptic = LocalHapticFeedback.current

    // Realistic 3D rotation animations
    val rotationX by animateFloatAsState(
        targetValue = if (isRolling) 360f * 2 else 0f,
        animationSpec = if (isRolling) infiniteRepeatable(
            animation = tween(200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ) else tween(500),
        label = "DiceRotationX"
    )

    val rotationY by animateFloatAsState(
        targetValue = if (isRolling) 360f * 3 else 0f,
        animationSpec = if (isRolling) infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ) else tween(500),
        label = "DiceRotationY"
    )

    val scale by animateFloatAsState(
        targetValue = if (isRolling) 0.8f else 1f,
        animationSpec = tween(100),
        label = "DiceScale"
    )

    LaunchedEffect(isRolling) {
        if (isRolling) {
            repeat(10) {
                displayValue = (1..6).random()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(100)
            }
        } else {
            displayValue = value
        }
    }

    Box(
        modifier = modifier
            .size(80.dp)
            .graphicsLayer {
                this.rotationX = rotationX
                this.rotationY = rotationY
                this.scaleX = scale
                this.scaleY = scale
                this.cameraDistance = 12f * density
            }
            .shadow(12.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFE0E0E0))
                )
            )
            .border(2.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .clickable(enabled = !isRolling) { onRoll() },
        contentAlignment = Alignment.Center
    ) {
        DiceFace(displayValue)
    }
}

@Composable
fun DiceFace(value: Int) {
    Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val radius = size.minDimension / 10
        val dots = getDotPositions(value)
        
        dots.forEach { (xPct, yPct) ->
            drawCircle(
                color = Color.Black,
                radius = radius,
                center = Offset(size.width * xPct, size.height * yPct)
            )
            // Dot depth effect
            drawCircle(
                color = Color.White.copy(alpha = 0.3f),
                radius = radius * 0.5f,
                center = Offset(size.width * xPct - radius * 0.2f, size.height * yPct - radius * 0.2f)
            )
        }
    }
}

fun getDotPositions(value: Int): List<Pair<Float, Float>> {
    return when (value) {
        1 -> listOf(0.5f to 0.5f)
        2 -> listOf(0.25f to 0.25f, 0.75f to 0.75f)
        3 -> listOf(0.25f to 0.25f, 0.5f to 0.5f, 0.75f to 0.75f)
        4 -> listOf(0.25f to 0.25f, 0.25f to 0.75f, 0.75f to 0.25f, 0.75f to 0.75f)
        5 -> listOf(0.25f to 0.25f, 0.25f to 0.75f, 0.5f to 0.5f, 0.75f to 0.25f, 0.75f to 0.75f)
        6 -> listOf(0.25f to 0.25f, 0.25f to 0.5f, 0.25f to 0.75f, 0.75f to 0.25f, 0.75f to 0.5f, 0.75f to 0.75f)
        else -> emptyList()
    }
}
