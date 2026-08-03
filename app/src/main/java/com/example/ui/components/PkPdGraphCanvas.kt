package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.model.TivaResult
import com.example.ui.theme.MedicalDarkSurface
import com.example.ui.theme.MedicalPrimaryCyan
import com.example.ui.theme.MedicalSecondaryTeal
import com.example.ui.theme.MedicalWarningAmber

@Composable
fun PkPdGraphCanvas(
    tivaResult: TivaResult,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalDarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "TIVA/TCI Koncentrační křivky (Cp vs Ce)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFF0B1220), shape = RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                val width = size.width
                val height = size.height

                val cpPoints = tivaResult.plasmaConcPoints
                val cePoints = tivaResult.effectSiteConcPoints

                if (cpPoints.isEmpty()) return@Canvas

                val maxConc = (cpPoints.maxOf { it.value } * 1.2f).coerceAtLeast(1.0f)
                val maxTime = cpPoints.last().timeSec.coerceAtLeast(10f)

                // Grid background
                for (i in 0..4) {
                    val y = height - (i * (height / 4))
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f
                    )
                }

                // Target Concentration Line
                val targetY = height - ((tivaResult.params.targetConcentration / maxConc) * height)
                drawLine(
                    color = MedicalWarningAmber,
                    start = Offset(0f, targetY),
                    end = Offset(width, targetY),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                drawText(
                    textMeasurer = textMeasurer,
                    text = "Cílová Ce = ${tivaResult.params.targetConcentration}",
                    style = TextStyle(color = MedicalWarningAmber, fontSize = 10.sp),
                    topLeft = Offset(10f, targetY - 18f)
                )

                // Plasma Path (Cp) - Cyan
                val pathCp = Path()
                cpPoints.forEachIndexed { i, pt ->
                    val x = (pt.timeSec / maxTime) * width
                    val y = height - ((pt.value / maxConc) * height)
                    if (i == 0) pathCp.moveTo(x, y) else pathCp.lineTo(x, y)
                }
                drawPath(path = pathCp, color = MedicalPrimaryCyan, style = Stroke(width = 3f))

                // Effect Site Path (Ce) - Teal
                val pathCe = Path()
                cePoints.forEachIndexed { i, pt ->
                    val x = (pt.timeSec / maxTime) * width
                    val y = height - ((pt.value / maxConc) * height)
                    if (i == 0) pathCe.moveTo(x, y) else pathCe.lineTo(x, y)
                }
                drawPath(path = pathCe, color = MedicalSecondaryTeal, style = Stroke(width = 3f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "━ Cp (Plazma)",
                    color = MedicalPrimaryCyan,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(end = 16.dp)
                )
                Text(
                    text = "━ Ce (Efektové místo)",
                    color = MedicalSecondaryTeal,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(end = 16.dp)
                )
                Text(
                    text = "--- Cílová hodnota",
                    color = MedicalWarningAmber,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
