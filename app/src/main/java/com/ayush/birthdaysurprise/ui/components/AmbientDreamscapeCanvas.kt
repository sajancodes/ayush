package com.ayush.birthdaysurprise.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.ayush.birthdaysurprise.model.BurstRequest
import com.ayush.birthdaysurprise.model.SkyMood
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientPetal(
    var x: Float,
    var y: Float,
    val size: Float,
    val speedY: Float,
    val driftAmp: Float,
    val phase: Float,
    var rotation: Float,
    val rotSpeed: Float,
    val isHeart: Boolean,
    val color: Color
)

private data class BurstParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val size: Float,
    val color: Color,
    var life: Float,
    val maxLife: Float,
    var rotation: Float,
    val rotSpeed: Float,
    val isHeart: Boolean
)

private data class StarDot(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float
)

@Composable
fun AmbientDreamscapeCanvas(
    skyMood: SkyMood,
    latestBurst: BurstRequest?,
    modifier: Modifier = Modifier
) {
    val topColor by animateColorAsState(
        targetValue = when (skyMood) {
            SkyMood.PASTEL -> RosePalette.BlushCanvasTop
            SkyMood.TWILIGHT -> RosePalette.TwilightTop
            SkyMood.CELEBRATION -> Color(0xFFFFEFF5)
        },
        animationSpec = tween(durationMillis = 900),
        label = "skyTop"
    )
    val bottomColor by animateColorAsState(
        targetValue = when (skyMood) {
            SkyMood.PASTEL -> RosePalette.BlushCanvasBottom
            SkyMood.TWILIGHT -> RosePalette.TwilightBottom
            SkyMood.CELEBRATION -> Color(0xFFFBD4E4)
        },
        animationSpec = tween(durationMillis = 900),
        label = "skyBottom"
    )

    val petals = remember {
        val rng = Random(42)
        val palette = listOf(
            Color(0x88F472B6),
            Color(0x77FDA4AF),
            Color(0x77FBCFE8),
            Color(0x66D4A359),
            Color(0x88FB7185)
        )
        List(26) {
            AmbientPetal(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                size = 6f + rng.nextFloat() * 10f,
                speedY = 0.025f + rng.nextFloat() * 0.045f,
                driftAmp = 0.015f + rng.nextFloat() * 0.03f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                rotation = rng.nextFloat() * 360f,
                rotSpeed = (rng.nextFloat() - 0.5f) * 60f,
                isHeart = rng.nextFloat() < 0.42f,
                color = palette[rng.nextInt(palette.size)]
            )
        }
    }

    val stars = remember {
        val rng = Random(1206)
        List(48) {
            StarDot(
                x = rng.nextFloat(),
                y = rng.nextFloat() * 0.85f,
                radius = 1.2f + rng.nextFloat() * 2.2f,
                phase = rng.nextFloat() * 6.28f
            )
        }
    }

    val burstParticles = remember { mutableListOf<BurstParticle>() }
    var frameClockNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(latestBurst?.id) {
        val burst = latestBurst ?: return@LaunchedEffect
        val rng = Random(burst.id)
        repeat(burst.count) {
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val speed = 0.18f + rng.nextFloat() * 0.55f
            burstParticles.add(
                BurstParticle(
                    x = burst.normalizedX,
                    y = burst.normalizedY,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.16f,
                    size = 5f + rng.nextFloat() * 9f,
                    color = burst.palette[rng.nextInt(burst.palette.size)],
                    life = 0f,
                    maxLife = 0.9f + rng.nextFloat() * 0.7f,
                    rotation = rng.nextFloat() * 360f,
                    rotSpeed = (rng.nextFloat() - 0.5f) * 280f,
                    isHeart = rng.nextFloat() < 0.45f
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now

            petals.forEach { p ->
                p.y += p.speedY * dt
                p.rotation += p.rotSpeed * dt
                if (p.y > 1.08f) {
                    p.y = -0.08f
                }
            }

            val iterator = burstParticles.iterator()
            while (iterator.hasNext()) {
                val b = iterator.next()
                b.life += dt
                if (b.life >= b.maxLife) {
                    iterator.remove()
                } else {
                    b.x += b.vx * dt
                    b.y += b.vy * dt
                    b.vy += 0.55f * dt
                    b.rotation += b.rotSpeed * dt
                }
            }

            frameClockNanos = now
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val elapsedSec = (frameClockNanos / 1_000_000_000.0).toFloat()

        drawRect(
            brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
            size = size
        )

        if (skyMood == SkyMood.TWILIGHT) {
            stars.forEach { star ->
                val twinkle = 0.35f + 0.65f * ((sin(elapsedSec * 2.2f + star.phase) + 1f) / 2f)
                drawCircle(
                    color = Color(0xFFFFF5D6).copy(alpha = twinkle),
                    radius = star.radius * density,
                    center = Offset(star.x * size.width, star.y * size.height)
                )
            }
            // Gentle shooting star sweep every 4.5s
            val cycle = (elapsedSec % 4.5f) / 4.5f
            if (cycle < 0.25f) {
                val progress = cycle / 0.25f
                val startX = size.width * (0.15f + progress * 0.6f)
                val startY = size.height * (0.12f + progress * 0.16f)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color(0xFFFFF4CC).copy(alpha = 1f - progress)),
                        start = Offset(startX - 90f, startY - 24f),
                        end = Offset(startX, startY)
                    ),
                    start = Offset(startX - 90f, startY - 24f),
                    end = Offset(startX, startY),
                    strokeWidth = 2.5f * density
                )
            }
        } else {
            // Soft drifting pastel clouds
            val cloudDrift = sin(elapsedSec * 0.22f) * size.width * 0.04f
            drawCircle(
                color = Color.White.copy(alpha = 0.52f),
                radius = size.width * 0.36f,
                center = Offset(size.width * 0.15f + cloudDrift, size.height * 0.14f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.44f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.88f - cloudDrift, size.height * 0.86f)
            )
            drawCircle(
                color = Color(0xFFFFD6E7).copy(alpha = 0.38f),
                radius = size.width * 0.32f,
                center = Offset(size.width * 0.82f + cloudDrift * 0.5f, size.height * 0.22f)
            )
        }

        val petalAlphaScale = if (skyMood == SkyMood.TWILIGHT) 0.28f else 0.9f
        petals.forEach { p ->
            val px = ((p.x + sin(elapsedSec * 0.9f + p.phase) * p.driftAmp) * size.width)
            val py = p.y * size.height
            val drawColor = p.color.copy(alpha = p.color.alpha * petalAlphaScale)
            rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                if (p.isHeart) {
                    drawMiniHeart(Offset(px, py), p.size * density * 0.5f, drawColor)
                } else {
                    drawOval(
                        color = drawColor,
                        topLeft = Offset(px - p.size * 0.6f, py - p.size * 0.35f),
                        size = Size(p.size * 1.2f * density * 0.5f, p.size * 0.7f * density * 0.5f)
                    )
                }
            }
        }

        burstParticles.forEach { b ->
            val alpha = (1f - b.life / b.maxLife).coerceIn(0f, 1f)
            val cx = b.x * size.width
            val cy = b.y * size.height
            rotate(degrees = b.rotation, pivot = Offset(cx, cy)) {
                if (b.isHeart) {
                    drawMiniHeart(Offset(cx, cy), b.size * density * 0.5f, b.color.copy(alpha = alpha))
                } else {
                    drawRect(
                        color = b.color.copy(alpha = alpha),
                        topLeft = Offset(cx - b.size * 0.5f, cy - b.size * 0.3f),
                        size = Size(b.size * density * 0.55f, b.size * density * 0.35f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawMiniHeart(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + radius * 0.75f)
        cubicTo(
            center.x - radius * 1.2f, center.y + radius * 0.05f,
            center.x - radius * 0.9f, center.y - radius * 0.95f,
            center.x, center.y - radius * 0.25f
        )
        cubicTo(
            center.x + radius * 0.9f, center.y - radius * 0.95f,
            center.x + radius * 1.2f, center.y + radius * 0.05f,
            center.x, center.y + radius * 0.75f
        )
        close()
    }
    drawPath(path = path, color = color)
}
