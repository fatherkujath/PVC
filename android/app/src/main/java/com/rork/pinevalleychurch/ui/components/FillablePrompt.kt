package com.rork.pinevalleychurch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rork.pinevalleychurch.ui.theme.ThemeController

private enum class PromptSegmentKind { Text, EditableBlank, StaticBlank }

private data class PromptSegment(val id: Int, val kind: PromptSegmentKind, val text: String)

/**
 * Splits a prompt into text and blank segments. Runs of 2+ underscores
 * ("______") become blanks; when the prompt has none, an editable blank is
 * appended at the end. The first blank is the editable answer field; any
 * extra blanks render as styled static underlines (one saved answer per
 * blank item).
 */
private fun parsePromptSegments(prompt: String): List<PromptSegment> {
    val segments = mutableListOf<PromptSegment>()
    var id = 0
    var last = 0
    var sawBlank = false
    Regex("_{2,}").findAll(prompt).forEach { match ->
        val before = prompt.substring(last, match.range.first)
        if (before.isNotEmpty()) {
            segments.add(PromptSegment(id++, PromptSegmentKind.Text, before))
        }
        segments.add(
            PromptSegment(
                id++,
                if (sawBlank) PromptSegmentKind.StaticBlank else PromptSegmentKind.EditableBlank,
                ""
            )
        )
        sawBlank = true
        last = match.range.last + 1
    }
    val tail = prompt.substring(last)
    if (tail.isNotEmpty()) segments.add(PromptSegment(id++, PromptSegmentKind.Text, tail))
    if (!sawBlank) segments.add(PromptSegment(id++, PromptSegmentKind.EditableBlank, ""))
    return segments
}

/**
 * A fill-in-the-blank prompt rendered inline: text flows around a tappable
 * blank the user types into. When revealed, the underline turns green when
 * the typed answer matches a published answer (trimmed, case-insensitive).
 * Shared by both the note detail screen and the editor.
 */
@Composable
fun FillablePrompt(
    prompt: String,
    answer: String,
    onAnswerChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isRevealed: Boolean = false,
    publishedAnswers: List<String> = emptyList(),
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge
) {
    val palette = ThemeController.palette
    val normalized = answer.trim().replace(Regex("\\s+"), " ").lowercase()
    val matched = isRevealed && normalized.isNotEmpty() &&
        publishedAnswers.any { it.trim().replace(Regex("\\s+"), " ").lowercase() == normalized }
    val underline = if (matched) palette.pineLight else palette.gold

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        parsePromptSegments(prompt).forEach { segment ->
            when (segment.kind) {
                PromptSegmentKind.Text -> Text(
                    text = segment.text,
                    style = textStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.alignByBaseline()
                )
                PromptSegmentKind.EditableBlank -> BasicTextField(
                    value = answer,
                    onValueChange = onAnswerChange,
                    singleLine = true,
                    textStyle = textStyle.copy(
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(palette.gold),
                    modifier = Modifier
                        .alignByBaseline()
                        .widthIn(min = 72.dp, max = 160.dp)
                        .drawBehind {
                            drawLine(
                                color = underline,
                                start = Offset(0f, size.height),
                                end = Offset(size.width, size.height),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                )
                PromptSegmentKind.StaticBlank -> Box(
                    modifier = Modifier
                        .align(Alignment.Bottom)
                        .padding(top = 2.dp)
                        .width(56.dp)
                        .height(1.5.dp)
                        .background(underline.copy(alpha = 0.7f))
                )
            }
        }
    }
}
