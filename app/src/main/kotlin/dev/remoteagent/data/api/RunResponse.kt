package dev.remoteagent.data.api

import dev.remoteagent.application.AgentRead
import dev.remoteagent.application.AgentSnapshot
import dev.remoteagent.application.CancelOutcome
import dev.remoteagent.application.FollowOutcome
import dev.remoteagent.application.RunRead
import dev.remoteagent.application.RunSnapshot
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

private val bodyJson =
    Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

private val jsonType = "application/json".toMediaType()

fun agentRequest(
    secret: String,
    agentId: String,
): Request = get(secret, "https://api.cursor.com/v1/agents/$agentId")

fun runRequest(
    secret: String,
    agentId: String,
    runId: String,
): Request = get(secret, "https://api.cursor.com/v1/agents/$agentId/runs/$runId")

fun streamRequest(
    secret: String,
    agentId: String,
    runId: String,
    lastEventId: String?,
): Request {
    val builder =
        Request
            .Builder()
            .url("https://api.cursor.com/v1/agents/$agentId/runs/$runId/stream".toHttpUrl())
            .header("Authorization", "Bearer $secret")
            .header("Accept", "text/event-stream")
    if (lastEventId != null) {
        builder.header("Last-Event-ID", lastEventId)
    }
    return builder.get().build()
}

fun followJson(prompt: String): String = bodyJson.encodeToString(FollowBody(prompt = PromptText(prompt)))

fun followRequest(
    secret: String,
    agentId: String,
    prompt: String,
): Request =
    Request
        .Builder()
        .url("https://api.cursor.com/v1/agents/$agentId/runs".toHttpUrl())
        .header("Authorization", "Bearer $secret")
        .post(followJson(prompt).toRequestBody(jsonType))
        .build()

fun cancelRequest(
    secret: String,
    agentId: String,
    runId: String,
): Request =
    Request
        .Builder()
        .url("https://api.cursor.com/v1/agents/$agentId/runs/$runId/cancel".toHttpUrl())
        .header("Authorization", "Bearer $secret")
        .post(ByteArray(0).toRequestBody(null))
        .build()

fun agentFrom(
    status: Int,
    body: String,
): AgentRead {
    if (status != 200) {
        return AgentRead.Failed
    }
    val parsed =
        try {
            bodyJson.decodeFromString<AgentBody>(body)
        } catch (error: SerializationException) {
            return AgentRead.Failed
        }
    val name = parsed.name?.takeIf { value -> value.isNotBlank() } ?: return AgentRead.Failed
    val repo = parsed.repos.firstOrNull()
    return AgentRead.Ready(
        AgentSnapshot(
            name = name,
            webUrl = parsed.url?.takeIf { value -> value.isNotBlank() },
            latestRunId = parsed.latestRunId?.takeIf { value -> value.isNotBlank() },
            repositoryUrl = repo?.url?.takeIf { value -> value.isNotBlank() },
            startingRef = repo?.startingRef?.takeIf { value -> value.isNotBlank() },
        ),
    )
}

fun runFrom(
    status: Int,
    body: String,
): RunRead {
    if (status != 200) {
        return RunRead.Failed
    }
    val parsed =
        try {
            bodyJson.decodeFromString<RunBody>(body)
        } catch (error: SerializationException) {
            return RunRead.Failed
        }
    val id = parsed.id?.takeIf { value -> value.isNotBlank() } ?: return RunRead.Failed
    val runStatus = parsed.status?.takeIf { value -> value.isNotBlank() } ?: return RunRead.Failed
    val branch = parsed.git?.branches?.firstOrNull()
    return RunRead.Ready(
        RunSnapshot(
            id = id,
            status = runStatus,
            result = parsed.result?.takeIf { value -> value.isNotBlank() },
            durationMs = parsed.durationMs,
            branch = branch?.branch?.takeIf { value -> value.isNotBlank() },
            pullRequest = branch?.prUrl?.takeIf { value -> value.isNotBlank() },
        ),
    )
}

fun followFrom(
    status: Int,
    body: String,
    retryAfter: String?,
    rateLimitReset: String?,
): FollowOutcome {
    if (status == 200 || status == 201) {
        val parsed =
            try {
                bodyJson.decodeFromString<FollowResponseBody>(body)
            } catch (error: SerializationException) {
                return FollowOutcome.Transport
            }
        val id = parsed.run.id?.takeIf { value -> value.isNotBlank() } ?: return FollowOutcome.Transport
        val runStatus = parsed.run.status?.takeIf { value -> value.isNotBlank() } ?: return FollowOutcome.Transport
        return FollowOutcome.Started(runId = id, status = runStatus)
    }
    return FollowOutcome.Rejected(
        status = status,
        code = errorCode(body),
        retryAfterSeconds = retryAfter?.toLongOrNull(),
        resetEpochSeconds = rateLimitReset?.toLongOrNull(),
    )
}

fun cancelFrom(
    status: Int,
    body: String,
    retryAfter: String?,
    rateLimitReset: String?,
): CancelOutcome {
    if (status == 200 || status == 201) {
        return CancelOutcome.Cancelled
    }
    return CancelOutcome.Rejected(
        status = status,
        code = errorCode(body),
        retryAfterSeconds = retryAfter?.toLongOrNull(),
        resetEpochSeconds = rateLimitReset?.toLongOrNull(),
    )
}

fun errorCode(body: String): String? =
    try {
        bodyJson.decodeFromString<ErrorBody>(body).error?.code
    } catch (error: SerializationException) {
        null
    }

private fun get(
    secret: String,
    url: String,
): Request =
    Request
        .Builder()
        .url(url.toHttpUrl())
        .header("Authorization", "Bearer $secret")
        .get()
        .build()

@Serializable
private data class AgentBody(
    val name: String? = null,
    val url: String? = null,
    val latestRunId: String? = null,
    val repos: List<RepoRefBody> = emptyList(),
)

@Serializable
private data class RepoRefBody(
    val url: String? = null,
    val startingRef: String? = null,
)

@Serializable
private data class RunBody(
    val id: String? = null,
    val status: String? = null,
    val result: String? = null,
    val durationMs: Long? = null,
    val git: GitBranchesBody? = null,
)

@Serializable
private data class GitBranchesBody(
    val branches: List<GitBranchRef> = emptyList(),
)

@Serializable
private data class GitBranchRef(
    val branch: String? = null,
    val prUrl: String? = null,
)

@Serializable
private data class FollowBody(
    val prompt: PromptText,
)

@Serializable
private data class PromptText(
    val text: String,
)

@Serializable
private data class FollowResponseBody(
    val run: FollowRunBody = FollowRunBody(),
)

@Serializable
private data class FollowRunBody(
    val id: String? = null,
    val status: String? = null,
)

@Serializable
private data class ErrorBody(
    val error: ErrorCodeBody? = null,
)

@Serializable
private data class ErrorCodeBody(
    val code: String? = null,
)
