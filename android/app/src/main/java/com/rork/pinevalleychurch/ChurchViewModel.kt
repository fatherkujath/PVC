package com.rork.pinevalleychurch

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.data.Http
import com.rork.pinevalleychurch.data.SampleData
import com.rork.pinevalleychurch.data.SupabaseConfig
import com.rork.pinevalleychurch.data.SupabaseService
import com.rork.pinevalleychurch.data.YouTubeService
import com.rork.pinevalleychurch.data.model.ChurchEvent
import com.rork.pinevalleychurch.data.model.EventCategory
import android.net.Uri
import com.rork.pinevalleychurch.data.model.Missionary
import com.rork.pinevalleychurch.data.model.StaffMember
import com.rork.pinevalleychurch.data.model.SupabaseLeadershipMember
import com.rork.pinevalleychurch.data.model.SupabaseMissionary
import com.rork.pinevalleychurch.data.model.SupabaseEvent
import com.rork.pinevalleychurch.data.model.SupabaseSermon
import com.rork.pinevalleychurch.data.model.YouTubeSermonSeries
import com.rork.pinevalleychurch.data.model.YouTubeVideo
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer

data class ChurchUiState(
    val events: List<ChurchEvent> = emptyList(),
    /** Leadership rows from the church `leadership_members` table. */
    val leadershipMembers: List<StaffMember> = emptyList(),
    /** Missionaries from the church `missionaries` table. */
    val missionaries: List<Missionary> = emptyList(),
    val youtubeVideos: List<YouTubeVideo> = emptyList(),
    val youtubeSermonSeries: List<YouTubeSermonSeries> = emptyList(),
    /** Published rows from the "sermons" table used to overlay curated metadata. */
    val supabaseSermons: List<SupabaseSermon> = emptyList(),
    /** Feed videos with curated "sermons" metadata applied where a row matches. */
    val archiveVideos: List<YouTubeVideo> = emptyList(),
    val liveStream: YouTubeVideo? = null,
    val isLive: Boolean = false,
    val isLoadingEvents: Boolean = false,
    val isLoadingYouTube: Boolean = false,
    val isRefreshing: Boolean = false,
    val eventsError: String? = null,
    val youtubeError: String? = null
) {
    val latestVideo: YouTubeVideo? get() = youtubeVideos.firstOrNull()
}

class ChurchViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ChurchUiState())
    val uiState: StateFlow<ChurchUiState> = _uiState.asStateFlow()

    private val youtubeService = YouTubeService(application)
    private var hasLoadedOnce = false
    private var lastRefreshAtMs = 0L

    fun loadAllData() {
        if (hasLoadedOnce) return
        hasLoadedOnce = true
        refreshAll()
    }

    /**
     * Refreshes events, leadership, missions, sermons, and YouTube data. [force]
     * bypasses the throttle for pull-to-refresh; automatic foreground
     * refreshes pass false so launch and resume don't double-fetch.
     */
    fun refreshAll(force: Boolean = true) {
        val now = System.currentTimeMillis()
        if (!force && now - lastRefreshAtMs < AUTO_REFRESH_INTERVAL_MS) return
        lastRefreshAtMs = now
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            coroutineScope {
                val e = async { fetchEventsInternal() }
                val a = async { fetchLeadershipInternal() }
                val m = async { fetchMissionsInternal() }
                val y = async { fetchYouTubeInternal() }
                val s = async { fetchSermonsInternal() }
                e.await(); a.await(); m.await(); y.await(); s.await()
            }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private companion object {
        /** Minimum gap between automatic (non-forced) refreshes. */
        const val AUTO_REFRESH_INTERVAL_MS = 15_000L
    }

    fun fetchEvents() {
        viewModelScope.launch { fetchEventsInternal() }
    }

    fun fetchYouTubeVideos() {
        viewModelScope.launch { fetchYouTubeInternal() }
    }

    fun nextSundayDate(): Long = Dates.nextSunday1030()

    private suspend fun fetchEventsInternal() {
        _uiState.update { it.copy(isLoadingEvents = true, eventsError = null) }
        try {
            val raw = SupabaseService.fetchRaw(
                endpoint = "events",
                query = mapOf(
                    "is_published" to "eq.true",
                    "order" to "event_date.asc,sort_order.asc"
                ),
                baseURL = SupabaseConfig.SERMON_NOTES_BASE_URL,
                anonKey = SupabaseConfig.SERMON_NOTES_ANON_KEY
            )
            val decoded = Http.json.decodeFromString(
                ListSerializer(SupabaseEvent.serializer()),
                raw
            )
            val mapped = decoded.mapNotNull { mapManualEvent(it) }
            _uiState.update { state ->
                when {
                    mapped.isNotEmpty() -> state.copy(events = mapped.sortedBy { it.date })
                    state.events.isEmpty() -> state.copy(events = SampleData.events)
                    else -> state
                }
            }
        } catch (error: Exception) {
            _uiState.update { state ->
                state.copy(
                    eventsError = "Unable to load events",
                    events = state.events.ifEmpty { SampleData.events }
                )
            }
        }
        _uiState.update { it.copy(isLoadingEvents = false) }
    }

    /**
     * Fetches active rows from the church-managed `leadership_members` table.
     * Falls back to the bundled profiles when the table is empty or
     * unreachable, so the Leadership screen always has content.
     */
    private suspend fun fetchLeadershipInternal() {
        try {
            val raw = SupabaseService.fetchRaw(
                endpoint = "leadership_members",
                query = mapOf(
                    "select" to "id,name,role,bio,image_url,section,is_active,sort_order",
                    "is_active" to "eq.true",
                    "order" to "sort_order.asc"
                ),
                baseURL = SupabaseConfig.SERMON_NOTES_BASE_URL,
                anonKey = SupabaseConfig.SERMON_NOTES_ANON_KEY
            )
            val decoded = Http.json.decodeFromString(
                ListSerializer(SupabaseLeadershipMember.serializer()),
                raw
            )
            val mapped = decoded.map { row ->
                StaffMember(
                    id = row.id,
                    name = row.name,
                    role = row.role.orEmpty(),
                    bio = row.bio.orEmpty(),
                    email = null,
                    section = row.section.orEmpty().ifEmpty { "Staff" }
                )
            }
            if (mapped.isNotEmpty()) {
                _uiState.update { it.copy(leadershipMembers = mapped) }
            }
        } catch (error: Exception) {
            // Bundled profiles remain in place; leadership content is not critical.
        }
    }

    /**
     * Fetches active rows from the church-managed `missionaries` table.
     * On failure the Missions screen shows its empty state.
     */
    private suspend fun fetchMissionsInternal() {
        try {
            val raw = SupabaseService.fetchRaw(
                endpoint = "missionaries",
                query = mapOf(
                    // Column-level anon grants on the church project deny select=*;
                    // only these columns are readable.
                    "select" to "id,name,description,is_active,sort_order",
                    "is_active" to "eq.true",
                    "order" to "sort_order.asc"
                ),
                baseURL = SupabaseConfig.SERMON_NOTES_BASE_URL,
                anonKey = SupabaseConfig.SERMON_NOTES_ANON_KEY
            )
            val decoded = Http.json.decodeFromString(
                ListSerializer(SupabaseMissionary.serializer()),
                raw
            )
            val mapped = decoded.map { row ->
                Missionary(
                    id = row.id,
                    name = row.name,
                    description = row.description.orEmpty()
                )
            }
            if (mapped.isNotEmpty()) {
                _uiState.update { it.copy(missionaries = mapped) }
            }
        } catch (error: Exception) {
            // Missions list stays empty; the screen shows its empty state.
        }
    }

    private suspend fun fetchYouTubeInternal() {
        _uiState.update { it.copy(isLoadingYouTube = true, youtubeError = null) }
        try {
            val videos = youtubeService.fetchRecentVideos()
            if (videos.isNotEmpty()) {
                _uiState.update { it.copy(youtubeVideos = videos) }
                recomputeCatalog()
            }
        } catch (error: Exception) {
            _uiState.update { it.copy(youtubeError = error.message ?: "Unable to load videos") }
        }
        val live = youtubeService.fetchLiveStream()
        _uiState.update { it.copy(liveStream = live, isLive = live != null, isLoadingYouTube = false) }
    }

    /**
     * Fetches published rows from the church-managed "sermons" table. These
     * overlay curated titles/series/thumbnails onto matching feed videos;
     * failures are silent so the YouTube fallback catalog keeps working.
     */
    private suspend fun fetchSermonsInternal() {
        try {
            val raw = SupabaseService.fetchRaw(
                endpoint = "sermons",
                query = mapOf(
                    "is_published" to "eq.true",
                    "order" to "sermon_date.desc"
                ),
                baseURL = SupabaseConfig.SERMON_NOTES_BASE_URL,
                anonKey = SupabaseConfig.SERMON_NOTES_ANON_KEY
            )
            val decoded = Http.json.decodeFromString(
                ListSerializer(SupabaseSermon.serializer()),
                raw
            )
            _uiState.update { it.copy(supabaseSermons = decoded) }
            recomputeCatalog()
        } catch (error: Exception) {
            // Curated sermon metadata is optional; keep the YouTube fallback.
        }
    }

    /** Rebuilds the month catalog and enriched archive from current state. */
    private fun recomputeCatalog() {
        _uiState.update { state ->
            val lookup = sermonsByVideoId(state.supabaseSermons)
            state.copy(
                youtubeSermonSeries = groupIntoMonths(state.youtubeVideos, lookup),
                archiveVideos = state.youtubeVideos.map { video -> enrich(video, lookup[video.id]) }
            )
        }
    }

    private fun mapManualEvent(e: SupabaseEvent): ChurchEvent? {
        val dateMillis = Dates.parseIso(e.eventDate) ?: return null
        val eventDate = Dates.combineDateAndTime(dateMillis, e.startTime)
        return ChurchEvent(
            id = e.id,
            title = e.title,
            description = e.description.orEmpty(),
            date = eventDate,
            endDate = null,
            location = e.location ?: "Pine Valley Church",
            imageURL = e.imageUrl
                ?: "https://images.unsplash.com/photo-1438232992991-995b7058bbb3?w=800&h=500&fit=crop",
            category = EventCategory.from(e.category),
            registrationURL = e.externalLink,
            buttonText = e.buttonText?.takeIf { it.isNotEmpty() }
        )
    }

    /** Published sermon rows keyed by the YouTube ID extracted from their video URL. */
    private fun sermonsByVideoId(sermons: List<SupabaseSermon>): Map<String, SupabaseSermon> {
        val lookup = mutableMapOf<String, SupabaseSermon>()
        for (row in sermons) {
            val id = youtubeVideoId(row.videoUrl) ?: continue
            lookup.putIfAbsent(id, row)
        }
        return lookup
    }

    /**
     * Overlays a matched sermon row's curated title/description/thumbnail onto
     * the feed video. ID and dates stay untouched so player navigation and
     * notes scoping keep working.
     */
    private fun enrich(video: YouTubeVideo, row: SupabaseSermon?): YouTubeVideo {
        if (row == null) return video
        return video.copy(
            title = row.title,
            description = row.description?.takeIf { it.isNotBlank() } ?: video.description,
            thumbnailURL = row.thumbnailUrl?.takeIf { it.isNotBlank() } ?: video.thumbnailURL
        )
    }

    /**
     * Extracts the video ID from any common YouTube URL format
     * (watch?v=, youtu.be/, embed/, live/, shorts/) or a bare video ID.
     */
    private fun youtubeVideoId(url: String?): String? {
        val raw = url?.trim().orEmpty()
        if (raw.isEmpty()) return null
        if (!raw.contains('/') && !raw.contains('?') && raw.matches(Regex("^[A-Za-z0-9_-]+$"))) {
            return raw
        }
        val uri = try { Uri.parse(raw) } catch (error: Exception) { null } ?: return null
        uri.getQueryParameter("v")?.takeIf { it.isNotEmpty() }?.let { return it }
        val segments = uri.pathSegments ?: return null
        val host = uri.host?.lowercase().orEmpty()
        if (host.contains("youtu.be")) return segments.firstOrNull()
        val pathKeys = setOf("embed", "live", "shorts", "v")
        val idx = segments.indexOfFirst { it.lowercase() in pathKeys }
        if (idx >= 0 && idx + 1 < segments.size) return segments[idx + 1]
        return null
    }

    /**
     * Groups the feed (with curated "sermons" metadata applied where a row
     * matches) by calendar month of each video's corrected stream date.
     * Group ids use "yyyy-MM" so sorting the ids descending yields the most
     * recent month first; videos are newest-first within each month.
     */
    private fun groupIntoMonths(
        videos: List<YouTubeVideo>,
        lookup: Map<String, SupabaseSermon>
    ): List<YouTubeSermonSeries> {
        val grouped = mutableMapOf<String, MutableList<YouTubeVideo>>()
        for (video in videos) {
            val enriched = enrich(video, lookup[video.id])
            val key = Dates.format(enriched.publishedAt, "yyyy-MM")
            grouped.getOrPut(key) { mutableListOf() }.add(enriched)
        }
        return grouped.map { (key, vids) ->
            val sorted = vids.sortedByDescending { it.publishedAt }
            YouTubeSermonSeries(
                id = key,
                name = Dates.format(sorted.first().publishedAt, "MMMM yyyy"),
                videos = sorted,
                thumbnailURL = sorted.firstOrNull()?.thumbnailURL.orEmpty()
            )
        }.sortedByDescending { it.id }
    }
}
