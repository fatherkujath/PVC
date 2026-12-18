package com.rork.pinevalleychurch

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rork.pinevalleychurch.data.BibleException
import com.rork.pinevalleychurch.data.BibleService
import com.rork.pinevalleychurch.data.model.BibleBook
import com.rork.pinevalleychurch.data.model.BibleChapterContent
import com.rork.pinevalleychurch.data.model.BibleSummary
import com.rork.pinevalleychurch.data.model.BibleVerseLine
import com.rork.pinevalleychurch.data.model.BibleVerseParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class BibleUiState(
    val bibles: List<BibleSummary> = emptyList(),
    val books: List<BibleBook> = emptyList(),
    val chapter: BibleChapterContent? = null,
    val verses: List<BibleVerseLine> = emptyList(),
    val selectedBible: BibleSummary? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    /** Verse number the reading view should scroll to once content is rendered. */
    val pendingScrollVerse: Int? = null
) {
    val currentBookName: String
        get() {
            val current = chapter ?: return ""
            return books.firstOrNull { it.id == current.bookId }?.name ?: current.reference
        }

    val allChapterIds: List<String>
        get() = books.flatMap { book -> book.readableChapters.map { it.id } }

    val canGoPrevious: Boolean
        get() {
            val current = chapter ?: return false
            val index = allChapterIds.indexOf(current.id)
            return index > 0
        }

    val canGoNext: Boolean
        get() {
            val current = chapter ?: return false
            val ids = allChapterIds
            val index = ids.indexOf(current.id)
            return index in 0 until ids.size - 1
        }
}

/**
 * Bible reader state: loads the translation catalog, restores the saved
 * reading position from SharedPreferences, and fetches chapters through
 * the cached BibleService (mirrors the iOS BibleViewModel).
 */
