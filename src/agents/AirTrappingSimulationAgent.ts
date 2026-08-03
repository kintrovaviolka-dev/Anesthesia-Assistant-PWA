import { PatientProfile } from "../data/models/PatientProfile";

export interface VentilatorParams {
  tidalVolumeMl: number;
  respiratoryRateBpm: number;
  ieRatioNumerator: number;
  ieRatioDenominator: number;
  setPeepCmH2O: number;
  airwayResistanceR: number; // cmH2O * s / L
  lungComplianceC: number;    // mL / cmH2O
}

export interface WavePoint {
  timeSec: number;
  value: number;
}

export interface AirTrappingResult {
  ventilatorParams: VentilatorParams;
  timeConstantTauSec: number;
  totalBreathPeriodSec: number;
  inspiratoryTimeTiSec: number;
  expiratoryTimeTeSec: number;
  trappedVolumeMl: number;
  intrinsicAutoPeepCmH2O: number;
  totalPeepCmH2O: number;
  peakAirwayPressureCmH2O: number;
  plateauPressureCmH2O: number;
  flowTimeWaveform: WavePoint[];
  pressureTimeWaveform: WavePoint[];
  volumeTimeWaveform: WavePoint[];
  mathematicalDerivationSteps: string[];
  clinicalRecommendations: string[];
  isSevereAutoPeepWarning: boolean;
}

