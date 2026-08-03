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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import com.example.agents.DosingCalculatorAgent
import com.example.data.model.DrugCategory
import com.example.ui.AnesthesiaViewModel

@Composable
fun DosingCalculatorScreen(
    viewModel: AnesthesiaViewModel,
    modifier: Modifier = Modifier
) {
    val patient by viewModel.patientProfile.collectAsStateWithLifecycle()
    var selectedCategoryFilter by remember { mutableStateOf("Všechny léky") }
    var searchQuery by remember { mutableStateOf("") }

    val categoryFilters = listOf("Všechny léky") + DrugCategory.values().map { it.displayName }

    val displayedDosages = remember(selectedCategoryFilter, searchQuery, patient) {
        val queryToPass = if (searchQuery.isNotBlank()) {
            searchQuery
        } else if (selectedCategoryFilter != "Všechny léky") {
            selectedCategoryFilter
        } else {
            ""
        }
        DosingCalculatorAgent.calculateDosage(queryToPass, patient)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Patient Demographics Controls Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Pacient",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Parametry Pacienta pro Výpočet Dávkování",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pohlaví: ${if (patient.isMale) "Muž" else "Žena"}", fontSize = 14.sp)
                    Switch(
                        checked = patient.isMale,
                        onCheckedChange = { viewModel.updatePatientProfile(patient.copy(isMale = it)) }
                    )
                }

                Text("Věk: ${patient.ageYears} let", fontSize = 14.sp)
                Slider(
                    value = patient.ageYears.toFloat(),
                    onValueChange = { viewModel.updatePatientProfile(patient.copy(ageYears = it.toInt())) },
                    valueRange = 1f..100f
                )

                Text("Celková hmotnost (TBW): ${patient.weightKg.toInt()} kg", fontSize = 14.sp)
                Slider(
                    value = patient.weightKg,
                    onValueChange = { viewModel.updatePatientProfile(patient.copy(weightKg = it)) },
                    valueRange = 10f..200f
                )

                Text("Výška: ${patient.heightCm.toInt()} cm", fontSize = 14.sp)
                Slider(
                    value = patient.heightCm,
                    onValueChange = { viewModel.updatePatientProfile(patient.copy(heightCm = it)) },
                    valueRange = 100f..220f
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Derived Weight Indices Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("IBW: ${String.format("%.1f", patient.idealBodyWeightKg)} kg", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Text("ABW: ${String.format("%.1f", patient.adjustedBodyWeightKg)} kg", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Text("LBM: ${String.format("%.1f", patient.leanBodyMassKg)} kg", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("BMI: ${String.format("%.1f", patient.bmi)} kg/m²", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar for Drugs
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Vyhledat lék podle násobu nebo obchodního názvu (např. Diprivan, Esmeron, Noradrenalin)...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Vyhledávání") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categoryFilters.forEach { cat ->
                FilterChip(
                    selected = selectedCategoryFilter == cat,
                    onClick = {
                        selectedCategoryFilter = cat
                        searchQuery = "" // Reset text search when category picked
                    },
                    label = { Text(cat, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Render Drug Dosage Calculation Cards
        displayedDosages.forEach { dose ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dose.drugName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = dose.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Indikace: ${dose.indication}", fontSize = 13.sp)
                    Text("Dávka/kg: ${dose.dosePerKgText} (${dose.weightBasis})", fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Celková vypočtená dávka:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = dose.calculatedTotalDoseText,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    dose.physiologicalLimitNotice?.let { limitNotice ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ $limitNotice",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("📐 Mezikrok a dosazený vzorec:", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = dose.mathFormulaStepByStep,
                        fontSize = 11.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("📚 Citace: ${dose.referenceCitation}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
