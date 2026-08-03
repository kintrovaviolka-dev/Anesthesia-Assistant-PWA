package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AnesthesiaViewModel
import com.example.ui.components.PkPdGraphCanvas

@Composable
fun TivaTciScreen(
    viewModel: AnesthesiaViewModel,
    modifier: Modifier = Modifier
) {
    val tivaParams by viewModel.tivaParams.collectAsStateWithLifecycle()
    val tivaResult by viewModel.standaloneTiva.collectAsStateWithLifecycle()

    val isPropofol = tivaParams.drugName.equals("Propofol", ignoreCase = true)
    val isCeTarget = tivaParams.targetType.contains("Ce") || tivaParams.targetType.lowercase().contains("efekt")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Validation Warning Card if Patient Parameters exceed model boundaries
        if (tivaResult.isOutsideValidation) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Varování",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tivaResult.validationWarning ?: "Tento model nebyl validován pro zadané parametry.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // TIVA/TCI Model Selector Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Vaccines,
                        contentDescription = "TIVA",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TIVA / TCI Farmakokinetický Simulátor",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Aktivní lék:", fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isPropofol,
                        onClick = { viewModel.updateTivaParams(tivaParams.copy(drugName = "Propofol", pkModelName = "Schnider", targetConcentration = 3.5f)) },
                        label = { Text("Propofol 1%") }
                    )
                    FilterChip(
                        selected = !isPropofol,
                        onClick = { viewModel.updateTivaParams(tivaParams.copy(drugName = "Remifentanil", pkModelName = "Minto", targetConcentration = 3.0f)) },
                        label = { Text("Remifentanil") }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("PK/PD Model:", fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isPropofol) {
                        FilterChip(
                            selected = tivaParams.pkModelName == "Schnider",
                            onClick = { viewModel.updateTivaParams(tivaParams.copy(pkModelName = "Schnider")) },
                            label = { Text("Schnider (LBM)") }
                        )
                        FilterChip(
                            selected = tivaParams.pkModelName == "Marsh",
                            onClick = { viewModel.updateTivaParams(tivaParams.copy(pkModelName = "Marsh")) },
                            label = { Text("Marsh (TBW)") }
                        )
                    } else {
                        FilterChip(
                            selected = true,
                            onClick = { },
                            label = { Text("Minto Model (LBM & Věk)") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("Režim cílení (Targeting):", fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isCeTarget,
                        onClick = { viewModel.updateTivaParams(tivaParams.copy(targetType = "Efektové místo (Ce)")) },
                        label = { Text("Efektové místo (Ce)") }
                    )
                    FilterChip(
                        selected = !isCeTarget,
                        onClick = { viewModel.updateTivaParams(tivaParams.copy(targetType = "Plazma (Cp)")) },
                        label = { Text("Plazmatická koncentrace (Cp)") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val unitText = if (isPropofol) "µg/ml" else "ng/ml"
                Text("Cílová koncentrace (${if (isCeTarget) "Ce" else "Cp"}): ${tivaParams.targetConcentration} $unitText", fontSize = 14.sp)
                Slider(
                    value = tivaParams.targetConcentration,
                    onValueChange = { viewModel.updateTivaParams(tivaParams.copy(targetConcentration = (it * 10f).toInt() / 10f)) },
                    valueRange = if (isPropofol) 1.0f..8.0f else 0.5f..10.0f
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // PK/PD Timeline Canvas Graph
        PkPdGraphCanvas(tivaResult = tivaResult)

        Spacer(modifier = Modifier.height(16.dp))

        // Schedule & Awakening Estimation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "💉 Indukční bolus:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tivaResult.inductionBolusText,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "⏱️ Infuzní schéma udržování anestezie:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                tivaResult.maintenanceSchedule.forEach { step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(step.timeMinutesLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${String.format("%.1f", step.rateMgKgHr)} mg/kg/h", fontSize = 13.sp)
                        Text("${String.format("%.1f", step.rateMlHr)} ml/h", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Odhadovaná doba do probuzení po zastavení infuze:",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "cca ${String.format("%.1f", tivaResult.timeToAwakenMinutes)} minut",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("📐 Mezivýpočty a PK vzorce:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                tivaResult.mathematicalSteps.forEach { stepText ->
                    Text(
                        text = stepText,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("📚 Validace a citace publikace: ${tivaResult.modelValidationRef}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
