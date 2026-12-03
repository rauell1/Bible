package com.scripturepath.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class DailyMinutesBar(
    val dayLabel: String,
    val minutes: Int
)

data class JourneyEraNode(
    val eraName: String,
    val shortLabel: String,
    val completedCount: Int,
    val totalCount: Int
)

/**
 * Pure Compose Canvas scenic header tailored to each Biblical era with gentle ambient motion.
 */
@Composable
fun HeroEraIllustration(
    era: String,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    val infiniteTransition = rememberInfiniteTransition(label = "era_ambient")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "era_phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "era_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Warm sky gradient background
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.24f),
                        secondary.copy(alpha = 0.16f),
                        surfaceVariant.copy(alpha = 0.45f)
                    )
                )
            )

            // Soft glowing sun / starlight orb
            val orbCenter = Offset(w * 0.80f, h * 0.34f)
            drawCircle(
                color = secondary.copy(alpha = 0.18f),
                radius = h * 0.34f * pulse,
                center = orbCenter
            )
            drawCircle(
                color = secondary.copy(alpha = 0.42f),
                radius = h * 0.16f,
                center = orbCenter
            )

            when {
                era.contains("Beginnings", ignoreCase = true) -> {
                    // Rainbow promise arcs
                    val arcColors = listOf(
                        primary.copy(alpha = 0.55f),
                        secondary.copy(alpha = 0.55f),
                        tertiary.copy(alpha = 0.55f)
                    )
                    arcColors.forEachIndexed { idx, color ->
                        val inset = 16f + idx * 14f
                        drawArc(
                            color = color,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(w * 0.08f + inset, h * 0.24f + inset),
                            size = Size(w * 0.56f - inset * 2f, h * 1.1f - inset * 2f),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                    }
                }
                era.contains("Patriarchs", ignoreCase = true) -> {
                    // Starry desert sky + rolling dunes
                    val starCoords = listOf(
                        0.12f to 0.24f, 0.24f to 0.16f, 0.36f to 0.30f,
                        0.50f to 0.18f, 0.62f to 0.28f, 0.42f to 0.44f
                    )
                    starCoords.forEachIndexed { idx, (sx, sy) ->
                        val twinkle = 0.45f + 0.55f * sin((phase * 2f * PI + idx).toFloat()).let { (it + 1f) / 2f }
                        drawCircle(
                            color = primary.copy(alpha = 0.7f * twinkle),
                            radius = 4f + (idx % 2) * 2f,
                            center = Offset(w * sx, h * sy)
                        )
                    }
                }
                era.contains("Exodus", ignoreCase = true) -> {
                    // Animated parted sea waves
                    val wavePath = Path()
                    val waveOffset = phase * 2f * PI.toFloat()
                    wavePath.moveTo(0f, h * 0.72f)
                    var x = 0f
                    while (x <= w) {
                        val y = h * 0.70f + sin(x * 0.03f + waveOffset) * 10f
                        wavePath.lineTo(x, y)
                        x += 12f
                    }
                    drawPath(
                        path = wavePath,
                        color = primary.copy(alpha = 0.5f),
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                }
                era.contains("Gospels", ignoreCase = true) -> {
                    // Gentle radiant cross silhouette on hill
                    val cx = w * 0.24f
                    drawLine(
                        color = primary.copy(alpha = 0.65f),
                        start = Offset(cx, h * 0.18f),
                        end = Offset(cx, h * 0.78f),
                        strokeWidth = 8f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = primary.copy(alpha = 0.65f),
                        start = Offset(cx - 22f, h * 0.36f),
                        end = Offset(cx + 22f, h * 0.36f),
                        strokeWidth = 8f,
                        cap = StrokeCap.Round
                    )
                }
                else -> {
                    // Gently pulsing light rays
                    for (i in 0 until 6) {
                        val angle = (i * 60f + phase * 30f) * (PI / 180.0)
                        val start = Offset(
                            orbCenter.x + cos(angle).toFloat() * h * 0.20f,
                            orbCenter.y + sin(angle).toFloat() * h * 0.20f
                        )
                        val end = Offset(
                            orbCenter.x + cos(angle).toFloat() * h * 0.36f,
                            orbCenter.y + sin(angle).toFloat() * h * 0.36f
                        )
                        drawLine(
                            color = secondary.copy(alpha = 0.45f),
                            start = start,
                            end = end,
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Rolling foreground hills
            val hill1 = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.76f)
                quadraticTo(w * 0.28f, h * 0.54f, w * 0.58f, h * 0.78f)
                quadraticTo(w * 0.80f, h * 0.94f, w, h * 0.72f)
                lineTo(w, h)
                close()
            }
            drawPath(path = hill1, color = primary.copy(alpha = 0.22f))

            val hill2 = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.86f)
                quadraticTo(w * 0.45f, h * 0.68f, w, h * 0.86f)
                lineTo(w, h)
                close()
            }
            drawPath(path = hill2, color = primary.copy(alpha = 0.34f))
        }
    }
}

