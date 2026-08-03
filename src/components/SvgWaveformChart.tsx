import React, { useState } from "react";
import { AirTrappingResult, WavePoint } from "../agents/AirTrappingSimulationAgent";
import styles from "./SvgWaveformChart.module.css";

interface SvgWaveformChartProps {
  result: AirTrappingResult;
}

export const SvgWaveformChart: React.FC<SvgWaveformChartProps> = ({ result }) => {
  const [selectedGraphIndex, setSelectedGraphIndex] = useState<number>(0); // 0: Flow, 1: Pressure, 2: Volume

  const waveformPoints =
    selectedGraphIndex === 0
      ? result.flowTimeWaveform
      : selectedGraphIndex === 1
      ? result.pressureTimeWaveform
      : result.volumeTimeWaveform;

  const graphTitle =
    selectedGraphIndex === 0
      ? "Průtok (Flow) v čase [L/min]"
      : selectedGraphIndex === 1
      ? "Tlak v dýchacích cestách (Pressure) [cmH₂O]"
      : "Dechový objem (Volume) v čase [mL]";

  const curveColor =
    selectedGraphIndex === 0
      ? "#00f2fe" // Cyan
      : selectedGraphIndex === 1
      ? "#f59e0b" // Amber
      : "#10b981"; // Teal

  // Dimensions of SVG canvas
  const svgWidth = 500;
  const svgHeight = 200;
  const padding = 15;

  const chartWidth = svgWidth - padding * 2;
  const chartHeight = svgHeight - padding * 2;

  // Calculate scales
  const values = waveformPoints.map((p) => p.value);
  const minVal = values.length > 0 ? Math.min(...values) : 0;
  const maxVal = values.length > 0 ? Math.max(...values) : 10;
  const valRange = Math.max(1.0, maxVal - minVal);

  const times = waveformPoints.map((p) => p.timeSec);
  const minTime = times.length > 0 ? Math.min(...times) : 0;
  const maxTime = times.length > 0 ? Math.max(...times) : 1;
  const timeRange = Math.max(1.0, maxTime - minTime);

  // Generate SVG path string
  let pathD = "";
  if (waveformPoints.length > 0) {
    waveformPoints.forEach((pt, idx) => {
      const x = padding + ((pt.timeSec - minTime) / timeRange) * chartWidth;
      const y = padding + chartHeight - ((pt.value - minVal) / valRange) * chartHeight;
      if (idx === 0) {
        pathD += `M ${x} ${y}`;
      } else {
        pathD += ` L ${x} ${y}`;
      }
    });
  }

  // Calculate positions of grid lines
  const gridLinesCount = 4;
  const gridLines: number[] = [];
  for (let i = 0; i <= gridLinesCount; i++) {
    gridLines.push(padding + (i * chartHeight) / gridLinesCount);
  }

  // Zero-line Y coordinate for Flow chart
  let zeroY = 0;
  const hasZeroLine = selectedGraphIndex === 0 && minVal < 0 && maxVal > 0;
  if (hasZeroLine) {
    zeroY = padding + chartHeight - ((0.0 - minVal) / valRange) * chartHeight;
  }

  // Auto-PEEP line Y coordinate for Pressure chart
  let autoPeepY = 0;
  const hasAutoPeepLine = selectedGraphIndex === 1 && result.intrinsicAutoPeepCmH2O > 0.5;
  if (hasAutoPeepLine) {
    autoPeepY =
      padding +
      chartHeight -
      ((result.totalPeepCmH2O - minVal) / valRange) * chartHeight;
  }

  return (
    <div className={styles.card}>
      <div className={styles.header}>
        <h3 className={styles.title}>{graphTitle}</h3>
      </div>

      {/* Segmented Button Selection */}
      <div className={styles.buttonRow}>
        <button
          className={`${styles.tabBtn} ${selectedGraphIndex === 0 ? styles.activeTab : ""}`}
          onClick={() => setSelectedGraphIndex(0)}
        >
          Průtok (Flow)
        </button>
        <button
          className={`${styles.tabBtn} ${selectedGraphIndex === 1 ? styles.activeTab : ""}`}
          onClick={() => setSelectedGraphIndex(1)}
        >
          Tlak (Pressure)
        </button>
        <button
          className={`${styles.tabBtn} ${selectedGraphIndex === 2 ? styles.activeTab : ""}`}
          onClick={() => setSelectedGraphIndex(2)}
        >
          Objem (Volume)
        </button>
      </div>

      {/* Responsive SVG Chart */}
      <div className={styles.chartWrapper}>
        <svg viewBox={`0 0 ${svgWidth} ${svgHeight}`} className={styles.svg}>
          {/* Background Grid Lines */}
          {gridLines.map((yVal, idx) => (
            <line
              key={idx}
              x1={padding}
              y1={yVal}
              x2={svgWidth - padding}
              y2={yVal}
              className={styles.gridLine}
            />
          ))}

          {/* Zero line for Flow */}
          {hasZeroLine && (
            <>
              <line
                x1={padding}
                y1={zeroY}
                x2={svgWidth - padding}
                y2={zeroY}
                className={styles.zeroLine}
              />
              <text x={padding + 10} y={zeroY - 6} className={styles.label}>
                0 L/min
              </text>
            </>
          )}

          {/* Auto-PEEP indicator for Pressure */}
          {hasAutoPeepLine && (
            <>
              <line
                x1={padding}
                y1={autoPeepY}
                x2={svgWidth - padding}
                y2={autoPeepY}
                className={styles.autoPeepLine}
              />
              <text x={svgWidth - padding - 180} y={autoPeepY - 6} className={styles.autoPeepLabel}>
                Auto-PEEP ({result.intrinsicAutoPeepCmH2O.toFixed(1)} cmH₂O)
              </text>
            </>
          )}

          {/* Waveform curve */}
          {pathD && (
            <path
              d={pathD}
              fill="none"
              stroke={curveColor}
              strokeWidth="2.5"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
          )}

          {/* Left Y Axis Labels */}
          <text x={padding + 5} y={padding + 12} className={styles.axisLabel}>
            {maxVal.toFixed(0)}
          </text>
          <text x={padding + 5} y={svgHeight - padding - 4} className={styles.axisLabel}>
            {minVal.toFixed(0)}
          </text>

          {/* X Axis Time Labels */}
          <text x={padding} y={svgHeight - 2} className={styles.axisLabel}>
            0.0s
          </text>
          <text x={svgWidth - padding - 30} y={svgHeight - 2} className={styles.axisLabel}>
            {maxTime.toFixed(1)}s
          </text>
        </svg>
      </div>

      {/* Summary Stats Row */}
      <div className={styles.footerStats}>
        <div className={styles.statItem}>
          <span className={styles.statLabel}>Auto-PEEP:</span>
          <span
            className={`${styles.statValue} ${
              result.isSevereAutoPeepWarning ? styles.dangerText : styles.primaryText
            }`}
          >
            {result.intrinsicAutoPeepCmH2O.toFixed(1)} cmH₂O
          </span>
        </div>
        <div className={styles.statItem}>
          <span className={styles.statLabel}>Zadržený objem:</span>
          <span className={styles.statValue}>{result.trappedVolumeMl.toFixed(0)} mL</span>
        </div>
        <div className={styles.statItem}>
          <span className={styles.statLabel}>τ (Tau):</span>
          <span className={styles.statValue}>{result.timeConstantTauSec.toFixed(2)} s</span>
        </div>
      </div>
    </div>
  );
};
