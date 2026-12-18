package com.rork.pinevalleychurch.data

import com.rork.pinevalleychurch.data.model.PageContentRow
import com.rork.pinevalleychurch.data.model.ResolvedImNewContent

/**
 * Loads CMS page content by slug (e.g. `connect/im-new`) from the `page_content`
 * table. Results are cached for the process lifetime; any failure falls back to
 * the bundled copy so the UI always has something to show.
 */
object PageContentService {

    const val IM_NEW_KEY = "connect/im-new"

    private val cache = mutableMapOf<String, ResolvedImNewContent>()

    suspend fun imNewContent(): ResolvedImNewContent {
        cache[IM_NEW_KEY]?.let { return it }

        return try {
            val body = SupabaseService.fetchRaw(
                endpoint = "page_content",
                query = mapOf(
                    "key" to "eq.$IM_NEW_KEY",
                    "select" to "content",
                    "limit" to "1"
                )
            )
            val rows = Http.json.decodeFromString<List<PageContentRow>>(body)
            val resolved = ResolvedImNewContent.resolve(rows.firstOrNull()?.content)
            cache[IM_NEW_KEY] = resolved
            resolved
        } catch (e: Exception) {
            // The CMS table may not be exposed yet — bundled copy keeps the screen usable.
            ResolvedImNewContent.fallback
        }
    }
}