/**
 * Genesis-to-Revelation visual stepping-stone journey path across all Biblical eras.
 */
@Composable
fun BibleJourneyMapCard(
    nodes: List<JourneyEraNode>,
    modifier: Modifier = Modifier
) {
    if (nodes.isEmpty()) return
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    val infiniteTransition = rememberInfiniteTransition(label = "journey_pulse")
    val activePulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "active_node_pulse"
    )

    val activeIndex = nodes.indexOfFirst { it.completedCount < it.totalCount }
        .let { if (it == -1) nodes.lastIndex else it }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Your Genesis to Revelation Path",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                val count = nodes.size
                val padX = 24f
                val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                val stepX = if (count > 1) usableW / (count - 1) else 0f
                val centerY = size.height / 2f

                // Connecting line
                if (count > 1) {
                    drawLine(
                        color = trackColor,
                        start = Offset(padX, centerY),
                        end = Offset(size.width - padX, centerY),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                    val completedWidth = stepX * activeIndex
                    if (completedWidth > 0f) {
                        drawLine(
                            color = primary,
                            start = Offset(padX, centerY),
                            end = Offset(padX + completedWidth, centerY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                nodes.forEachIndexed { idx, node ->
                    val cx = padX + stepX * idx
                    val ratio = if (node.totalCount > 0) {
                        node.completedCount.toFloat() / node.totalCount.toFloat()
                    } else {
                        0f
                    }
                    val isDone = ratio >= 1f
                    val isCurrent = idx == activeIndex

                    if (isCurrent) {
                        drawCircle(
                            color = secondary.copy(alpha = 0.28f),
                            radius = 15f * activePulse,
                            center = Offset(cx, centerY)
                        )
                    }
                    drawCircle(
                        color = when {
                            isDone -> primary
                            isCurrent -> secondary
                            ratio > 0f -> primary.copy(alpha = 0.55f)
                            else -> trackColor
                        },
                        radius = if (isCurrent) 12f else 9f,
                        center = Offset(cx, centerY)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                nodes.forEach { node ->
                    Text(
                        text = node.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}

/**
 * Animated 7-day reading minutes bar chart with a dashed daily goal line.
 */
@Composable
fun WeeklyReadingChartCard(
    bars: List<DailyMinutesBar>,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) return
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    var playAnim by remember { mutableStateOf(false) }
    LaunchedEffect(bars) { playAnim = true }
    val animFraction by animateFloatAsState(
        targetValue = if (playAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "bar_chart_grow"
    )

    val maxMinutes = maxOf(dailyGoalMinutes, bars.maxOfOrNull { it.minutes } ?: 10, 5)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last 7 Days Reading",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Goal: ${dailyGoalMinutes}m/day",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                val w = size.width
                val h = size.height
                val slotW = w / bars.size.coerceAtLeast(1)
                val barW = (slotW * 0.46f).coerceAtMost(38f)

                // Dashed goal line
                val goalY = h - (dailyGoalMinutes.toFloat() / maxMinutes.toFloat()) * (h - 12f)
                drawLine(
                    color = secondary.copy(alpha = 0.7f),
                    start = Offset(0f, goalY),
                    end = Offset(w, goalY),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                bars.forEachIndexed { idx, bar ->
                    val left = idx * slotW + (slotW - barW) / 2f
                    // Background track
                    drawRoundRect(
                        color = trackColor.copy(alpha = 0.35f),
                        topLeft = Offset(left, 6f),
                        size = Size(barW, h - 6f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    val ratio = (bar.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                    val barH = (h - 12f) * ratio * animFraction
                    if (barH > 2f) {
                        val hitGoal = bar.minutes >= dailyGoalMinutes
                        drawRoundRect(
                            color = if (hitGoal) secondary else primary,
                            topLeft = Offset(left, h - barH),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                bars.forEach { bar ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = bar.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${bar.minutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Lightweight celebratory sparkle burst when a user masters a hero quiz.
 */
@Composable
fun CelebrationBurstBanner(
    visible: Boolean,
    message: String,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "celebration_burst"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val colors = listOf(primary, secondary, tertiary)
                for (i in 0 until 14) {
                    val angle = (i * (360f / 14f)) * (PI / 180.0)
                    val dist = (size.width * 0.36f) * progress
                    val alpha = (1f - progress * 0.55f).coerceIn(0f, 1f)
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = alpha),
                        radius = 5f * (1f - progress * 0.3f),
                        center = Offset(
                            center.x + cos(angle).toFloat() * dist,
                            center.y + sin(angle).toFloat() * (size.height * 0.42f * progress)
                        )
                    )
                }
            }
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
