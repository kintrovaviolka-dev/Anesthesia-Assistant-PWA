package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AnesthesiaViewModel
import com.example.ui.components.FormattedMarkdownCard
import com.example.ui.components.WaveformGraphCanvas

@Composable
fun AirTrappingSimulatorScreen(
    viewModel: AnesthesiaViewModel,
    modifier: Modifier = Modifier
) {
    val ventParams by viewModel.ventilatorParams.collectAsStateWithLifecycle()
    val airTrappingResult by viewModel.standaloneAirTrapping.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Ventilator Parameters Adjustment Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = "Ventilátor",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Simulátor Air Trappingu & Ventilační Parametry",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Dechový objem (VT): ${ventParams.tidalVolumeMl.toInt()} mL", fontSize = 14.sp)
                Slider(
                    value = ventParams.tidalVolumeMl,
                    onValueChange = { viewModel.updateVentilatorParams(ventParams.copy(tidalVolumeMl = it)) },
                    valueRange = 300f..800f
                )

                Text("Dechová frekvence (RR): ${ventParams.respiratoryRateBpm.toInt()} dechů/min", fontSize = 14.sp)
                Slider(
                    value = ventParams.respiratoryRateBpm,
                    onValueChange = { viewModel.updateVentilatorParams(ventParams.copy(respiratoryRateBpm = it)) },
                    valueRange = 6f..30f
                )

                Text("Poměr I:E = 1 : ${String.format("%.1f", ventParams.ieRatioDenominator)}", fontSize = 14.sp)
                Slider(
                    value = ventParams.ieRatioDenominator,
                    onValueChange = { viewModel.updateVentilatorParams(ventParams.copy(ieRatioDenominator = it)) },
                    valueRange = 1f..5f
                )

                Text("Odpor dýchacích cest (R): ${ventParams.airwayResistanceR.toInt()} cmH₂O·s/L (Norma: 5-10, CHOPN: 15-30)", fontSize = 14.sp)
                Slider(
                    value = ventParams.airwayResistanceR,
                    onValueChange = { viewModel.updateVentilatorParams(ventParams.copy(airwayResistanceR = it)) },
                    valueRange = 5f..40f
                )

                Text("Poddatnost plic (C): ${ventParams.lungComplianceC.toInt()} mL/cmH₂O (Norma: 50-80, ARDS: 20-30)", fontSize = 14.sp)
                Slider(
                    value = ventParams.lungComplianceC,
                    onValueChange = { viewModel.updateVentilatorParams(ventParams.copy(lungComplianceC = it)) },
                    valueRange = 15f..100f
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Animated Multi-Waveform Compose Canvas Graph
        WaveformGraphCanvas(result = airTrappingResult)

        Spacer(modifier = Modifier.height(16.dp))

        // Mathematical Derivation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📐 Matematické a fyziologické odvození:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                airTrappingResult.mathematicalDerivationSteps.forEach { step ->
                    Text(
                        text = step,
                        fontSize = 12.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "💡 Klinická doporučení k úpravě ventilátoru:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                airTrappingResult.clinicalRecommendations.forEach { rec ->
                    Text(
                        text = rec,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}
