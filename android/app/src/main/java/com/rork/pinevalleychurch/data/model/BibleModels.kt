package com.rork.pinevalleychurch.data.model

import kotlinx.serialization.Serializable

/** Generic wrapper for API.Bible responses: `{ "data": ... }` */
@Serializable
data class BibleDataResponse<T>(val data: T)

@Serializable
data class BibleSummary(
    val id: String,
    val name: String,
    val abbreviation: String,
    val abbreviationLocal: String? = null,
    val description: String? = null,
    val language: BibleLanguage
) {
    val displayAbbreviation: String get() = abbreviationLocal ?: abbreviation
}

@Serializable
data class BibleLanguage(
    val id: String,
    val name: String
)

@Serializable
data class BibleBook(
    val id: String,
    val name: String,
    val abbreviation: String? = null,
    val chapters: List<BibleChapterRef>? = null
) {
    /** Chapters excluding non-numeric entries like "intro". */
    val readableChapters: List<BibleChapterRef>
        get() = (chapters ?: emptyList()).filter { it.number.toIntOrNull() != null }
}

@Serializable
data class BibleChapterRef(
    val id: String,
    val bookId: String,
    val number: String
)

@Serializable
data class BibleChapterContent(
    val id: String,
    val bibleId: String,
    val bookId: String,
    val number: String,
    val reference: String,
    val content: String,
    val copyright: String? = null
)

@Serializable
data class BibleSearchData(
    val query: String? = null,
    val total: Int? = null,
    val verses: List<BibleSearchVerse>? = null,
    val passages: List<BibleSearchPassage>? = null
)

@Serializable
data class BibleSearchVerse(
    val id: String,
    val bookId: String? = null,
    val chapterId: String? = null,
    val reference: String,
    val text: String? = null
)

@Serializable
data class BibleSearchPassage(
    val id: String,
    val bookId: String? = null,
    val chapterIds: List<String>? = null,
    val reference: String,
    val content: String? = null
)

/** A single parsed verse (or preface block) for the reading view. */
data class BibleVerseLine(
    val id: Int,
    val number: String?,
    val text: String
)

/**
 * Parses API.Bible plain-text chapter content with `[n]` verse markers
 * into individual verse lines for rendering (mirrors the iOS parser).
 */
object BibleVerseParser {
    private val marker = Regex("""\[(\d+)]""")

    fun parse(content: String): List<BibleVerseLine> {
        val matches = marker.findAll(content).toList()

        if (matches.isEmpty()) {
            val trimmed = content.trim()
            return if (trimmed.isEmpty()) emptyList()
            else listOf(BibleVerseLine(id = 0, number = null, text = trimmed))
        }

        val lines = mutableListOf<BibleVerseLine>()

        val preface = content.substring(0, matches.first().range.first).trim()
        if (preface.isNotEmpty()) {
            lines.add(BibleVerseLine(id = 0, number = null, text = preface))
        }

        matches.forEachIndexed { index, match ->
            val start = match.range.last + 1
            val end = if (index + 1 < matches.size) matches[index + 1].range.first else content.length
            val text = content.substring(start, end)
                .replace("\n", " ")
                .trim()
            val number = match.groupValues[1].toIntOrNull() ?: (index + 1)
            if (text.isNotEmpty()) {
                lines.add(BibleVerseLine(id = number, number = number.toString(), text = text))
            }
        }

        return lines
    }
}
