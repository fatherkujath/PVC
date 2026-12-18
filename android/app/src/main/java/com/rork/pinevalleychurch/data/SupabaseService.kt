package com.rork.pinevalleychurch.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

object SupabaseConfig {
    private const val FALLBACK_URL = "https://gpvvasnobwxuxgndlamn.supabase.co"
    const val ANON_KEY =
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdwdnZhc25vYnd4dXhnbmRsYW1uIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY5NjA4NTYsImV4cCI6MjA5MjUzNjg1Nn0.0-ivD4MkxeuPHLtEGxW-nYJ385Ys_j_rZl2IiUZz7cI"

    private val projectURL: String
        get() {
            val configured = Env.supabaseProjectUrl
            val url = configured.ifEmpty { FALLBACK_URL }
            return url.trimEnd('/')
        }

    val baseURL: String get() = "$projectURL/rest/v1"

    // External Supabase project hosting sermon notes + events (managed by the church).
    private const val SERMON_NOTES_URL = "https://fnqgkpvetvbejtqhnxri.supabase.co"
    const val SERMON_NOTES_ANON_KEY =
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZucWdrcHZldHZiZWp0cWhueHJpIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzI4MjU1MTUsImV4cCI6MjA4ODQwMTUxNX0.Ideu1vANZmVkNaFK4yNpt81Oq7jv8KGI3692DmQ1g_E"
    const val SERMON_NOTES_BASE_URL = "$SERMON_NOTES_URL/rest/v1"
}

object Http {
    val client: HttpClient by lazy {
        HttpClient(Android)
    }

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }
}

class SupabaseHttpException(val code: Int) : Exception("Supabase HTTP error $code")

object SupabaseService {

    /**
     * Fetches raw JSON from a Supabase REST endpoint. Callers decode with Http.json.
     */
    suspend fun fetchRaw(
        endpoint: String,
        query: Map<String, String> = emptyMap(),
        baseURL: String = SupabaseConfig.baseURL,
        anonKey: String = SupabaseConfig.ANON_KEY
    ): String {
        val urlBuilder = URLBuilder("$baseURL/$endpoint")
        query.forEach { (key, value) -> urlBuilder.parameters.append(key, value) }

        val response = Http.client.get(urlBuilder.build()) {
            header("apikey", anonKey)
            header("Authorization", "Bearer $anonKey")
            header("Accept", "application/json")
        }
        if (!response.status.isSuccess()) {
            throw SupabaseHttpException(response.status.value)
        }
        return response.bodyAsText()
    }
}
