package com.rork.pinevalleychurch.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Row of the church-managed `leadership_members` table. */
@Serializable
data class SupabaseLeadershipMember(
    val id: String,
    val name: String,
    val role: String? = null,
    val bio: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    val section: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
    @SerialName("sort_order") val sortOrder: Int? = null
)

/** Row of the church-managed `missionaries` table. */
@Serializable
data class SupabaseMissionary(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
    @SerialName("sort_order") val sortOrder: Int? = null
)

@Serializable
data class SupabaseEvent(
    val id: String,
    val title: String,
    val description: String? = null,
    @SerialName("event_date") val eventDate: String? = null,
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("end_time") val endTime: String? = null,
    val location: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("external_link") val externalLink: String? = null,
    @SerialName("is_published") val isPublished: Boolean? = null,
    val category: String? = null,
    @SerialName("button_text") val buttonText: String? = null,
    @SerialName("sort_order") val sortOrder: Int? = null
)

@Serializable
data class SupabaseSermon(
    val id: String,
    val title: String,
    val speaker: String? = null,
    @SerialName("sermon_date") val sermonDate: String? = null,
    val series: String? = null,
    val description: String? = null,
    @SerialName("video_url") val videoUrl: String? = null,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("is_published") val isPublished: Boolean? = null
)

// MARK: Planning Center Online (Groups)

@Serializable
data class PCOGroupsResponse(
    val data: List<PCOGroupData> = emptyList()
)

@Serializable
data class PCOGroupData(
    val id: String,
    val attributes: PCOGroupAttributes
)

@Serializable
data class PCOGroupAttributes(
    val name: String = "Untitled Group",
    val description: String? = null,
    val schedule: String? = null,
    @SerialName("location_type_preference") val locationTypePreference: String? = null,
    @SerialName("contact_email") val contactEmail: String? = null,
    @SerialName("memberships_count") val membershipsCount: Int? = null,
    @SerialName("archived_at") val archivedAt: String? = null,
    @SerialName("header_image") val headerImage: PCOGroupImage? = null,
    @SerialName("public_church_center_web_url") val publicChurchCenterWebUrl: String? = null
)

@Serializable
data class PCOGroupImage(
    val thumbnail: String? = null,
    val medium: String? = null,
    val original: String? = null
)
