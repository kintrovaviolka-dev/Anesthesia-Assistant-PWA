package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MedicalDarkSurface

@Composable
fun FormattedMarkdownCard(
    markdownText: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalDarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            val lines = markdownText.split("\n")
            var inCodeBlock = false
            val codeBlockBuffer = StringBuilder()

            lines.forEach { rawLine ->
                val line = rawLine.trimEnd()
                when {
                    line.startsWith("```") -> {
                        if (inCodeBlock) {
                            Text(
                                text = codeBlockBuffer.toString().trimEnd(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = Color(0xFF00E5FF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0B1220), shape = RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            codeBlockBuffer.clear()
                            inCodeBlock = false
                        } else {
                            inCodeBlock = true
                        }
                    }
                    inCodeBlock -> {
                        codeBlockBuffer.append(line).append("\n")
                    }
                    line.startsWith("|") && line.contains("---") -> {
                        // Skip raw table divider lines
                    }
                    line.startsWith("## ") -> {
                        Text(
                            text = parseMarkdownToAnnotatedString(line.removePrefix("## ")),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                        )
                    }
                    line.startsWith("### ") -> {
                        Text(
                            text = parseMarkdownToAnnotatedString(line.removePrefix("### ")),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                    line.startsWith("#### ") -> {
                        Text(
                            text = parseMarkdownToAnnotatedString(line.removePrefix("#### ")),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                    line.startsWith("• ") || line.startsWith("- ") -> {
                        Text(
                            text = parseMarkdownToAnnotatedString(line),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 2.dp, horizontal = 4.dp)
                        )
                    }
                    line.startsWith("⚠️") || line.startsWith("🚨") || line.startsWith("ℹ️") || line.startsWith("❌") -> {
                        Text(
                            text = parseMarkdownToAnnotatedString(line),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (line.contains("🚨") || line.contains("❌")) Color(0xFFEF4444) else Color(0xFFF59E0B),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (line.contains("🚨") || line.contains("❌")) Color(0x28EF4444) else Color(0x1FFEFA26), shape = RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    line.isBlank() -> {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    else -> {
                        Text(
                            text = parseMarkdownToAnnotatedString(line),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Parses markdown inline tags (**bold**, *italic*, `code`) into an AnnotatedString
 * so raw asterisks are removed and replaced with actual typography styles.
 */
fun parseMarkdownToAnnotatedString(text: String): AnnotatedString {
    return buildAnnotatedString {
        var index = 0
        val length = text.length

        while (index < length) {
            val nextBold = text.indexOf("**", index)
            val nextCode = text.indexOf("`", index)
            val nextItalic = if (nextBold != index) text.indexOf("*", index) else -1

            val candidates = listOf(nextBold, nextCode, nextItalic).filter { it >= 0 }
            if (candidates.isEmpty()) {
                append(text.substring(index))
                break
            }

            val minPos = candidates.minOrNull()!!
            if (minPos > index) {
                append(text.substring(index, minPos))
                index = minPos
            }

            if (minPos == nextBold && index + 2 <= length) {
                val endBold = text.indexOf("**", index + 2)
                if (endBold > index + 2) {
                    val boldText = text.substring(index + 2, endBold)
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(boldText)
                    }
                    index = endBold + 2
                } else {
                    append("**")
                    index += 2
                }
            } else if (minPos == nextCode && index + 1 <= length) {
                val endCode = text.indexOf("`", index + 1)
                if (endCode > index + 1) {
                    val codeText = text.substring(index + 1, endCode)
                    withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0x3300E5FF))) {
                        append(codeText)
                    }
                    index = endCode + 1
                } else {
                    append("`")
                    index += 1
                }
            } else if (minPos == nextItalic && index + 1 <= length) {
                val endItalic = text.indexOf("*", index + 1)
                if (endItalic > index + 1) {
                    val italicText = text.substring(index + 1, endItalic)
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(italicText)
                    }
                    index = endItalic + 1
                } else {
                    append("*")
                    index += 1
                }
            } else {
                append(text[index].toString())
                index++
            }
        }
    }
}
