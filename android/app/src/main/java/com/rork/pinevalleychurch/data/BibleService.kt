package com.rork.pinevalleychurch.data

import android.content.Context
import com.rork.pinevalleychurch.data.model.BibleBook
import com.rork.pinevalleychurch.data.model.BibleChapterContent
import com.rork.pinevalleychurch.data.model.BibleDataResponse
import com.rork.pinevalleychurch.data.model.BibleSearchData
import com.rork.pinevalleychurch.data.model.BibleSummary
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.http.isSuccess
import java.io.File

class BibleException(message: String) : Exception(message)

/**
 * Client for the API.Bible REST API (scripture.api.bible) with on-disk caching.
 * Chapters and catalogs are served from cache for 24 hours; stale copies are
 * kept as an offline fallback for up to 30 days per API.Bible's terms.
 * Mirrors the iOS BibleService.
 */
class BibleService(context: Context) {

    private val cacheDir: File =
        File(context.applicationContext.cacheDir, "bible_cache").apply { mkdirs() }

    private val baseURL = "https://api.scripture.api.bible/v1"
    private val freshIntervalMillis = 1000L * 60 * 60 * 24
    private val staleIntervalMillis = 1000L * 60 * 60 * 24 * 30

    private val apiKey: String get() = Env.bibleApiKey

    suspend fun fetchBibles(): List<BibleSummary> {
        val body = cachedRequest(path = "/bibles", cacheKey = "bibles")
        return Http.json
            .decodeFromString(BibleDataResponse.serializer(BibleListSerializer), body)
            .data
    }

    suspend fun fetchBooks(bibleId: String): List<BibleBook> {
        val body = cachedRequest(
            path = "/bibles/$bibleId/books",
            query = mapOf("include-chapters" to "true"),
            cacheKey = "books_$bibleId"
        )
        return Http.json
            .decodeFromString(BibleDataResponse.serializer(BookListSerializer), body)
            .data
    }

    suspend fun fetchChapter(bibleId: String, chapterId: String): BibleChapterContent {
        val body = cachedRequest(
            path = "/bibles/$bibleId/chapters/$chapterId",
            query = mapOf(
                "content-type" to "text",
                "include-verse-numbers" to "true",
                "include-titles" to "false",
                "include-notes" to "false",
                "include-chapter-numbers" to "false"
            ),
            cacheKey = "chapter_${bibleId}_$chapterId"
        )
        return Http.json
            .decodeFromString(BibleDataResponse.serializer(BibleChapterContent.serializer()), body)
            .data
    }

    suspend fun search(bibleId: String, query: String): BibleSearchData {
        val body = request(
            path = "/bibles/$bibleId/search",
            query = mapOf(
                "query" to query,
                "limit" to "50",
                "sort" to "relevance"
            )
        )
        return Http.json
            .decodeFromString(BibleDataResponse.serializer(BibleSearchData.serializer()), body)
            .data
    }

    // Networking

    private suspend fun request(path: String, query: Map<String, String> = emptyMap()): String {
        if (apiKey.isEmpty()) {
            throw BibleException("The Bible API key isn't configured yet.")
        }

        val url = URLBuilder(baseURL + path).apply {
            query.forEach { (key, value) -> parameters.append(key, value) }
        }.build()

        val response = Http.client.get(url) {
            header("api-key", apiKey)
            header("accept", "application/json")
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            val code = response.status.value
            if (code == 401 || code == 403) {
                throw BibleException("The Bible service rejected the API key.")
            }
            throw BibleException("The Bible service returned an error ($code).")
        }
        return body
    }

    /**
     * Serves from cache when fresh (< 24h); otherwise fetches from the network,
     * falling back to a stale copy (< 30 days) if the network fails.
     */
    private suspend fun cachedRequest(
        path: String,
        query: Map<String, String> = emptyMap(),
        cacheKey: String
    ): String {
        loadCache(cacheKey, freshIntervalMillis)?.let { return it }
        return try {
            val body = request(path, query)
            saveCache(cacheKey, body)
            body
        } catch (error: Exception) {
            loadCache(cacheKey, staleIntervalMillis) ?: throw error
        }
    }

    // File cache

    private fun cacheFile(key: String): File =
        File(cacheDir, key.replace("/", "_") + ".json")

    private fun loadCache(key: String, maxAgeMillis: Long): String? {
        val file = cacheFile(key)
        if (!file.exists()) return null
        if (System.currentTimeMillis() - file.lastModified() >= maxAgeMillis) return null
        return runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun saveCache(key: String, body: String) {
        runCatching { cacheFile(key).writeText(body) }
    }

    private companion object {
        val BibleListSerializer = kotlinx.serialization.builtins.ListSerializer(BibleSummary.serializer())
        val BookListSerializer = kotlinx.serialization.builtins.ListSerializer(BibleBook.serializer())
    }
}
