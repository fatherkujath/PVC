package com.rork.pinevalleychurch

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rork.pinevalleychurch.data.Dates
import com.rork.pinevalleychurch.data.Http
import com.rork.pinevalleychurch.data.SupabaseConfig
import com.rork.pinevalleychurch.data.SupabaseService
import com.rork.pinevalleychurch.data.model.FillInBlank
import com.rork.pinevalleychurch.data.model.ScripturePassage
import com.rork.pinevalleychurch.data.model.SermonNote
import com.rork.pinevalleychurch.data.model.SermonNoteRow
import com.rork.pinevalleychurch.data.model.YouTubeVideo
import com.rork.pinevalleychurch.data.model.mainScriptures
import com.rork.pinevalleychurch.data.model.renderedBlanks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import java.util.UUID

data class SermonNotesUiState(
    val notes: List<SermonNote> = emptyList(),
    val isLoadingRemote: Boolean = false,
    /** Error from the last remote fetch; null on success. */
    val remoteError: String? = null,
    /** Published rows from the church `sermon_notes` table (new schema),
     * newest date first. Drives the archive browse list and the "This Week"
     * matching logic. */
    val publishedRows: List<SermonNoteRow> = emptyList(),
    /** Sermon video the user is currently viewing (session-only). */
    val activeVideo: YouTubeVideo? = null,
    /** Video currently live-streaming, if any. */
    val liveVideo: YouTubeVideo? = null,
    /** Recent uploads, newest first (completed videos). */
    val recentVideos: List<YouTubeVideo> = emptyList()
) {
    /**
     * The video that new notes should be linked to: the sermon the user
     * opened, else the live stream, else the most recent completed upload.
     */
    val contextVideo: YouTubeVideo?
        get() = activeVideo
            ?: liveVideo
            ?: recentVideos.firstOrNull { it.id != liveVideo?.id }

    /**
     * The note both entry points (Media box, Bible panel) should show:
     * 1. If the user opened a sermon this session → the note linked to it.
     * 2. Else the newest published template inside the current week.
     * 3. Else the note linked to the currently live video, if any.
     * 4. Else the note linked to the most recently completed video.
     * Templates often carry no YouTube link, so without step 2 an older
     * video-linked note would hijack the "This Week's Notes" slot.
     */
    val contextNote: SermonNote?
        get() {
            activeVideo?.let { video ->
                notes.firstOrNull { it.youtubeVideoId == video.id }?.let { return it }
            }
            val now = System.currentTimeMillis()
            val weekMs = 7 * 24 * 60 * 60 * 1000L
            val dayMs = 24 * 60 * 60 * 1000L
            notes.firstOrNull {
                it.isRemoteTemplate && it.date in (now - weekMs - dayMs)..(now + dayMs)
            }?.let { return it }
            liveVideo?.let { video ->
                notes.firstOrNull { it.youtubeVideoId == video.id }?.let { return it }
            }
            for (video in recentVideos) {
                if (video.id == liveVideo?.id) continue
                notes.firstOrNull { it.youtubeVideoId == video.id }?.let { return it }
            }
            return null
        }

    val pastNotes: List<SermonNote>
        get() {
            val current = contextNote ?: return notes
            return notes.filter { it.id != current.id }
        }

    /**
     * The published note the "This Week" card should show, matching the
     * live page logic:
     * 1. Exact `youtube_video_id` match on the sermon video the user opened.
     * 2. Exact match on the currently live stream's video id.
     * 3. Most recently published note dated within the last 7 days.
     * Returns null when nothing matches (caller shows "No sermon notes available.").
     */
    val contextPublishedNote: SermonNoteRow?
        get() {
            activeVideo?.let { video ->
                publishedRows.firstOrNull { it.youtubeVideoId?.trim() == video.id }?.let { return it }
            }
            liveVideo?.let { video ->
                publishedRows.firstOrNull { it.youtubeVideoId?.trim() == video.id }?.let { return it }
            }
            val now = System.currentTimeMillis()
            val weekMs = 7 * 24 * 60 * 60 * 1000L
            val dayMs = 24 * 60 * 60 * 1000L
            return publishedRows.firstOrNull { row ->
                val publishedAt = Dates.parseIso(row.date) ?: return@firstOrNull false
                publishedAt in (now - weekMs)..(now + dayMs)
            }
        }
}

/**
 * Local sermon notes persisted as JSON in SharedPreferences, merged with
 * remote note templates published by the church (mirrors iOS SermonNotesStore).
 * Notes are scoped per sermon via the linked YouTube video id.
 */
class SermonNotesViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("pvc_prefs", Context.MODE_PRIVATE)
    private val storageKey = "sermon_notes_v2"

    private val _uiState = MutableStateFlow(SermonNotesUiState())
    val uiState: StateFlow<SermonNotesUiState> = _uiState.asStateFlow()

    init {
        load()
        refreshFromRemote()
    }

    /** Marks a video as the currently active sermon for notes scoping. */
    fun setActiveSermon(video: YouTubeVideo) {
        _uiState.update { it.copy(activeVideo = video) }
    }

    /** Updates the live/recent video context used for default note resolution. */
    fun updateVideoContext(live: YouTubeVideo?, recent: List<YouTubeVideo>) {
        _uiState.update { it.copy(liveVideo = live, recentVideos = recent) }
    }

    private fun load() {
        val raw = prefs.getString(storageKey, null) ?: return
        val decoded = runCatching {
            Http.json.decodeFromString(ListSerializer(SermonNote.serializer()), raw)
        }.getOrNull() ?: return
        // Migrate notes saved before the schema change: the old single-string
        // mainScripture becomes the first entry of the scriptures array.
        val migrated = decoded.map { note ->
            if (note.scriptures.isEmpty() && note.mainScripture.isNotBlank()) {
                note.copy(
                    scriptures = listOf(ScripturePassage(reference = note.mainScripture)),
                    mainScripture = ""
                )
            } else {
                note
            }
        }
        _uiState.update { it.copy(notes = migrated.sortedByDescending { note -> note.date }) }
    }

    private fun persist() {
        runCatching {
            val raw = Http.json.encodeToString(
                ListSerializer(SermonNote.serializer()),
                _uiState.value.notes
            )
            prefs.edit().putString(storageKey, raw).apply()
        }
    }

    fun noteById(id: String): SermonNote? = _uiState.value.notes.firstOrNull { it.id == id }

    fun upsert(note: SermonNote) {
        val updated = note.copy(lastEdited = System.currentTimeMillis())
        _uiState.update { state ->
            val notes = state.notes.toMutableList()
            val idx = notes.indexOfFirst { it.id == note.id }
            if (idx >= 0) notes[idx] = updated else notes.add(updated)
            state.copy(notes = notes.sortedByDescending { it.date })
        }
        persist()
    }

    fun delete(id: String) {
        _uiState.update { state -> state.copy(notes = state.notes.filter { it.id != id }) }
        persist()
    }

    /**
     * Creates a local note bound to the current context video so personal
     * notes stay scoped per sermon. Falls back to an unlinked note only
     * when no videos are known yet (offline before first fetch).
     */
    fun createContextNote(personalNotes: String): SermonNote {
        val video = _uiState.value.contextVideo
        val note = SermonNote(
            id = video?.let { "video-${it.id}" } ?: UUID.randomUUID().toString(),
            title = video?.title.orEmpty(),
            date = video?.publishedAt ?: System.currentTimeMillis(),
            personalNotes = personalNotes,
            youtubeVideoId = video?.id
        )
        upsert(note)
        return note
    }

    fun refreshFromRemote() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRemote = true, remoteError = null) }
            try {
                // The church Supabase project rejects `select=*` for anon
                // reads — every column must be named explicitly.
                val raw = SupabaseService.fetchRaw(
                    endpoint = "sermon_notes",
                    query = mapOf(
                        "select" to "id,title,speaker,date,series,main_scripture,fill_in_blanks,parsed_v2,youtube_video_id,is_published",
                        "is_published" to "eq.true",
                        "order" to "date.desc"
                    ),
                    baseURL = SupabaseConfig.SERMON_NOTES_BASE_URL,
                    anonKey = SupabaseConfig.SERMON_NOTES_ANON_KEY
                )
                val rows = Http.json.decodeFromString(
                    ListSerializer(SermonNoteRow.serializer()),
                    raw
                ).sortedByDescending { Dates.parseIso(it.date) ?: 0L }
                _uiState.update { it.copy(publishedRows = rows) }
                merge(rows)
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(remoteError = error.message ?: "Unable to load sermon notes")
                }
            }
            _uiState.update { it.copy(isLoadingRemote = false) }
        }
    }

    /** Pull-to-refresh entry point. */
    fun refresh() {
        refreshFromRemote()
    }

    /**
     * Maps published rows into local `SermonNote` templates so the personal
     * notes editor and the Bible tab panel keep working: blanks stay typeable,
     * typed answers and personal fields survive re-syncs.
     */
    private fun merge(rows: List<SermonNoteRow>) {
        if (rows.isEmpty()) return

        _uiState.update { state ->
            val notes = state.notes.toMutableList()

            for (row in rows) {
                val linkedVideoId = row.youtubeVideoId?.trim()?.takeIf { it.isNotEmpty() }

                // Match by row id first, then adopt any local note the user
                // created for the same video before the row was published.
                val existing = notes.firstOrNull { it.id == row.id }
                    ?: linkedVideoId?.let { vid ->
                        notes.firstOrNull { !it.isRemoteTemplate && it.youtubeVideoId == vid }
                    }

                val templateScriptures = row.mainScriptures().mapIndexed { idx, s ->
                    ScripturePassage(
                        id = "${row.id}-scripture-$idx",
                        reference = s.reference,
                        translation = s.translation.orEmpty(),
                        text = s.passageText.orEmpty()
                    )
                }

                val templateBlanks = row.renderedBlanks().mapIndexed { idx, blank ->
                    FillInBlank(
                        id = "${row.id}-blank-$idx",
                        prompt = blank.prompt,
                        verseRef = blank.scriptures.firstOrNull()?.reference.orEmpty(),
                        answer = existing?.blanks?.getOrNull(idx)?.answer.orEmpty()
                    )
                }

                val merged = SermonNote(
                    id = row.id,
                    title = row.title.orEmpty(),
                    speaker = row.speaker.orEmpty(),
                    date = Dates.parseIso(row.date) ?: existing?.date ?: System.currentTimeMillis(),
                    scriptures = templateScriptures,
                    blanks = templateBlanks,
                    keyPoints = existing?.keyPoints.orEmpty(),
                    personalNotes = existing?.personalNotes.orEmpty(),
                    prayerResponse = existing?.prayerResponse.orEmpty(),
                    lastEdited = existing?.lastEdited ?: System.currentTimeMillis(),
                    isCurrentWeek = false,
                    isRemoteTemplate = true,
                    youtubeVideoId = linkedVideoId
                )

                // Remove an adopted local duplicate so the template note is
                // the single note for this video.
                if (existing != null && existing.id != row.id) {
                    notes.removeAll { it.id == existing.id }
                }

                val idx = notes.indexOfFirst { it.id == row.id }
                if (idx >= 0) notes[idx] = merged else notes.add(merged)
            }

            state.copy(notes = notes.sortedByDescending { it.date })
        }
        persist()
    }
}
