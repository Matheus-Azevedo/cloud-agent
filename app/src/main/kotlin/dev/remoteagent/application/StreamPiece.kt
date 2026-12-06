package dev.remoteagent.application

import dev.remoteagent.domain.SseEvent
import dev.remoteagent.domain.ToolLine
import dev.remoteagent.domain.toolBadge
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val pieceJson =
    Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

sealed class StreamPiece {
    data class Assistant(
        val text: String,
    ) : StreamPiece()

    data class Tool(
        val line: ToolLine,
    ) : StreamPiece()

    data class Result(
        val status: String,
        val text: String?,
        val durationMs: Long?,
        val branch: String?,
        val pullRequest: String?,
    ) : StreamPiece()

    data class Status(
        val status: String,
    ) : StreamPiece()

    data object Ignored : StreamPiece()
}

fun streamPiece(event: SseEvent): StreamPiece =
    when (event.name) {
        "assistant" -> {
            val text = decode<AssistantBody>(event.data)?.text ?: return StreamPiece.Ignored
            StreamPiece.Assistant(text)
        }

        "tool_call" -> {
            val body = decode<ToolBody>(event.data) ?: return StreamPiece.Ignored
            val callId = body.callId ?: return StreamPiece.Ignored
            val name = body.name ?: return StreamPiece.Ignored
            val badge = body.status?.let { toolBadge(it) } ?: return StreamPiece.Ignored
            StreamPiece.Tool(ToolLine(callId = callId, name = name, badge = badge))
        }

        "result" -> {
            val body = decode<ResultBody>(event.data) ?: return StreamPiece.Ignored
            val status = body.status ?: return StreamPiece.Ignored
            val branch = body.git?.branches?.firstOrNull()
            StreamPiece.Result(
                status = status,
                text = body.text,
                durationMs = body.durationMs,
                branch = branch?.branch,
                pullRequest = branch?.prUrl,
            )
        }

        "status" -> {
            val status = decode<StatusBody>(event.data)?.status ?: return StreamPiece.Ignored
            StreamPiece.Status(status)
        }

        else -> {
            StreamPiece.Ignored
        }
    }

private inline fun <reified T> decode(data: String): T? =
    try {
        pieceJson.decodeFromString<T>(data)
    } catch (error: kotlinx.serialization.SerializationException) {
        null
    }

@Serializable
private data class AssistantBody(
    val text: String? = null,
)

@Serializable
private data class ToolBody(
    val callId: String? = null,
    val name: String? = null,
    val status: String? = null,
)

@Serializable
private data class ResultBody(
    val status: String? = null,
    val text: String? = null,
    val durationMs: Long? = null,
    val git: GitBody? = null,
)

@Serializable
private data class GitBody(
    val branches: List<GitBranchBody> = emptyList(),
)

@Serializable
private data class GitBranchBody(
    val branch: String? = null,
    val prUrl: String? = null,
)

@Serializable
private data class StatusBody(
    val status: String? = null,
)
