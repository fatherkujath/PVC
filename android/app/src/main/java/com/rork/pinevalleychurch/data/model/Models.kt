package com.rork.pinevalleychurch.data.model

import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable
import java.util.UUID

data class ChurchEvent(
    val id: String,
    val title: String,
    val description: String,
    val date: Long,
    val endDate: Long?,
    val location: String,
    val imageURL: String,
    val category: EventCategory,
    val registrationURL: String?,
    val buttonText: String?
)

enum class EventCategory(val display: String) {
    WORSHIP("Worship"),
    SERVICE("Service"),
    FELLOWSHIP("Fellowship"),
    MEN("Men"),
    WOMEN("Women"),
    YOUTH("Youth"),
    CHILDREN("Children"),
    FAMILY("Family"),
    MISSIONS("Missions"),
    COMMUNITY("Community"),
    SPECIAL("Special");

    companion object {
        fun from(raw: String?): EventCategory {
            val value = raw?.lowercase()?.trim().orEmpty()
            if (value.isEmpty()) return COMMUNITY
            return when (value) {
                "worship" -> WORSHIP
                "service" -> SERVICE
                "fellowship" -> FELLOWSHIP
                "men", "mens", "men's" -> MEN
                "women", "womens", "women's", "ladies" -> WOMEN
                "youth", "teens", "students" -> YOUTH
                "children", "kids", "childrens", "children's" -> CHILDREN
                "family", "families" -> FAMILY
                "missions", "mission", "outreach" -> MISSIONS
                "special", "event" -> SPECIAL
                else -> COMMUNITY
            }
        }
    }
}

data class YouTubeVideo(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailURL: String,
    val publishedAt: Long,
    val channelTitle: String,
    val isLive: Boolean
) {
    val youtubeURL: String get() = "https://www.youtube.com/watch?v=$id"
}

data class YouTubeSermonSeries(
    val id: String,
    val name: String,
    val videos: List<YouTubeVideo>,
    val thumbnailURL: String
)

data class StaffMember(
    val id: String,
    val name: String,
    val role: String,
    val bio: String,
    val email: String?,
    val section: String
)

data class Missionary(
    val id: String,
    val name: String,
    val description: String
)

data class Ministry(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val description: String,
    val contactInfo: String?
)

data class PrayerRequest(
    val id: String,
    val authorName: String,
    val content: String,
    val date: Long,
    val prayerCount: Int,
    val isAnonymous: Boolean
)

data class ServeTeam(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val description: String,
    val spotsNeeded: Int
)

/**
 * A scripture passage attached to a sermon note (mirrors the `scriptures`
 * jsonb column on the `sermon_notes` table: { reference, translation, text }).
 */
@Serializable
data class ScripturePassage(
    val id: String = UUID.randomUUID().toString(),
    val reference: String = "",
    val translation: String = "",
    val text: String = ""
) {
    /** "James 3:1-6 (NIV)" — reference with the translation appended. */
    val displayReference: String
        get() = when {
            reference.isEmpty() -> ""
            translation.isEmpty() -> reference
            else -> "$reference ($translation)"
        }
}

@Serializable
data class FillInBlank(
    val id: String = UUID.randomUUID().toString(),
    val prompt: String = "",
    /** Scripture reference this blank belongs to (mirrors `verseRef`). */
    val verseRef: String = "",
    /** The user's typed answer — local only, never synced. */
    val answer: String = ""
)

@Serializable
data class SermonNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val speaker: String = "",
    val date: Long = System.currentTimeMillis(),
    val scriptures: List<ScripturePassage> = emptyList(),
    /** Legacy single-string scripture — kept only to migrate old saved notes. */
    val mainScripture: String = "",
    val blanks: List<FillInBlank> = emptyList(),
    val keyPoints: String = "",
    val personalNotes: String = "",
    val prayerResponse: String = "",
    val lastEdited: Long = System.currentTimeMillis(),
    val isCurrentWeek: Boolean = false,
    val isRemoteTemplate: Boolean = false,
    /**
     * YouTube video this note is linked to (matches `youtube_video_id`
     * on the `sermon_notes` table). Notes are scoped per sermon video.
     */
    val youtubeVideoId: String? = null
) {
    /**
     * Joined display references for compact rows/cards,
     * e.g. "James 3:1-6 (NIV) · Proverbs 18:21 (NKJV)".
     */
    val scriptureSummary: String
        get() = scriptures
            .map { it.displayReference }
            .filter { it.isNotEmpty() }
            .joinToString(" · ")
}
