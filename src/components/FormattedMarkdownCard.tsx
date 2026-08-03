import React from "react";
import styles from "./FormattedMarkdownCard.module.css";

interface FormattedMarkdownCardProps {
  markdownText: string;
}

export const FormattedMarkdownCard: React.FC<FormattedMarkdownCardProps> = ({ markdownText }) => {
  if (!markdownText) return null;

  const lines = markdownText.split("\n");
  const elements: React.ReactNode[] = [];
  let codeBlockLines: string[] = [];
  let inCodeBlock = false;
  let inList = false;
  let listItems: string[] = [];

  const flushList = (key: number) => {
    if (listItems.length > 0) {
      elements.push(
        <ul key={`list-${key}`} className={styles.bulletList}>
          {listItems.map((item, idx) => (
            <li key={idx} dangerouslySetInnerHTML={{ __html: parseInlineStyles(item) }} />
          ))}
        </ul>
      );
      listItems = [];
      inList = false;
    }
  };

  lines.forEach((line, index) => {
    // Code block detection
    if (line.trim().startsWith("```")) {
      if (inCodeBlock) {
        // Close code block
        inCodeBlock = false;
        elements.push(
          <pre key={`code-${index}`} className={styles.codeBlock}>
            <code>{codeBlockLines.join("\n")}</code>
          </pre>
        );
        codeBlockLines = [];
      } else {
        // Open code block
        flushList(index);
        inCodeBlock = true;
      }
      return;
    }

    if (inCodeBlock) {
      codeBlockLines.push(line);
      return;
    }

    const trimmed = line.trim();

    // Empty lines
    if (trimmed === "") {
      flushList(index);
      return;
    }

    // Headers
    if (trimmed.startsWith("## ")) {
      flushList(index);
      elements.push(
        <h2 key={index} className={styles.h2} dangerouslySetInnerHTML={{ __html: parseInlineStyles(trimmed.substring(3)) }} />
      );
      return;
    }

    if (trimmed.startsWith("### ")) {
      flushList(index);
      elements.push(
        <h3 key={index} className={styles.h3} dangerouslySetInnerHTML={{ __html: parseInlineStyles(trimmed.substring(4)) }} />
      );
      return;
    }

    if (trimmed.startsWith("#### ")) {
      flushList(index);
      elements.push(
        <h4 key={index} className={styles.h4} dangerouslySetInnerHTML={{ __html: parseInlineStyles(trimmed.substring(5)) }} />
      );
      return;
    }

    // Alert lines (warning and caution)
    if (trimmed.startsWith("⚠️") || trimmed.startsWith("🚨") || trimmed.startsWith("❌") || trimmed.startsWith("ℹ️") || trimmed.startsWith("⛔")) {
      flushList(index);
      let alertClass = styles.infoAlert;
      if (trimmed.startsWith("⚠️") || trimmed.startsWith("🚨") || trimmed.startsWith("⛔")) {
        alertClass = styles.warningAlert;
      } else if (trimmed.startsWith("❌")) {
        alertClass = styles.dangerAlert;
      }
      elements.push(
        <div key={index} className={`${styles.alert} ${alertClass}`} dangerouslySetInnerHTML={{ __html: parseInlineStyles(trimmed) }} />
      );
      return;
    }

    // List items
    if (trimmed.startsWith("• ") || trimmed.startsWith("- ")) {
      inList = true;
      listItems.push(trimmed.substring(2));
      return;
    }

    if (/^\d+\.\s/.test(trimmed)) {
      // Ordered list items, treat as list or wrap
      inList = true;
      listItems.push(trimmed);
      return;
    }

    // Regular paragraphs
    if (inList) {
      flushList(index);
    }
    elements.push(
      <p key={index} className={styles.paragraph} dangerouslySetInnerHTML={{ __html: parseInlineStyles(trimmed) }} />
    );
  });

  // Final flush
  flushList(lines.length);

  return <div className={styles.card}>{elements}</div>;
};

// Simple inline styles helper: bold, italic, and highlighting
function parseInlineStyles(text: string): string {
  let html = text;
  // Bold **text**
  html = html.replace(/\*\*(.*?)\*\*/g, "<strong>$1</strong>");
  // Italic *text*
  html = html.replace(/\*(.*?)\*/g, "<em>$1</em>");
  // Inline code `text`
  html = html.replace(/`(.*?)`/g, "<code class='inline-code'>$1</code>");
  // Highlight links/pages
  return html;
}
