package com.example.ludogame.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun ConfettiEffect() {
    val particles = remember { List(50) { Particle() } }
    val infiniteTransition = rememberInfiniteTransition(label = "ConfettiTransition")

    particles.forEach { particle ->
        val yPos by infiniteTransition.animateFloat(
            initialValue = -50f,
            targetValue = 2000f,
            animationSpec = infiniteRepeatable(
                animation = tween(particle.duration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ConfettiY"
        )
        particle.y = yPos
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            drawCircle(
                color = particle.color,
                radius = particle.size,
                center = Offset(size.width * particle.xPercent, particle.y)
            )
        }
    }
}

class Particle {
    val xPercent = Random.nextFloat()
    var y = -50f
    val duration = Random.nextInt(2000, 4000)
    val size = Random.nextFloat() * 10f + 5f
    val color = Color(
        Random.nextInt(256),
        Random.nextInt(256),
        Random.nextInt(256)
    )
}
