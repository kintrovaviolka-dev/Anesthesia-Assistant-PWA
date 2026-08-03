import React from "react";
import { AgentExecutionStep, AgentType, AgentTypeLabels } from "../agents/OrchestratorAgent";
import styles from "./AgentTraceBar.module.css";
import { Play, ShieldAlert, Cpu, CheckCircle } from "lucide-react";

interface AgentTraceBarProps {
  stepsTrace: AgentExecutionStep[];
}

export const AgentTraceBar: React.FC<AgentTraceBarProps> = ({ stepsTrace }) => {
  return (
    <div className={styles.container}>
      <h4 className={styles.title}>Pipeline trace agentů:</h4>
      <div className={styles.stepper}>
        {stepsTrace.map((step, idx) => {
          const info = AgentTypeLabels[step.agentType] || { name: step.agentType, label: "" };
          const isGuardrail = step.agentType === AgentType.GUARDRAIL;
          
          let icon = <Cpu size={16} />;
          if (step.agentType === AgentType.ORCHESTRATOR) {
            icon = <Play size={16} />;
          } else if (isGuardrail) {
            icon = <ShieldAlert size={16} />;
          }

          const timeString = new Date(step.timestamp).toLocaleTimeString([], {
            hour: "2-digit",
            minute: "2-digit",
            second: "2-digit"
          });

          return (
            <div key={idx} className={styles.stepCard}>
              <div className={`${styles.iconWrapper} ${isGuardrail ? styles.guardrail : styles.normal}`}>
                {icon}
              </div>
              <div className={styles.stepDetails}>
                <div className={styles.header}>
                  <span className={styles.agentName}>{info.name}</span>
                  <span className={styles.timestamp}>{timeString}</span>
                </div>
                <p className={styles.action}>{step.actionSummary}</p>
              </div>
              {idx < stepsTrace.length - 1 && <div className={styles.connector} />}
            </div>
          );
        })}
      </div>
    </div>
  );
};
