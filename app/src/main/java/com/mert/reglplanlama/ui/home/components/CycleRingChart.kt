package com.mert.reglplanlama.ui.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mert.reglplanlama.data.model.PhaseSegment
import com.mert.reglplanlama.ui.theme.TextPrimary
import com.mert.reglplanlama.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CycleRingChart(
    segments: List<PhaseSegment>,
    currentDay: Int,
    modifier: Modifier = Modifier
) {
    val totalDays = segments.sumOf { it.durationDays }.coerceAtLeast(1)
    val currentPhase = segments.firstOrNull { currentDay in it.startDay..it.endDay } ?: segments.last()
    val strokeWidthPx = with(LocalDensity.current) { 28.dp.toPx() }
    val gapDegrees = 3f

    Box(modifier = modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = size.minDimension - strokeWidthPx
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            var startAngle = -90f // saat 12 hizasından başla
            segments.forEach { segment ->
                val fullSweep = (segment.durationDays.toFloat() / totalDays) * 360f
                drawArc(
                    color = segment.color,
                    startAngle = startAngle,
                    sweepAngle = (fullSweep - gapDegrees).coerceAtLeast(1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
                startAngle += fullSweep
            }

            // "Buradasın" göstergesi: mevcut günün açısında küçük bir nokta/işaret
            val currentAngle = -90f + (currentDay.toFloat() / totalDays) * 360f
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val indicatorPos = Offset(
                center.x + radius * cos(Math.toRadians(currentAngle.toDouble())).toFloat(),
                center.y + radius * sin(Math.toRadians(currentAngle.toDouble())).toFloat()
            )
            drawCircle(color = TextPrimary, radius = strokeWidthPx * 0.4f, center = indicatorPos)
        }

        // Halkanın merkezine bindirilen metin
        Box(contentAlignment = Alignment.Center) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${currentDay}. gün · ${currentPhase.simpleName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "(${currentPhase.medicalName})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
