package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.ClockSnapshot
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogWatchDial(
    snapshot: ClockSnapshot,
    contentDesc: String,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLow
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val outline = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = contentDesc }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.94f

        // Ambient radial glow behind bezel
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.12f
            ),
            radius = radius * 1.12f,
            center = center
        )

        // Outer metallic bezel
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    outline.copy(alpha = 0.95f),
                    surfaceHigh.copy(alpha = 0.7f),
                    outline.copy(alpha = 0.5f)
                ),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            ),
            radius = radius,
            center = center
        )

        // Main watch face
        val faceRadius = radius * 0.92f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    surfaceHigh,
                    surfaceLow
                ),
                center = Offset(center.x, center.y - faceRadius * 0.2f),
                radius = faceRadius * 1.2f
            ),
            radius = faceRadius,
            center = center
        )

        // Subtle inner chapter ring
        drawCircle(
            color = outline.copy(alpha = 0.45f),
            radius = faceRadius * 0.78f,
            center = center,
            style = Stroke(width = radius * 0.008f)
        )

        // 60 minute / second tick marks
        for (i in 0 until 60) {
            val angleRad = (i * 6.0 - 90.0) * PI / 180.0
            val isCardinal = i % 15 == 0
            val isHour = i % 5 == 0
            val outerR = faceRadius * 0.94f
            val innerR = when {
                isCardinal -> faceRadius * 0.79f
                isHour -> faceRadius * 0.84f
                else -> faceRadius * 0.89f
            }
            val start = Offset(
                center.x + (cos(angleRad) * innerR).toFloat(),
                center.y + (sin(angleRad) * innerR).toFloat()
            )
            val end = Offset(
                center.x + (cos(angleRad) * outerR).toFloat(),
                center.y + (sin(angleRad) * outerR).toFloat()
            )
            drawLine(
                color = when {
                    isCardinal -> primaryColor
                    isHour -> onSurface.copy(alpha = 0.85f)
                    else -> onSurface.copy(alpha = 0.28f)
                },
                start = start,
                end = end,
                strokeWidth = when {
                    isCardinal -> radius * 0.032f
                    isHour -> radius * 0.018f
                    else -> radius * 0.009f
                },
                cap = StrokeCap.Round
            )
        }

        // Smooth fractional angles
        val secondFloat = snapshot.second + snapshot.millis / 1000f
        val minuteFloat = snapshot.minute + secondFloat / 60f
        val hourFloat = (snapshot.hour24 % 12) + minuteFloat / 60f

        // Hour hand
        drawClockHand(
            center = center,
            angleDeg = hourFloat * 30f,
            length = faceRadius * 0.50f,
            tailLength = faceRadius * 0.12f,
            strokeWidth = radius * 0.044f,
            color = onSurface
        )

        // Minute hand
        drawClockHand(
            center = center,
            angleDeg = minuteFloat * 6f,
            length = faceRadius * 0.72f,
            tailLength = faceRadius * 0.14f,
            strokeWidth = radius * 0.030f,
            color = primaryColor
        )

        // Second hand (slim sweeping precision teal)
        drawClockHand(
            center = center,
            angleDeg = secondFloat * 6f,
            length = faceRadius * 0.82f,
            tailLength = faceRadius * 0.20f,
            strokeWidth = radius * 0.014f,
            color = secondaryColor
        )

        // Center pivot cap
        drawCircle(
            color = primaryColor,
            radius = radius * 0.052f,
            center = center
        )
        drawCircle(
            color = surfaceLow,
            radius = radius * 0.022f,
            center = center
        )
    }
}

private fun DrawScope.drawClockHand(
    center: Offset,
    angleDeg: Float,
    length: Float,
    tailLength: Float,
    strokeWidth: Float,
    color: Color,
) {
    val rad = (angleDeg - 90f) * PI / 180.0
    val cosA = cos(rad).toFloat()
    val sinA = sin(rad).toFloat()
    val start = Offset(center.x - cosA * tailLength, center.y - sinA * tailLength)
    val end = Offset(center.x + cosA * length, center.y + sinA * length)
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

@Composable
fun StopwatchDialCanvas(
    elapsedMillis: Long,
    isRunning: Boolean,
    contentDesc: String,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outline
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLow
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val onSurface = MaterialTheme.colorScheme.onSurface

    val activeColor = if (isRunning) secondaryColor else primaryColor

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = contentDesc }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.94f
        val ringStroke = radius * 0.055f
        val arcRadius = radius * 0.89f

        // Background face disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(surfaceHigh.copy(alpha = 0.72f), surfaceLow),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // Base circular track
        drawCircle(
            color = outline.copy(alpha = 0.45f),
            radius = arcRadius,
            center = center,
            style = Stroke(width = ringStroke)
        )

        // Progress sweep based on 60-second cycle
        val cycleFraction = ((elapsedMillis % 60_000L).toFloat() / 60_000f)
        val sweepAngle = cycleFraction * 360f
        if (elapsedMillis > 0L) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        primaryColor,
                        activeColor,
                        primaryColor
                    ),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = if (sweepAngle == 0f) 360f else sweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                size = Size(arcRadius * 2f, arcRadius * 2f),
                style = Stroke(width = ringStroke, cap = StrokeCap.Round)
            )
        }

        // Radial tick marks inside the ring
        val tickOuter = radius * 0.79f
        for (i in 0 until 60) {
            val angleRad = (i * 6.0 - 90.0) * PI / 180.0
            val isMajor = i % 5 == 0
            val tickInner = if (isMajor) radius * 0.71f else radius * 0.745f
            val passed = (i / 60f) <= cycleFraction && elapsedMillis > 0L
            drawLine(
                color = when {
                    passed -> activeColor.copy(alpha = if (isMajor) 0.95f else 0.65f)
                    isMajor -> onSurface.copy(alpha = 0.45f)
                    else -> onSurface.copy(alpha = 0.16f)
                },
                start = Offset(
                    center.x + (cos(angleRad) * tickInner).toFloat(),
                    center.y + (sin(angleRad) * tickInner).toFloat()
                ),
                end = Offset(
                    center.x + (cos(angleRad) * tickOuter).toFloat(),
                    center.y + (sin(angleRad) * tickOuter).toFloat()
                ),
                strokeWidth = if (isMajor) radius * 0.018f else radius * 0.009f,
                cap = StrokeCap.Round
            )
        }

        // Glowing progress head dot
        if (elapsedMillis > 0L) {
            val headAngleRad = (cycleFraction * 360.0 - 90.0) * PI / 180.0
            val headPos = Offset(
                center.x + (cos(headAngleRad) * arcRadius).toFloat(),
                center.y + (sin(headAngleRad) * arcRadius).toFloat()
            )
            drawCircle(
                color = activeColor.copy(alpha = 0.35f),
                radius = ringStroke * 1.4f,
                center = headPos
            )
            drawCircle(
                color = activeColor,
                radius = ringStroke * 0.65f,
                center = headPos
            )
        }
    }
}
