package com.rork.pinevalleychurch.data

import android.util.Base64
import com.rork.pinevalleychurch.data.model.PCOGroupData
import com.rork.pinevalleychurch.data.model.PCOGroupsResponse
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.http.isSuccess
import kotlinx.serialization.decodeFromString

class PlanningCenterException(message: String) : Exception(message)

/**
 * Fetches active small groups from Planning Center Online (Groups API v2).
 */
object PlanningCenterService {

    private val authHeader: String?
        get() {
            val appId = Env.pcoAppId.trim()
            val secret = Env.pcoSecret.trim()
            if (appId.isEmpty() || secret.isEmpty()) return null
            val encoded = Base64.encodeToString("$appId:$secret".toByteArray(), Base64.NO_WRAP)
            return "Basic $encoded"
        }

    suspend fun fetchActiveGroups(): List<PCOGroupData> {
        val auth = authHeader
            ?: throw PlanningCenterException("Groups are not configured yet. Visit pinevalleychurch.churchcenter.com/groups")

        val url = URLBuilder("https://api.planningcenteronline.com/groups/v2/groups").apply {
            parameters.append("per_page", "100")
            parameters.append("order", "name")
            parameters.append("filter", "not_archived")
        }.build()

        val response = Http.client.get(url) {
            header("Authorization", auth)
            header("Accept", "application/json")
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw PlanningCenterException("Unable to load groups (HTTP ${response.status.value})")
        }

        val decoded = Http.json.decodeFromString<PCOGroupsResponse>(body)
        return decoded.data.filter { it.attributes.archivedAt == null }
    }
}
