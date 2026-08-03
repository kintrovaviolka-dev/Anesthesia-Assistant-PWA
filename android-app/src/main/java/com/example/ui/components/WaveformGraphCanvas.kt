package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AirTrappingResult
import com.example.ui.theme.MedicalDangerRed
import com.example.ui.theme.MedicalPrimaryCyan
import com.example.ui.theme.MedicalSecondaryTeal
import com.example.ui.theme.MedicalWarningAmber

@Composable
fun WaveformGraphCanvas(
    result: AirTrappingResult,
    modifier: Modifier = Modifier
) {
    var selectedGraphIndex by remember { mutableIntStateOf(0) } // 0: Flow, 1: Pressure, 2: Volume
    val textMeasurer = rememberTextMeasurer()

    val waveformPoints = when (selectedGraphIndex) {
        0 -> result.flowTimeWaveform
        1 -> result.pressureTimeWaveform
        else -> result.volumeTimeWaveform
    }

    val graphTitle = when (selectedGraphIndex) {
        0 -> "Průtok (Flow) v čase [L/min]"
        1 -> "Tlak v dýchacích cestách (Pressure) v čase [cmH₂O]"
        else -> "Dechový objem (Volume) v čase [mL]"
    }

    val curveColor = when (selectedGraphIndex) {
        0 -> MedicalPrimaryCyan
        1 -> MedicalWarningAmber
        else -> MedicalSecondaryTeal
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = graphTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Selector for Flow, Pressure, Volume
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Průtok (Flow)", "Tlak (Pressure)", "Objem (Volume)").forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedGraphIndex == index,
                        onClick = { selectedGraphIndex = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                    ) {
                        Text(text = label, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Custom Compose Canvas Graph
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFF0B1220), shape = RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                val width = size.width
                val height = size.height

                if (waveformPoints.isEmpty()) return@Canvas

                val minVal = waveformPoints.minOf { it.value }
                val maxVal = waveformPoints.maxOf { it.value }
                val minTime = waveformPoints.first().timeSec
                val maxTime = waveformPoints.last().timeSec

                val yRange = (maxVal - minVal).coerceAtLeast(10f)
                val timeRange = (maxTime - minTime).coerceAtLeast(1f)

                // Grid lines
                val gridLines = 4
                for (i in 0..gridLines) {
                    val y = height - (i * (height / gridLines))
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f
                    )
                }

                // Zero line for Flow graph
                if (selectedGraphIndex == 0 && minVal < 0 && maxVal > 0) {
                    val zeroY = height - ((0f - minVal) / yRange) * height
                    drawLine(
                        color = Color(0xFF475569),
                        start = Offset(0f, zeroY),
                        end = Offset(width, zeroY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                    drawText(
                        textMeasurer = textMeasurer,
                        text = "0 L/min",
                        style = TextStyle(color = Color(0xFF94A3B8), fontSize = 10.sp),
                        topLeft = Offset(10f, zeroY - 20f)
                    )
                }

                // Auto-PEEP indicator line if Pressure graph
                if (selectedGraphIndex == 1 && result.intrinsicAutoPeepCmH2O > 0.5f) {
                    val autoPeepY = height - (((result.totalPeepCmH2O) - minVal) / yRange) * height
                    drawLine(
                        color = MedicalDangerRed,
                        start = Offset(0f, autoPeepY),
                        end = Offset(width, autoPeepY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )
                    drawText(
                        textMeasurer = textMeasurer,
                        text = "Auto-PEEP (${String.format("%.1f", result.intrinsicAutoPeepCmH2O)} cmH₂O)",
                        style = TextStyle(color = MedicalDangerRed, fontSize = 10.sp),
                        topLeft = Offset(width - 220f, autoPeepY - 20f)
                    )
                }

                // Draw Waveform Curve
                val path = Path()
                waveformPoints.forEachIndexed { i, pt ->
                    val x = ((pt.timeSec - minTime) / timeRange) * width
                    val y = height - ((pt.value - minVal) / yRange) * height
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                drawPath(
                    path = path,
                    color = curveColor,
                    style = Stroke(width = 3f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Auto-PEEP: ${String.format("%.1f", result.intrinsicAutoPeepCmH2O)} cmH₂O",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (result.isSevereAutoPeepWarning) MedicalDangerRed else MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Zadržený objem: ${String.format("%.0f", result.trappedVolumeMl)} mL",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "τ (Tau): ${String.format("%.2f", result.timeConstantTauSec)} s",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
