package com.example.agents

import com.example.data.model.AirTrappingResult
import com.example.data.model.VentilatorParams
import com.example.data.model.WavePoint
import java.util.Locale
import kotlin.math.exp

object AirTrappingSimulationAgent {

    fun simulateAirTrapping(params: VentilatorParams): AirTrappingResult {
        // 1. Time Constant Tau (seconds)
        val tauSec = (params.airwayResistanceR * params.lungComplianceC) / 1000f

        // 2. Breath Cycle Times
        val totalPeriodSec = 60f / params.respiratoryRateBpm.coerceAtLeast(1f)
        val ieSum = params.ieRatioNumerator + params.ieRatioDenominator
        val tiSec = totalPeriodSec * (params.ieRatioNumerator / ieSum)
        val teSec = totalPeriodSec - tiSec

        // 3. Trapped Volume & Auto-PEEP
        val expFactor = exp(-teSec / tauSec.coerceAtLeast(0.01f))
        val trappedVolumeMl = if (expFactor >= 0.99f) {
            params.tidalVolumeMl * 2.5f
        } else {
            params.tidalVolumeMl * (expFactor / (1f - expFactor))
        }.coerceAtLeast(0f)

        val autoPeepCmH2O = trappedVolumeMl / params.lungComplianceC.coerceAtLeast(1f)
        val totalPeepCmH2O = params.setPeepCmH2O + autoPeepCmH2O

        // 4. Peak & Plateau Airway Pressures
        val inspFlowLps = (params.tidalVolumeMl / 1000f) / tiSec.coerceAtLeast(0.1f) // L/s
        val flowPressureDrop = inspFlowLps * params.airwayResistanceR
        val plateauPressure = totalPeepCmH2O + (params.tidalVolumeMl / params.lungComplianceC)
        val peakPressure = plateauPressure + flowPressureDrop

        // 5. Generate Waveforms over 3 breath cycles
        val flowWave = mutableListOf<WavePoint>()
        val volumeWave = mutableListOf<WavePoint>()
        val pressureWave = mutableListOf<WavePoint>()

        val numBreaths = 3
        val dt = 0.02f // 20ms steps
        val totalDurationSec = totalPeriodSec * numBreaths

        var currentTrappedVol = 0f

        var t = 0f
        while (t <= totalDurationSec) {
            val cycleTime = t % totalPeriodSec
            val isInspiration = cycleTime < tiSec

            var flowLmin = 0f
            var volumeMl = 0f
            var pressureCmH2O = params.setPeepCmH2O

            if (isInspiration) {
                val tInsp = cycleTime
                // Constant square wave inspiration or accelerating
                flowLmin = inspFlowLps * 60f
                volumeMl = currentTrappedVol + (params.tidalVolumeMl * (tInsp / tiSec))
                pressureCmH2O = params.setPeepCmH2O + (currentTrappedVol / params.lungComplianceC) +
                        ((params.tidalVolumeMl * (tInsp / tiSec)) / params.lungComplianceC) + flowPressureDrop
            } else {
                val tExp = cycleTime - tiSec
                val totalVolAtStartExp = currentTrappedVol + params.tidalVolumeMl
                val volExpiring = params.tidalVolumeMl * (1f - exp(-tExp / tauSec))
                volumeMl = (totalVolAtStartExp - volExpiring).coerceAtLeast(0f)

                // Expiratory flow exponential decay (negative values)
                val peakExpFlowLps = (totalVolAtStartExp / params.lungComplianceC) / (params.airwayResistanceR / 1000f) / 1000f
                flowLmin = -(peakExpFlowLps * exp(-tExp / tauSec) * 60f).coerceAtLeast(-120f)

                val dynamicAutoPeep = volumeMl / params.lungComplianceC
                pressureCmH2O = params.setPeepCmH2O + dynamicAutoPeep

                if (cycleTime >= totalPeriodSec - dt) {
                    currentTrappedVol = volumeMl
                }
            }

            flowWave.add(WavePoint(t, flowLmin))
            volumeWave.add(WavePoint(t, volumeMl))
            pressureWave.add(WavePoint(t, pressureCmH2O))

            t += dt
        }

        // 6. Mathematical Derivation Steps
        val steps = listOf(
            "1. Časová konstanta plic (τ) = Resistance (R) × Compliance (C) / 1000 = ${params.airwayResistanceR} cmH₂O·s/L × ${params.lungComplianceC} mL/cmH₂O / 1000 = ${String.format(Locale.US, "%.2f", tauSec)} s",
            "2. Celková perioda dechu (T) = 60 / RR = 60 / ${params.respiratoryRateBpm} = ${String.format(Locale.US, "%.2f", totalPeriodSec)} s",
            "3. Inspirační čas (Ti) = ${String.format(Locale.US, "%.2f", tiSec)} s | Expirační čas (Te) = ${String.format(Locale.US, "%.2f", teSec)} s (Poměr I:E = 1:${String.format(Locale.US, "%.1f", params.ieRatioDenominator)})",
            "4. Zadržený expirační objem (V_trapped) = VT × [ e^(-Te/τ) / (1 - e^(-Te/τ)) ] = ${String.format(Locale.US, "%.0f", trappedVolumeMl)} mL",
            "5. Vnitřní PEEP (Auto-PEEP) = V_trapped / Compliance = ${String.format(Locale.US, "%.0f", trappedVolumeMl)} mL / ${params.lungComplianceC} mL/cmH₂O = ${String.format(Locale.US, "%.1f", autoPeepCmH2O)} cmH₂O",
            "6. Celkový PEEP = PEEP_set + Auto-PEEP = ${params.setPeepCmH2O} + ${String.format(Locale.US, "%.1f", autoPeepCmH2O)} = ${String.format(Locale.US, "%.1f", totalPeepCmH2O)} cmH₂O",
            "7. P_plateau = ${String.format(Locale.US, "%.1f", plateauPressure)} cmH₂O | P_peak = ${String.format(Locale.US, "%.1f", peakPressure)} cmH₂O"
        )

        // 7. Clinical Recommendations
        val recs = mutableListOf<String>()
        val isSevere = autoPeepCmH2O >= 5.0f

        if (autoPeepCmH2O < 2.0f) {
            recs.add("✅ Fyziologický expirační čas: Žádný významný air trapping nebol detekován (Auto-PEEP < 2 cmH₂O).")
        } else {
            recs.add("⚠️ Detekována dynamická hyperinflace (Auto-PEEP = ${String.format(Locale.US, "%.1f", autoPeepCmH2O)} cmH₂O, Zadržený objem = ${String.format(Locale.US, "%.0f", trappedVolumeMl)} mL).")
            recs.add("1. Snižte dechovou frekvenci (RR) z ${params.respiratoryRateBpm.toInt()} na 8–10 dechů/min k prodloužení expiračního času Te (potřeba Te > 3–4 × τ = ${String.format(Locale.US, "%.1f", 3.5f * tauSec)} s).")
            recs.add("2. Upravte I:E poměr na 1:3 nebo 1:4 (přemístění inspiračního času ve prospěch výdechu).")
            recs.add("3. Mírně snižte dechový objem (VT) na 6 mL/kg ideální hmotnosti (IBW).")
            recs.add("4. Nastavte externí PEEP na cca 75–80% Auto-PEEPu (${String.format(Locale.US, "%.1f", 0.75f * autoPeepCmH2O)} cmH₂O) ke zmenšení práce dýchání při spouštění vdechu.")
            if (isSevere) {
                recs.add("🚨 Upozornění: Těžký Auto-PEEP ≥ 5 cmH₂O způsobuje hemodynamickou nestabilitu (pokles žilního návratu a tlaku)! V případě náhlé hypotenze odpojte pacienta od okruhu na 15–20 sekund.")
            }
        }

        return AirTrappingResult(
            ventilatorParams = params,
            timeConstantTauSec = tauSec,
            totalBreathPeriodSec = totalPeriodSec,
            inspiratoryTimeTiSec = tiSec,
            expiratoryTimeTeSec = teSec,
            trappedVolumeMl = trappedVolumeMl,
            intrinsicAutoPeepCmH2O = autoPeepCmH2O,
            totalPeepCmH2O = totalPeepCmH2O,
            peakAirwayPressureCmH2O = peakPressure,
            plateauPressureCmH2O = plateauPressure,
            flowTimeWaveform = flowWave,
            pressureTimeWaveform = pressureWave,
            volumeTimeWaveform = volumeWave,
            mathematicalDerivationSteps = steps,
            clinicalRecommendations = recs,
            isSevereAutoPeepWarning = isSevere
        )
    }
}
