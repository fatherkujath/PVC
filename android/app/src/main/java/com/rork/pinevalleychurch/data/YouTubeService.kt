package com.rork.pinevalleychurch.data

import android.content.Context
import com.rork.pinevalleychurch.data.model.CachedVideo
import com.rork.pinevalleychurch.data.model.LiveCacheEntry
import com.rork.pinevalleychurch.data.model.YouTubeChannelsResponse
import com.rork.pinevalleychurch.data.model.YouTubePlaylistItem
import com.rork.pinevalleychurch.data.model.YouTubePlaylistItemsResponse
import com.rork.pinevalleychurch.data.model.YouTubeSearchItem
import com.rork.pinevalleychurch.data.model.YouTubeSearchResponse
import com.rork.pinevalleychurch.data.model.YouTubeVideo
import com.rork.pinevalleychurch.data.model.YouTubeVideosResponse
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.http.isSuccess
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.decodeFromString

class YouTubeException(message: String) : Exception(message)

/**
 * Fetches sermon videos from the channel uploads playlist, with a 6-hour
 * SharedPreferences cache (mirrors the iOS YouTubeService caching policy).
 */
class YouTubeService(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("pvc_prefs", Context.MODE_PRIVATE)

    private val baseURL = "https://www.googleapis.com/youtube/v3"
    private val cacheKey = "youtube_videos_cache_v1"
    private val cacheDateKey = "youtube_videos_cache_date_v1"
    private val uploadsPlaylistKey = "youtube_uploads_playlist_id_v1"
    private val liveCacheKey = "youtube_live_cache_v1"
    private val cacheTtlMillis = 1000L * 60 * 60 * 6
    private val liveCacheTtlMillis = 1000L * 60 * 5

    private val apiKey: String get() = Env.youtubeApiKey
    private val channelId: String get() = Env.youtubeChannelId

    suspend fun fetchRecentVideos(maxResults: Int = 50, forceRefresh: Boolean = false): List<YouTubeVideo> {
        if (apiKey.isEmpty() || channelId.isEmpty()) {
            throw YouTubeException("YouTube API key or Channel ID is not configured.")
        }

        if (!forceRefresh && isCacheFresh()) {
            loadCachedVideos()?.let { return it }
        }

        return try {
            val playlistId = fetchUploadsPlaylistId()
            val videos = applyStreamDates(fetchVideosFromPlaylist(playlistId, maxResults))
            saveCachedVideos(videos)
            videos
        } catch (error: Exception) {
            val cached = loadCachedVideos()
            if (!cached.isNullOrEmpty()) cached else throw error
        }
    }

    /**
     * Checks the channel for an active live broadcast via the YouTube Data
     * API (`search.list` with `eventType=live`, 100 quota units/call). The
     * result — including "not live" — is cached for 5 minutes so foreground
     * refreshes don't burn through the daily quota. Returns null when the
     * channel is not currently live.
     */
    suspend fun fetchLiveStream(): YouTubeVideo? {
        if (apiKey.isEmpty() || channelId.isEmpty()) {
            throw YouTubeException("YouTube API key or Channel ID is not configured.")
        }

        loadCachedLiveStream()?.let { return it }

        val url = URLBuilder("$baseURL/search").apply {
            parameters.append("part", "snippet")
            parameters.append("channelId", channelId)
            parameters.append("eventType", "live")
            parameters.append("type", "video")
            parameters.append("maxResults", "1")
            parameters.append("key", apiKey)
        }.build()

        val response = Http.client.get(url)
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            if (response.status.value == 403 && body.contains("quotaExceeded")) {
                throw YouTubeException("YouTube daily quota exceeded. Showing cached videos.")
            }
            throw YouTubeException("YouTube API error (${response.status.value})")
        }

        val decoded = Http.json.decodeFromString<YouTubeSearchResponse>(body)
        val video = decoded.items?.firstOrNull()?.let { mapSearchItem(it) }
        saveCachedLiveStream(video)
        return video
    }

    private fun mapSearchItem(item: YouTubeSearchItem): YouTubeVideo? {
        val snippet = item.snippet ?: return null
        val videoId = item.id?.videoId?.takeIf { it.isNotEmpty() } ?: return null
        val thumbnail = snippet.thumbnails?.high?.url
            ?: snippet.thumbnails?.medium?.url
            ?: snippet.thumbnails?.defaultThumb?.url
            ?: ""
        return YouTubeVideo(
            id = videoId,
            title = snippet.title.orEmpty(),
            description = snippet.description.orEmpty(),
            thumbnailURL = thumbnail,
            publishedAt = Dates.parseIso(snippet.publishedAt) ?: System.currentTimeMillis(),
            channelTitle = snippet.channelTitle.orEmpty(),
            isLive = true
        )
    }

    private suspend fun fetchUploadsPlaylistId(): String {
        prefs.getString(uploadsPlaylistKey, null)?.takeIf { it.isNotEmpty() }?.let { return it }

        val url = URLBuilder("$baseURL/channels").apply {
            parameters.append("part", "contentDetails")
            parameters.append("id", channelId)
            parameters.append("key", apiKey)
        }.build()

        val response = Http.client.get(url)
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            if (response.status.value == 403 && body.contains("quotaExceeded")) {
                throw YouTubeException("YouTube daily quota exceeded. Showing cached videos.")
            }
            throw YouTubeException("YouTube API error (${response.status.value})")
        }

        val decoded = Http.json.decodeFromString<YouTubeChannelsResponse>(body)
        val uploads = decoded.items?.firstOrNull()?.contentDetails?.relatedPlaylists?.uploads
        if (uploads.isNullOrEmpty()) throw YouTubeException("No data returned from YouTube API.")
        prefs.edit().putString(uploadsPlaylistKey, uploads).apply()
        return uploads
    }

    private suspend fun fetchVideosFromPlaylist(playlistId: String, maxResults: Int): List<YouTubeVideo> {
        val url = URLBuilder("$baseURL/playlistItems").apply {
            parameters.append("part", "snippet")
            parameters.append("playlistId", playlistId)
            parameters.append("maxResults", "${minOf(maxResults, 50)}")
            parameters.append("key", apiKey)
        }.build()

        val response = Http.client.get(url)
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            if (response.status.value == 403 && body.contains("quotaExceeded")) {
                throw YouTubeException("YouTube daily quota exceeded. Showing cached videos.")
            }
            throw YouTubeException("YouTube API error (${response.status.value})")
        }

        val decoded = Http.json.decodeFromString<YouTubePlaylistItemsResponse>(body)
        return decoded.items.orEmpty().mapNotNull { mapPlaylistItem(it) }
    }

    /**
     * Corrects each video's date to the stream's `actualStartTime` (from
     * `videos?part=liveStreamingDetails`) when available — the upload's
     * `publishedAt` can lag behind the actual stream date. Failures are
     * non-fatal: the original dates are kept.
     */
    private suspend fun applyStreamDates(videos: List<YouTubeVideo>): List<YouTubeVideo> {
        if (videos.isEmpty()) return videos
        return try {
            val url = URLBuilder("$baseURL/videos").apply {
                parameters.append("part", "liveStreamingDetails")
                parameters.append("id", videos.joinToString(",") { it.id })
                parameters.append("key", apiKey)
            }.build()

            val response = Http.client.get(url)
            if (!response.status.isSuccess()) return videos

            val decoded = Http.json.decodeFromString<YouTubeVideosResponse>(response.bodyAsText())
            val startDates = decoded.items.orEmpty().mapNotNull { item ->
                val id = item.id ?: return@mapNotNull null
                val start = Dates.parseIso(item.liveStreamingDetails?.actualStartTime) ?: return@mapNotNull null
                id to start
            }.toMap()
            if (startDates.isEmpty()) return videos

            videos
                .map { video -> startDates[video.id]?.let { video.copy(publishedAt = it) } ?: video }
                .sortedByDescending { it.publishedAt }
        } catch (error: Exception) {
            videos
        }
    }

    private fun mapPlaylistItem(item: YouTubePlaylistItem): YouTubeVideo? {
        val snippet = item.snippet ?: return null
        val videoId = snippet.resourceId?.videoId ?: return null

        val published = Dates.parseIso(snippet.publishedAt) ?: System.currentTimeMillis()
        val thumbnail = snippet.thumbnails?.high?.url
            ?: snippet.thumbnails?.medium?.url
            ?: snippet.thumbnails?.defaultThumb?.url
            ?: ""

        return YouTubeVideo(
            id = videoId,
            title = snippet.title.orEmpty(),
            description = snippet.description.orEmpty(),
            thumbnailURL = thumbnail,
            publishedAt = published,
            channelTitle = snippet.channelTitle.orEmpty(),
            isLive = false
        )
    }

    // MARK: Caching

    private fun isCacheFresh(): Boolean {
        val saved = prefs.getLong(cacheDateKey, 0L)
        if (saved == 0L) return false
        return System.currentTimeMillis() - saved < cacheTtlMillis
    }

    private fun loadCachedLiveStream(): YouTubeVideo? {
        val raw = prefs.getString(liveCacheKey, null) ?: return null
        val entry = runCatching {
            Http.json.decodeFromString(LiveCacheEntry.serializer(), raw)
        }.getOrNull() ?: return null
        if (System.currentTimeMillis() - entry.checkedAt > liveCacheTtlMillis) return null
        return entry.video?.toVideo()
    }

    private fun saveCachedLiveStream(video: YouTubeVideo?) {
        runCatching {
            val entry = LiveCacheEntry(
                checkedAt = System.currentTimeMillis(),
                video = video?.let { CachedVideo.from(it) }
            )
            prefs.edit()
                .putString(liveCacheKey, Http.json.encodeToString(LiveCacheEntry.serializer(), entry))
                .apply()
        }
    }

    private fun loadCachedVideos(): List<YouTubeVideo>? {
        val raw = prefs.getString(cacheKey, null) ?: return null
        return runCatching {
            Http.json.decodeFromString(ListSerializer(CachedVideo.serializer()), raw)
                .map { it.toVideo() }
        }.getOrNull()
    }

    private fun saveCachedVideos(videos: List<YouTubeVideo>) {
        runCatching {
            val raw = Http.json.encodeToString(
                ListSerializer(CachedVideo.serializer()),
                videos.map { CachedVideo.from(it) }
            )
            prefs.edit()
                .putString(cacheKey, raw)
                .putLong(cacheDateKey, System.currentTimeMillis())
                .apply()
        }
    }
}
