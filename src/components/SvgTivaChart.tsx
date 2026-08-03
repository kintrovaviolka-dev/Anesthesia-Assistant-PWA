import React from "react";
import { TivaResult } from "../agents/TivaTciAgent";
import styles from "./SvgTivaChart.module.css";

interface SvgTivaChartProps {
  tivaResult: TivaResult;
}

export const SvgTivaChart: React.FC<SvgTivaChartProps> = ({ tivaResult }) => {
  const cpPoints = tivaResult.plasmaConcPoints;
  const cePoints = tivaResult.effectSiteConcPoints;

  if (cpPoints.length === 0) return null;

  const isPropofol = tivaResult.params.drugName.toLowerCase().includes("propofol");
  const unitText = isPropofol ? "µg/ml" : "ng/ml";

  // Dimensions
  const svgWidth = 500;
  const svgHeight = 200;
  const padding = 15;

  const chartWidth = svgWidth - padding * 2;
  const chartHeight = svgHeight - padding * 2;

  // Scales
  const maxConc = Math.max(1.0, Math.max(...cpPoints.map((p) => p.value)) * 1.2);
  const maxTime = cpPoints[cpPoints.length - 1].timeSec;

  // Draw Cp Path (Plasma)
  let cpPathD = "";
  cpPoints.forEach((pt, idx) => {
    const x = padding + (pt.timeSec / maxTime) * chartWidth;
    const y = padding + chartHeight - (pt.value / maxConc) * chartHeight;
    if (idx === 0) {
      cpPathD += `M ${x} ${y}`;
    } else {
      cpPathD += ` L ${x} ${y}`;
    }
  });

  // Draw Ce Path (Effect Site)
  let cePathD = "";
  cePoints.forEach((pt, idx) => {
    const x = padding + (pt.timeSec / maxTime) * chartWidth;
    const y = padding + chartHeight - (pt.value / maxConc) * chartHeight;
    if (idx === 0) {
      cePathD += `M ${x} ${y}`;
    } else {
      cePathD += ` L ${x} ${y}`;
    }
  });

  // Draw Target line
  const targetVal = tivaResult.params.targetConcentration;
  const targetY = padding + chartHeight - (targetVal / maxConc) * chartHeight;

  // Grid
  const gridLines = [0, 1, 2, 3, 4];

  return (
    <div className={styles.card}>
      <h3 className={styles.title}>TIVA/TCI Koncentrační křivky (Cp vs Ce)</h3>
      
      <div className={styles.chartWrapper}>
        <svg viewBox={`0 0 ${svgWidth} ${svgHeight}`} className={styles.svg}>
          {/* Grid lines */}
          {gridLines.map((gl) => {
            const yVal = padding + (gl * chartHeight) / 4;
            return (
              <line
                key={gl}
                x1={padding}
                y1={yVal}
                x2={svgWidth - padding}
                y2={yVal}
                className={styles.gridLine}
              />
            );
          })}

          {/* Target line */}
          <line
            x1={padding}
            y1={targetY}
            x2={svgWidth - padding}
            y2={targetY}
            className={styles.targetLine}
          />
          <text x={padding + 10} y={targetY - 5} className={styles.targetLabel}>
            Cílová Ce = {targetVal} {unitText}
          </text>

          {/* Cp Curve */}
          {cpPathD && (
            <path
              d={cpPathD}
              fill="none"
              stroke="#00f2fe" // Cyan
              strokeWidth="2.5"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
          )}

          {/* Ce Curve */}
          {cePathD && (
            <path
              d={cePathD}
              fill="none"
              stroke="#10b981" // Teal
              strokeWidth="2.5"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
          )}

          {/* Y Axis labels */}
          <text x={padding + 4} y={padding + 12} className={styles.axisLabel}>
            {maxConc.toFixed(1)}
          </text>
          <text x={padding + 4} y={svgHeight - padding - 4} className={styles.axisLabel}>
            0.0
          </text>

          {/* X Axis labels */}
          <text x={padding} y={svgHeight - 2} className={styles.axisLabel}>
            0 min
          </text>
          <text x={svgWidth - padding - 35} y={svgHeight - 2} className={styles.axisLabel}>
            {maxTime.toFixed(0)} min
          </text>
        </svg>
      </div>

      {/* Legend Row */}
      <div className={styles.legendRow}>
        <span className={styles.cpLegend}>━ Cp (Plazma)</span>
        <span className={styles.ceLegend}>━ Ce (Efektové místo)</span>
        <span className={styles.targetLegend}>--- Cílová hodnota</span>
      </div>
    </div>
  );
};
