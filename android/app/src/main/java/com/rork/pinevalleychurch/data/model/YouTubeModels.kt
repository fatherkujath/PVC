package com.rork.pinevalleychurch.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class YouTubeChannelsResponse(
    val items: List<YouTubeChannelItem>? = null
)

@Serializable
data class YouTubeChannelItem(
    val contentDetails: YouTubeChannelContentDetails? = null
)

@Serializable
data class YouTubeChannelContentDetails(
    val relatedPlaylists: YouTubeRelatedPlaylists? = null
)

@Serializable
data class YouTubeRelatedPlaylists(
    val uploads: String? = null
)

@Serializable
data class YouTubePlaylistItemsResponse(
    val items: List<YouTubePlaylistItem>? = null
)

@Serializable
data class YouTubePlaylistItem(
    val snippet: YouTubePlaylistItemSnippet? = null
)

@Serializable
data class YouTubePlaylistItemSnippet(
    val publishedAt: String? = null,
    val title: String? = null,
    val description: String? = null,
    val channelTitle: String? = null,
    val thumbnails: YouTubeThumbnails? = null,
    val resourceId: YouTubeResourceId? = null
)

@Serializable
data class YouTubeThumbnails(
    val high: YouTubeThumbnail? = null,
    val medium: YouTubeThumbnail? = null,
    @SerialName("default") val defaultThumb: YouTubeThumbnail? = null
)

@Serializable
data class YouTubeThumbnail(
    val url: String? = null,
    val width: Int? = null,
    val height: Int? = null
)

@Serializable
data class YouTubeResourceId(
    val videoId: String? = null
)

@Serializable
data class YouTubeSearchResponse(
    val items: List<YouTubeSearchItem>? = null
)

@Serializable
data class YouTubeSearchItem(
    val id: YouTubeSearchItemId? = null,
    val snippet: YouTubeSearchSnippet? = null
)

@Serializable
data class YouTubeSearchItemId(
    val kind: String? = null,
    val videoId: String? = null
)

@Serializable
data class YouTubeSearchSnippet(
    val publishedAt: String? = null,
    val title: String? = null,
    val description: String? = null,
    val channelTitle: String? = null,
    val thumbnails: YouTubeThumbnails? = null,
    val liveBroadcastContent: String? = null
)

@Serializable
data class LiveCacheEntry(
    val checkedAt: Long,
    val video: CachedVideo? = null
)

@Serializable
data class YouTubeVideosResponse(
    val items: List<YouTubeVideoDetailsItem>? = null
)

@Serializable
data class YouTubeVideoDetailsItem(
    val id: String? = null,
    val liveStreamingDetails: YouTubeLiveStreamingDetails? = null
)

@Serializable
data class YouTubeLiveStreamingDetails(
    val actualStartTime: String? = null,
    val actualEndTime: String? = null,
    val scheduledStartTime: String? = null
)

@Serializable
data class CachedVideo(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailURL: String,
    val publishedAt: Long,
    val channelTitle: String,
    val isLive: Boolean
) {
    fun toVideo(): YouTubeVideo = YouTubeVideo(
        id = id,
        title = title,
        description = description,
        thumbnailURL = thumbnailURL,
        publishedAt = publishedAt,
        channelTitle = channelTitle,
        isLive = isLive
    )

    companion object {
        fun from(video: YouTubeVideo): CachedVideo = CachedVideo(
            id = video.id,
            title = video.title,
            description = video.description,
            thumbnailURL = video.thumbnailURL,
            publishedAt = video.publishedAt,
            channelTitle = video.channelTitle,
            isLive = video.isLive
        )
    }
}
