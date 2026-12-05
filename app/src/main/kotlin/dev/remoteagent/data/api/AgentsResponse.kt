package dev.remoteagent.data.api

import dev.remoteagent.application.AgentPageResult
import dev.remoteagent.domain.AgentStatus
import dev.remoteagent.domain.ListedAgent
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.Request
import java.time.Instant
import java.time.format.DateTimeParseException

private val agentsJson =
    Json {
        ignoreUnknownKeys = true
    }

@Serializable
data class AgentsBody(
    val items: List<AgentItem> = emptyList(),
    val nextCursor: String? = null,
)

@Serializable
data class AgentItem(
    val id: String? = null,
    val name: String? = null,
    val status: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

fun agentsRequest(
    secret: String,
    cursor: String?,
): Request {
    val url =
        HttpUrl
            .Builder()
            .scheme("https")
            .host("api.cursor.com")
            .addPathSegment("v1")
            .addPathSegment("agents")
            .addQueryParameter("includeArchived", "false")
            .apply {
                if (!cursor.isNullOrEmpty()) {
                    addQueryParameter("cursor", cursor)
                }
            }.build()
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun agentPageFromResponse(
    status: Int,
    body: String,
): AgentPageResult {
    if (status != 200) {
        return AgentPageResult.Failed
    }
    val parsed =
        try {
            agentsJson.decodeFromString<AgentsBody>(body)
        } catch (error: SerializationException) {
            return AgentPageResult.Failed
        }
    return AgentPageResult.Ready(
        agents = parsed.items.mapNotNull { item -> item.toAgent() },
        nextCursor = parsed.nextCursor?.takeIf { value -> value.isNotBlank() },
    )
}

fun agentPageFromTransportFailure(): AgentPageResult = AgentPageResult.Failed

private fun AgentItem.toAgent(): ListedAgent? {
    val agentId = id?.takeIf { value -> value.isNotBlank() } ?: return null
    val agentName = name?.takeIf { value -> value.isNotBlank() } ?: return null
    val agentStatus =
        when (status) {
            "ACTIVE" -> AgentStatus.Active
            "IDLE" -> AgentStatus.Idle
            else -> return null
        }
    return ListedAgent(
        id = agentId,
        name = agentName,
        status = agentStatus,
        updatedAt = parseInstant(updatedAt) ?: parseInstant(createdAt),
    )
}

private fun parseInstant(value: String?): Instant? {
    if (value.isNullOrBlank()) {
        return null
    }
    return try {
        Instant.parse(value)
    } catch (error: DateTimeParseException) {
        null
    }
}
