package com.rork.pinevalleychurch.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/**
 * Renders the small subset of inline HTML the CMS produces (`<strong>`, `<b>`,
 * `<em>`, `<i>`, `<br>`, `<p>`) as an [AnnotatedString]. Unknown tags are dropped
 * rather than shown as literal text.
 */
fun inlineHtmlToAnnotatedString(html: String): AnnotatedString {
    var boldDepth = 0
    var italicDepth = 0
    val buffer = StringBuilder()

    return buildAnnotatedString {
        fun flush() {
            if (buffer.isEmpty()) return
            val text = decodeEntities(buffer.toString())
            buffer.setLength(0)
            val style = SpanStyle(
                fontWeight = if (boldDepth > 0) FontWeight.SemiBold else null,
                fontStyle = if (italicDepth > 0) FontStyle.Italic else null
            )
            withStyle(style) { append(text) }
        }

        var index = 0
        while (index < html.length) {
            val character = html[index]
            val closing = if (character == '<') html.indexOf('>', index) else -1
            if (character != '<' || closing == -1) {
                buffer.append(character)
                index++
                continue
            }

            val rawTag = html.substring(index + 1, closing).trim().lowercase()
            val tag = rawTag.removeSuffix("/").trim()
            val name = tag.substringBefore(' ')

            flush()

            when (name) {
                "strong", "b" -> boldDepth++
                "/strong", "/b" -> boldDepth = maxOf(0, boldDepth - 1)
                "em", "i" -> italicDepth++
                "/em", "/i" -> italicDepth = maxOf(0, italicDepth - 1)
                "br" -> buffer.append('\n')
                "/p" -> buffer.append("\n\n")
            }

            index = closing + 1
        }
        flush()
    }.let { annotated ->
        val trimmedLength = annotated.text.trimEnd().length
        if (trimmedLength == annotated.text.length) annotated else annotated.subSequence(0, trimmedLength)
    }
}

private val entities = listOf(
    "&nbsp;" to "\u00A0",
    "&rsquo;" to "'",
    "&lsquo;" to "'",
    "&ldquo;" to "\u201C",
    "&rdquo;" to "\u201D",
    "&mdash;" to "—",
    "&ndash;" to "–",
    "&hellip;" to "…",
    "&#39;" to "'",
    "&quot;" to "\"",
    "&lt;" to "<",
    "&gt;" to ">",
    "&amp;" to "&"
)

private fun decodeEntities(text: String): String {
    var output = text
    entities.forEach { (entity, replacement) -> output = output.replace(entity, replacement) }
    return output
}