class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("pvc_prefs", Context.MODE_PRIVATE)
    private val service = BibleService(application)

    private val _uiState = MutableStateFlow(BibleUiState())
    val uiState: StateFlow<BibleUiState> = _uiState.asStateFlow()

    private var hasLoaded = false
    private var lastRequestedChapterId: String? = null

    private companion object {
        const val BIBLE_KEY = "bible_last_bible_id"
        const val CHAPTER_KEY = "bible_last_chapter_id"
        const val VERSE_KEY = "bible_last_verse_number"
    }

    fun loadInitial() {
        if (hasLoaded) return
        hasLoaded = true
        viewModelScope.launch { bootstrap() }
    }

    fun retry() {
        viewModelScope.launch {
            val state = _uiState.value
            val target = lastRequestedChapterId
            if (state.selectedBible == null || state.books.isEmpty() || target == null) {
                bootstrap()
            } else {
                openChapterInternal(target, scrollToVerse = null)
            }
        }
    }

    fun selectBible(bible: BibleSummary) {
        val state = _uiState.value
        if (bible.id == state.selectedBible?.id) return
        val previousChapterId = state.chapter?.id

        prefs.edit().putString(BIBLE_KEY, bible.id).apply()
        _uiState.update { it.copy(selectedBible = bible, isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val books = service.fetchBooks(bible.id)
                _uiState.update { it.copy(books = books) }
                val target = validChapterId(previousChapterId)
                    ?: defaultChapterId()
                    ?: throw BibleException("No Bible translations are available on this plan.")
                loadChapter(target)
                _uiState.update { it.copy(isLoading = false) }
            } catch (error: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyMessage(error)) }
            }
        }
    }

    fun openChapter(id: String, scrollToVerse: Int? = null) {
        viewModelScope.launch { openChapterInternal(id, scrollToVerse) }
    }

    fun goNext() = moveChapter(1)

    fun goPrevious() = moveChapter(-1)

    /** Persists the verse the reader is currently scrolled to. */
    fun saveScrollVerse(verseNumber: Int?) {
        if (verseNumber == null) return
        prefs.edit().putInt(VERSE_KEY, verseNumber).apply()
    }

    fun clearPendingScroll() {
        if (_uiState.value.pendingScrollVerse != null) {
            _uiState.update { it.copy(pendingScrollVerse = null) }
        }
    }

    suspend fun search(query: String) = service.search(
        bibleId = _uiState.value.selectedBible?.id
            ?: throw BibleException("No translation selected."),
        query = query
    )

    // Private

    private suspend fun bootstrap() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            val savedBibleId = prefs.getString(BIBLE_KEY, null)
            val list = service.fetchBibles()
            if (list.isEmpty()) throw BibleException("No Bible translations are available on this plan.")
            val bibles = sortedBibles(deduplicated(list, savedBibleId))

            val bible = bibles.firstOrNull { it.id == savedBibleId } ?: defaultBible(bibles)

            _uiState.update { it.copy(bibles = bibles, selectedBible = bible) }

            val books = service.fetchBooks(bible.id)
            _uiState.update { it.copy(books = books) }

            val savedChapterId = prefs.getString(CHAPTER_KEY, null)
            val target = validChapterId(savedChapterId)
                ?: defaultChapterId()
                ?: throw BibleException("No Bible translations are available on this plan.")

            if (prefs.contains(VERSE_KEY)) {
                _uiState.update { it.copy(pendingScrollVerse = prefs.getInt(VERSE_KEY, 0)) }
            }

            loadChapter(target)
            _uiState.update { it.copy(isLoading = false) }
        } catch (error: Exception) {
            _uiState.update { it.copy(isLoading = false, errorMessage = friendlyMessage(error)) }
        }
    }

    private suspend fun openChapterInternal(id: String, scrollToVerse: Int?) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, pendingScrollVerse = scrollToVerse) }
        try {
            loadChapter(id)
            _uiState.update { it.copy(isLoading = false) }
        } catch (error: Exception) {
            _uiState.update { it.copy(isLoading = false, errorMessage = friendlyMessage(error)) }
        }
    }

    private fun moveChapter(offset: Int) {
        val state = _uiState.value
        val current = state.chapter ?: return
        val ids = state.allChapterIds
        val index = ids.indexOf(current.id)
        val newIndex = index + offset
        if (index < 0 || newIndex !in ids.indices) return
        openChapter(ids[newIndex])
    }

    private suspend fun loadChapter(id: String) {
        val bible = _uiState.value.selectedBible ?: return
        lastRequestedChapterId = id
        val content = service.fetchChapter(bibleId = bible.id, chapterId = id)
        _uiState.update {
            it.copy(chapter = content, verses = BibleVerseParser.parse(content.content))
        }
        prefs.edit().putString(CHAPTER_KEY, id).apply()
    }

    private fun validChapterId(id: String?): String? {
        if (id == null) return null
        return id.takeIf { _uiState.value.allChapterIds.contains(it) }
    }

    private fun defaultChapterId(): String? {
        val ids = _uiState.value.allChapterIds
        return if (ids.contains("JHN.1")) "JHN.1" else ids.firstOrNull()
    }

    /**
     * Collapses multiple editions of the same translation (e.g. text vs audio
     * versions sharing an abbreviation) into a single entry per language.
     * Prefers the user's previously selected edition, otherwise the lowest id
     * (API.Bible's "-01" ids are the standard text editions).
     */
    private fun deduplicated(list: List<BibleSummary>, preferredId: String?): List<BibleSummary> {
        val byKey = LinkedHashMap<String, BibleSummary>()
        for (bible in list) {
            val abbreviation = bible.abbreviation.trim().lowercase()
            val identity = abbreviation.ifEmpty { bible.name.trim().lowercase() }
            val key = "${bible.language.id.lowercase()}|$identity"
            val existing = byKey[key]
            when {
                existing == null -> byKey[key] = bible
                existing.id == preferredId -> Unit
                bible.id == preferredId || bible.id < existing.id -> byKey[key] = bible
            }
        }
        return byKey.values.toList()
    }

    private fun sortedBibles(list: List<BibleSummary>): List<BibleSummary> =
        list.sortedWith(
            compareByDescending<BibleSummary> { it.language.id.equals("eng", ignoreCase = true) }
                .thenBy { it.language.name }
                .thenBy { it.name }
        )

    private fun defaultBible(list: List<BibleSummary>): BibleSummary {
        val english = list.filter { it.language.id.equals("eng", ignoreCase = true) }
        return english.firstOrNull {
            it.abbreviation.uppercase().contains("KJV") ||
                it.name.contains("King James", ignoreCase = true)
        } ?: english.firstOrNull() ?: list[0]
    }

    private fun friendlyMessage(error: Exception): String = when (error) {
        is BibleException -> error.message ?: "Something went wrong."
        is IOException -> "No internet connection. Check your network and try again."
        else -> "Something went wrong loading Scripture. Please try again."
    }
}
