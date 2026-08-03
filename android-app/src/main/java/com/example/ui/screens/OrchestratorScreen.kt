package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AnesthesiaViewModel
import com.example.ui.components.AgentTraceBar
import com.example.ui.components.FormattedMarkdownCard
import com.example.ui.components.PkPdGraphCanvas
import com.example.ui.components.WaveformGraphCanvas

@Composable
fun OrchestratorScreen(
    viewModel: AnesthesiaViewModel,
    modifier: Modifier = Modifier
) {
    var queryInput by remember { mutableStateOf("") }
    val response by viewModel.activeResponse.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()
    val patient by viewModel.patientProfile.collectAsStateWithLifecycle()

    val presets = listOf(
        "Dávkování Rocuronia u obézního pacienta 110 kg",
        "Air trapping a Auto-PEEP u pacienta s CHOPN",
        "TIVA Propofol a Remifentanil TCI model",
        "Reverze myorelaxace Sugammadexem",
        "Profylaxe PONV podle ESAIC doporučení",
        "Maximální bezpečná dávka Bupivacainu a LAST"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Hero Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Orchestrátor",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Multi-Agentní Anesteziologický Asistent",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aktivní pacient: ${patient.ageYears} let | ${patient.weightKg} kg (${patient.heightCm} cm) | BMI ${String.format("%.1f", patient.bmi)} kg/m²",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Preset Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = false,
                    onClick = {
                        queryInput = preset
                        viewModel.runUserQuery(preset)
                    },
                    label = { Text(preset, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Query Input Field
        OutlinedTextField(
            value = queryInput,
            onValueChange = { queryInput = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Zadejte odborný dotaz nebo klinický scénář...") },
            trailingIcon = {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.padding(12.dp))
                } else {
                    IconButton(onClick = { viewModel.runUserQuery(queryInput) }) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Odeslat",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Response Render
        response?.let { res ->
            // Agent Execution Pipeline Trace
            AgentTraceBar(stepsTrace = res.stepsTrace)

            Spacer(modifier = Modifier.height(12.dp))

            // Graph visualization if Air Trapping
            res.airTrappingResult?.let { airRes ->
                WaveformGraphCanvas(result = airRes)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Graph visualization if TIVA
            res.tivaResult?.let { tivaRes ->
                PkPdGraphCanvas(tivaResult = tivaRes)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Formatted Markdown Output
            FormattedMarkdownCard(markdownText = res.markdownOutput)
        } ?: run {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Vyberte rychlý scénář výše nebo zadejte dotaz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