export class AirTrappingSimulationAgent {
  public static simulateAirTrapping(params: VentilatorParams): AirTrappingResult {
    const r = params.airwayResistanceR;
    const c = params.lungComplianceC;
    const vt = params.tidalVolumeMl;
    const rr = Math.max(1, params.respiratoryRateBpm);
    const setPeep = params.setPeepCmH2O;

    // 1. Time Constant Tau (seconds)
    const tauSec = (r * c) / 1000.0;

    // 2. Breath Cycle Times
    const totalPeriodSec = 60.0 / rr;
    const ieSum = params.ieRatioNumerator + params.ieRatioDenominator;
    const tiSec = totalPeriodSec * (params.ieRatioNumerator / ieSum);
    const teSec = totalPeriodSec - tiSec;

    // 3. Trapped Volume & Auto-PEEP
    const expFactor = Math.exp(-teSec / Math.max(0.01, tauSec));
    const trappedVolumeMl = Math.max(
      0.0,
      expFactor >= 0.99 ? vt * 2.5 : vt * (expFactor / (1.0 - expFactor))
    );

    const autoPeepCmH2O = trappedVolumeMl / Math.max(1, c);
    const totalPeepCmH2O = setPeep + autoPeepCmH2O;

    // 4. Peak & Plateau Airway Pressures
    const inspFlowLps = (vt / 1000.0) / Math.max(0.1, tiSec); // L/s
    const flowPressureDrop = inspFlowLps * r;
    const plateauPressure = totalPeepCmH2O + (vt / Math.max(1, c));
    const peakPressure = plateauPressure + flowPressureDrop;

    // 5. Generate Waveforms over 3 breath cycles
    const flowWave: WavePoint[] = [];
    const volumeWave: WavePoint[] = [];
    const pressureWave: WavePoint[] = [];

    const numBreaths = 3;
    const dt = 0.02; // 20ms steps
    const totalDurationSec = totalPeriodSec * numBreaths;

    let currentTrappedVol = 0.0;
    let t = 0.0;

    while (t <= totalDurationSec) {
      const cycleTime = t % totalPeriodSec;
      const isInspiration = cycleTime < tiSec;

      let flowLmin = 0.0;
      let volumeMl = 0.0;
      let pressureCmH2O = setPeep;

      if (isInspiration) {
        const tInsp = cycleTime;
        flowLmin = inspFlowLps * 60.0;
        volumeMl = currentTrappedVol + (vt * (tInsp / tiSec));
        pressureCmH2O =
          setPeep +
          (currentTrappedVol / c) +
          ((vt * (tInsp / tiSec)) / c) +
          flowPressureDrop;
      } else {
        const tExp = cycleTime - tiSec;
        const totalVolAtStartExp = currentTrappedVol + vt;
        const volExpiring = vt * (1.0 - Math.exp(-tExp / Math.max(0.01, tauSec)));
        volumeMl = Math.max(0.0, totalVolAtStartExp - volExpiring);

        // Expiratory flow exponential decay (negative values)
        const peakExpFlowLps = (totalVolAtStartExp / c) / (r / 1000.0) / 1000.0;
        flowLmin = -Math.max(-120.0, peakExpFlowLps * Math.exp(-tExp / Math.max(0.01, tauSec)) * 60.0);

        const dynamicAutoPeep = volumeMl / c;
        pressureCmH2O = setPeep + dynamicAutoPeep;

        if (cycleTime >= totalPeriodSec - dt) {
          currentTrappedVol = volumeMl;
        }
      }

      flowWave.push({ timeSec: parseFloat(t.toFixed(2)), value: parseFloat(flowLmin.toFixed(1)) });
      volumeWave.push({ timeSec: parseFloat(t.toFixed(2)), value: parseFloat(volumeMl.toFixed(0)) });
      pressureWave.push({ timeSec: parseFloat(t.toFixed(2)), value: parseFloat(pressureCmH2O.toFixed(1)) });

      t += dt;
    }

    // 6. Mathematical Derivation Steps
    const steps = [
      `1. Časová konstanta plic (τ) = Resistance (R) × Compliance (C) / 1000 = ${r} cmH₂O·s/L × ${c} mL/cmH₂O / 1000 = ${tauSec.toFixed(2)} s`,
      `2. Celková perioda dechu (T) = 60 / RR = 60 / ${rr} = ${totalPeriodSec.toFixed(2)} s`,
      `3. Inspirační čas (Ti) = ${tiSec.toFixed(2)} s | Expirační čas (Te) = ${teSec.toFixed(2)} s (Poměr I:E = 1:${params.ieRatioDenominator.toFixed(1)})`,
      `4. Zadržený expirační objem (V_trapped) = VT × [ e^(-Te/τ) / (1 - e^(-Te/τ)) ] = ${trappedVolumeMl.toFixed(0)} mL`,
      `5. Vnitřní PEEP (Auto-PEEP) = V_trapped / Compliance = ${trappedVolumeMl.toFixed(0)} mL / ${c} mL/cmH₂O = ${autoPeepCmH2O.toFixed(1)} cmH₂O`,
      `6. Celkový PEEP = PEEP_set + Auto-PEEP = ${setPeep} + ${autoPeepCmH2O.toFixed(1)} = ${totalPeepCmH2O.toFixed(1)} cmH₂O`,
      `7. P_plateau = ${plateauPressure.toFixed(1)} cmH₂O | P_peak = ${peakPressure.toFixed(1)} cmH₂O`
    ];

    // 7. Clinical Recommendations
    const recs: string[] = [];
    const isSevere = autoPeepCmH2O >= 5.0;

    if (autoPeepCmH2O < 2.0) {
      recs.push("✅ Fyziologický expirační čas: Žádný významný air trapping nebol detekován (Auto-PEEP < 2 cmH₂O).");
    } else {
      recs.push(`⚠️ Detekována dynamická hyperinflace (Auto-PEEP = ${autoPeepCmH2O.toFixed(1)} cmH₂O, Zadržený objem = ${trappedVolumeMl.toFixed(0)} mL).`);
      recs.push(`1. Snižte dechovou frekvenci (RR) z ${rr} na 8–10 dechů/min k prodloužení expiračního času Te (potřeba Te > 3–4 × τ = ${(3.5 * tauSec).toFixed(1)} s).`);
      recs.push(`2. Upravte I:E poměr na 1:3 nebo 1:4 (přemístění inspiračního času ve prospěch výdechu).`);
      recs.push(`3. Mírně snižte dechový objem (VT) na 6 mL/kg ideální hmotnosti (IBW).`);
      recs.push(`4. Nastavte externí PEEP na cca 75–80% Auto-PEEPu ${(0.75 * autoPeepCmH2O).toFixed(1)} cmH₂O ke zmenšení práce dýchání při spouštění vdechu.`);
      if (isSevere) {
        recs.push("🚨 Upozornění: Těžký Auto-PEEP ≥ 5 cmH₂O způsobuje hemodynamickou nestabilitu (pokles žilního návratu a tlaku)! V případě náhlé hypotenze odpojte pacienta od okruhu na 15–20 sekund.");
      }
    }

    return {
      ventilatorParams: params,
      timeConstantTauSec: tauSec,
      totalBreathPeriodSec: totalPeriodSec,
      inspiratoryTimeTiSec: tiSec,
      expiratoryTimeTeSec: teSec,
      trappedVolumeMl: trappedVolumeMl,
      intrinsicAutoPeepCmH2O: autoPeepCmH2O,
      totalPeepCmH2O: totalPeepCmH2O,
      peakAirwayPressureCmH2O: peakPressure,
      plateauPressureCmH2O: plateauPressure,
      flowTimeWaveform: flowWave,
      pressureTimeWaveform: pressureWave,
      volumeTimeWaveform: volumeWave,
      mathematicalDerivationSteps: steps,
      clinicalRecommendations: recs,
      isSevereAutoPeepWarning: isSevere
    };
  }
}
export const defaultVentilatorParams: VentilatorParams = {
  tidalVolumeMl: 500,
  respiratoryRateBpm: 12,
  ieRatioNumerator: 1,
  ieRatioDenominator: 2,
  setPeepCmH2O: 5,
  airwayResistanceR: 15,
  lungComplianceC: 50
};
