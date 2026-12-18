package com.rork.pinevalleychurch.data

import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sends contact and prayer form submissions through the deployed Resend email proxy
 * (same backend the iOS app uses).
 */
object FormSubmissionService {

    enum class FormKind(val path: String) {
        CONTACT("/contact"),
        PRAYER("/prayer")
    }

    @Serializable
    data class Payload(
        val name: String,
        val email: String,
        val phone: String? = null,
        val message: String,
        @SerialName("share_with") val shareWith: String? = null
    )

    /**
     * Prayer & Praise form payload. Both kinds post the same shape; [kind] tells
     * the backend how to word the email.
     */
    @Serializable
    data class PrayerPayload(
        val firstName: String,
        val lastName: String,
        val email: String,
        val shareWith: List<String>,
        val request: String,
        val kind: String
    )

    @Serializable
    private data class Response(
        val ok: Boolean = false,
        val error: String? = null
    )

    class SubmissionException(message: String) : Exception(message)

    suspend fun submit(kind: FormKind, payload: Payload) {
        post(kind.path, Http.json.encodeToString(Payload.serializer(), payload))
    }

    /** Submits a prayer request or praise report to the shared prayer endpoint. */
    suspend fun submitPrayer(payload: PrayerPayload) {
        post(FormKind.PRAYER.path, Http.json.encodeToString(PrayerPayload.serializer(), payload))
    }

    private suspend fun post(path: String, jsonBody: String) {
        val base = Env.functionsUrl.trimEnd('/')
        if (base.isEmpty()) throw SubmissionException("Backend URL is not configured.")

        val response = Http.client.post(base + path) {
            contentType(ContentType.Application.Json)
            setBody(jsonBody)
        }
        val body = response.bodyAsText()
        val decoded = runCatching {
            Http.json.decodeFromString(Response.serializer(), body)
        }.getOrNull()

        if (!response.status.isSuccess() || decoded?.ok != true) {
            throw SubmissionException(decoded?.error ?: "HTTP ${response.status.value}")
        }
    }
}
