package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HighlightRed
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SoftPinkPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GraphPoint(
    val value: Double,
    val timestamp: Long,
    val isAbnormal: Boolean
)

@Composable
fun LineGraph(
    points: List<GraphPoint>,
    minNormal: Double?,
    maxNormal: Double?,
    modifier: Modifier = Modifier
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(points) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Box(
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.4f), Color.White.copy(alpha = 0.1f))
                ),
                shape = MaterialTheme.shapes.medium
            )
            .padding(16.dp)
    ) {
        if (points.isEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val labelPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 32f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "No data points yet",
                    size.width / 2f,
                    size.height / 2f,
                    labelPaint
                )
            }
            return@Box
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val gridPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.LTGRAY
                strokeWidth = 1f
                style = android.graphics.Paint.Style.STROKE
            }

            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 24f
                isAntiAlias = true
            }

            // Calculations
            val minVal = minOf(points.minOf { it.value }, minNormal ?: points.minOf { it.value }) * 0.9
            val maxVal = maxOf(points.maxOf { it.value }, maxNormal ?: points.maxOf { it.value }) * 1.1
            val deltaVal = if (maxVal == minVal) 1.0 else (maxVal - minVal)

            val xInterval = if (points.size > 1) width / (points.size - 1) else width

            // Help calculate actual Y coordinates
            fun getY(value: Double): Float {
                val relativeRatio = (value - minVal) / deltaVal
                return (height - (relativeRatio * height)).toFloat()
            }

            // Draw Safe Normal range backdrop strip
            if (minNormal != null || maxNormal != null) {
                val topY = if (maxNormal != null) getY(maxNormal) else 0f
                val bottomY = if (minNormal != null) getY(minNormal) else height
                
                drawRect(
                    color = SafeGreen.copy(alpha = 0.08f),
                    topLeft = Offset(0f, topY),
                    size = Size(width, bottomY - topY)
                )

                // Draw dashed outline for normal thresholds
                if (maxNormal != null) {
                    drawLine(
                        color = SafeGreen.copy(alpha = 0.4f),
                        start = Offset(0f, topY),
                        end = Offset(width, topY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                }
                if (minNormal != null) {
                    drawLine(
                        color = SafeGreen.copy(alpha = 0.4f),
                        start = Offset(0f, bottomY),
                        end = Offset(width, bottomY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                }
            }

            // Draw custom backdrop grids
            for (i in 1..3) {
                val fraction = i / 4f
                val yGrid = height * fraction
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    start = Offset(0f, yGrid),
                    end = Offset(width, yGrid),
                    strokeWidth = 1f
                )
            }

            // Accumulate line paths
            val strokePath = Path()
            val fillPath = Path()

            points.forEachIndexed { index, point ->
                val x = index * xInterval
                val y = getY(point.value) * animationProgress.value + getY(minVal) * (1f - animationProgress.value)

                if (index == 0) {
                    strokePath.moveTo(x, y)
                    fillPath.moveTo(x, height)
                    fillPath.lineTo(x, y)
                } else {
                    strokePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }

                if (index == points.size - 1) {
                    fillPath.lineTo(x, height)
                    fillPath.close()
                }
            }

            // Draw shaded dynamic gradient path
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(SoftPinkPrimary.copy(alpha = 0.25f), Color.Transparent)
                )
            )

            // Draw line stroke path
            drawPath(
                path = strokePath,
                color = SoftPinkPrimary,
                style = Stroke(width = 6f)
            )

            // Draw individual anchor points
            points.forEachIndexed { index, point ->
                val x = index * xInterval
                val y = getY(point.value) * animationProgress.value + getY(minVal) * (1f - animationProgress.value)

                val pointColor = if (point.isAbnormal) HighlightRed else SafeGreen

                // Outer circle glow
                drawCircle(
                    color = pointColor.copy(alpha = 0.3f),
                    radius = 8.dp.toPx(),
                    center = Offset(x, y)
                )
                // Inner center point
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(x, y)
                )
                drawCircle(
                    color = pointColor,
                    radius = 3.dp.toPx(),
                    center = Offset(x, y)
                )

                // Text tag value labels on chart
                val isLabelOnTop = y > height / 2f
                val textYOffset = if (isLabelOnTop) -20f else 30f

                val valText = "%.1f".format(Locale.US, point.value)
                val formatter = SimpleDateFormat("MM.dd", Locale.US)
                val dateText = formatter.format(Date(point.timestamp))

                drawContext.canvas.nativeCanvas.drawText(
                    valText,
                    x - 20f,
                    y + textYOffset,
                    textPaint.apply {
                        color = pointColor.toArgb()
                        isFakeBoldText = true
                    }
                )
                
                // Show dates at the bottom baseline
                if (index == 0 || index == points.size - 1 || points.size < 5) {
                    drawContext.canvas.nativeCanvas.drawText(
                        dateText,
                        x - 30f,
                        height - 8f,
                        textPaint.apply {
                            color = android.graphics.Color.GRAY
                            isFakeBoldText = false
                        }
                    )
                }
            }
        }
    }
}
