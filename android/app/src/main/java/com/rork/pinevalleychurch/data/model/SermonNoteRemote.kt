package com.rork.pinevalleychurch.data.model

import com.rork.pinevalleychurch.data.Dates
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/**
 * A published row from the church-managed `sermon_notes` Supabase table.
 *
 * The jsonb columns vary in shape between rows, so `fill_in_blanks` and
 * `parsed_v2` are decoded as raw JSON and extracted tolerantly: scriptures
 * may arrive as objects (`{ reference, passage_text }` or `{ reference, text }`)
 * or as plain reference strings, and blanks may use `text`/`prompt` and
 * `answer`/`answers` naming. `parsed_v2.scriptures` entries carry
 * `afterBlankIndex` (which blank a verse belongs to) and `isMainScripture`;
 * entries with a null `afterBlankIndex` are main scriptures.
 */
@Serializable
data class SermonNoteRow(
    val id: String,
    val title: String? = null,
    val speaker: String? = null,
    val date: String? = null,
    val series: String? = null,
    @SerialName("main_scripture") val mainScripture: String? = null,
    @SerialName("fill_in_blanks") val fillInBlanks: JsonElement? = null,
    @SerialName("parsed_v2") val parsedV2: JsonElement? = null,
    @SerialName("youtube_video_id") val youtubeVideoId: String? = null,
    @SerialName("is_published") val isPublished: Boolean? = null
)

/** One `parsed_v2.scriptures` entry (or a synthesized fallback row). */
data class ParsedScriptureView(
    val reference: String,
    val passageText: String?,
    val translation: String?,
    val isMainScripture: Boolean?,
    val afterBlankIndex: Int?
)

/** A scripture attached to a blank (object or plain reference string). */
data class BlankScriptureView(
    val reference: String,
    val passageText: String?
)

/** A blank plus every scripture that should render beneath it. */
data class RenderedBlank(
    val index: Int,
    val prompt: String,
    val answers: List<String>,
    val scriptures: List<BlankScriptureView>
) {
    val id: Int get() = index

    /**
     * Non-empty published answers, trimmed. A single string that packs
     * several answers together ("word one, word two") is split on commas so
     * each one reveals as its own line; already-listed answers pass through.
     */
    val filledAnswers: List<String>
        get() = answers.flatMap { it.split(',') }.map { it.trim() }.filter { it.isNotEmpty() }
}

// MARK: - Tolerant JSON extraction

private fun JsonElement?.asStringOrNull(): String? =
    (this as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }

private fun JsonObject.stringField(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { this[it].asStringOrNull() }

private fun JsonObject.intField(key: String): Int? =
    (this[key] as? JsonPrimitive)?.intOrNull

private fun JsonObject.boolField(key: String): Boolean? =
    (this[key] as? JsonPrimitive)?.booleanOrNull

private fun SermonNoteRow.parsedScriptures(): List<ParsedScriptureView> {
    val array = (parsedV2 as? JsonObject)?.get("scriptures") as? JsonArray ?: return emptyList()
    return array.mapNotNull { element ->
        val obj = element as? JsonObject ?: return@mapNotNull null
        ParsedScriptureView(
            reference = obj.stringField("reference").orEmpty(),
            passageText = obj.stringField("passage_text", "text"),
            translation = obj.stringField("translation"),
            isMainScripture = obj.boolField("isMainScripture"),
            afterBlankIndex = obj.intField("afterBlankIndex")
        )
    }
}

private fun JsonElement?.asBlankItems(): List<Triple<String, List<String>, List<BlankScriptureView>>> {
    val array = this as? JsonArray ?: return emptyList()
    return array.mapNotNull { element ->
        val obj = element as? JsonObject ?: return@mapNotNull null
        val prompt = obj.stringField("prompt", "text").orEmpty()
        val answers: List<String> = when (val raw = obj["answers"] ?: obj["answer"]) {
            is JsonArray -> raw.mapNotNull { it.asStringOrNull() }
            is JsonPrimitive -> listOfNotNull(raw.asStringOrNull())
            else -> emptyList()
        }
        val scriptures = (obj["scriptures"] as? JsonArray).orEmpty().mapNotNull { script ->
            when (script) {
                is JsonPrimitive -> script.asStringOrNull()
                    ?.let { BlankScriptureView(reference = it, passageText = null) }
                is JsonObject -> BlankScriptureView(
                    reference = script.stringField("reference").orEmpty(),
                    passageText = script.stringField("passage_text", "text")
                )
                else -> null
            }
        }.filter { it.reference.isNotBlank() }
        Triple(prompt, answers, scriptures)
    }
}

// MARK: - Rendering helpers

/**
 * Main Scripture section content: parsed entries flagged as main (or not
 * attached to a blank). Falls back to the joined `main_scripture` string
 * when parsed_v2 is missing or empty.
 */
fun SermonNoteRow.mainScriptures(): List<ParsedScriptureView> {
    val parsed = parsedScriptures()
    if (parsed.isNotEmpty()) {
        val main = parsed.filter { it.isMainScripture == true || it.afterBlankIndex == null }
        if (main.isNotEmpty()) return main
    }
    val raw = mainScripture?.trim()
    if (raw.isNullOrEmpty()) return emptyList()
    return listOf(
        ParsedScriptureView(
            reference = raw,
            passageText = null,
            translation = null,
            isMainScripture = true,
            afterBlankIndex = null
        )
    )
}

/** Compact joined references for cards, e.g. "Psalm 77:13-14 · Mark 5:21-29". */
fun SermonNoteRow.scriptureSummary(): String =
    mainScriptures().map { it.reference }.filter { it.isNotBlank() }.joinToString(" · ")

fun SermonNoteRow.formattedDate(): String =
    Dates.parseIso(date)?.let { Dates.format(it, "MMMM d, yyyy") }.orEmpty()

/** "August 2026" grouping key for the browse list. */
fun SermonNoteRow.monthKey(): String =
    Dates.parseIso(date)?.let { Dates.format(it, "MMMM yyyy") }.orEmpty()

/** Blanks to render, each merged with its scriptures. */
fun SermonNoteRow.renderedBlanks(): List<RenderedBlank> {
    val top = fillInBlanks.asBlankItems()
    val blanks = if (top.isNotEmpty()) {
        top
    } else {
        (parsedV2 as? JsonObject)?.get("fill_in_blanks").asBlankItems()
    }
    if (blanks.isEmpty()) return emptyList()

    val parsed = parsedScriptures()
    return blanks.mapIndexed { index, (prompt, answers, scriptures) ->
        val attached = scriptures.toMutableList()
        for (entry in parsed) {
            if (entry.afterBlankIndex == index && attached.none { it.reference == entry.reference }) {
                attached.add(BlankScriptureView(entry.reference, entry.passageText))
            }
        }
        RenderedBlank(index = index, prompt = prompt, answers = answers, scriptures = attached)
    }
}

fun SermonNoteRow.hasBlanks(): Boolean = renderedBlanks().isNotEmpty()

fun SermonNoteRow.displayTitle(): String = title?.takeIf { it.isNotBlank() } ?: "Untitled Sermon"

fun SermonNoteRow.displaySpeaker(): String = speaker?.trim().orEmpty()

fun SermonNoteRow.displaySeries(): String = series?.trim().orEmpty()

fun SermonNoteRow.linkedVideoId(): String? = youtubeVideoId?.trim()?.takeIf { it.isNotEmpty() }
