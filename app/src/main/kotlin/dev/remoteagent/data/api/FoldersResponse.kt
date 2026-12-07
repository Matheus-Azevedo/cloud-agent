package dev.remoteagent.data.api

import dev.remoteagent.application.FolderRead
import dev.remoteagent.application.LocalRunOutcome
import dev.remoteagent.application.Transcript
import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.Folder
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

private val foldersJson = Json { ignoreUnknownKeys = true }
private val jsonType = "application/json".toMediaType()

@Serializable
private class FoldersBody(
    val folders: List<FolderBody> = emptyList(),
)

@Serializable
private class FolderBody(
    val name: String = "",
    val path: String = "",
)

@Serializable
private class OpenRunBody(
    val folder: String,
    val prompt: String,
)

@Serializable
private class OpenedRunBody(
    val agentId: String = "",
    val runId: String = "",
)

@Serializable
private class ContinueBody(
    val prompt: String,
)

@Serializable
private class ConversationsBody(
    val conversations: List<ConversationBody> = emptyList(),
)

@Serializable
private class ConversationBody(
    val agentId: String = "",
    val runId: String = "",
    val folder: String = "",
    val status: String = "",
)

@Serializable
private class TranscriptLineBody(
    val kind: String = "",
    val text: String = "",
    val name: String = "",
    val state: String = "",
)

fun foldersRequest(
    secret: String,
    address: String,
): Request? {
    val url = endpoint(address, "pastas") ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun openRunRequest(
    secret: String,
    address: String,
    folder: String,
    prompt: String,
): Request? {
    val url = endpoint(address, "runs") ?: return null
    val body = foldersJson.encodeToString(OpenRunBody(folder = folder, prompt = prompt))
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .post(body.toRequestBody(jsonType))
        .build()
}

fun foldersFrom(
    status: Int,
    body: String,
): FolderRead {
    if (status != 200) {
        return FolderRead.Unreachable
    }
    val parsed =
        try {
            foldersJson.decodeFromString<FoldersBody>(body)
        } catch (error: IllegalArgumentException) {
            return FolderRead.Unreachable
        }
    val folders =
        parsed.folders.mapNotNull { item ->
            if (item.name.isBlank() || item.path.isBlank()) {
                null
            } else {
                Folder(name = item.name, path = item.path)
            }
        }
    if (folders.isEmpty()) {
        return FolderRead.Empty
    }
    return FolderRead.Ready(folders)
}

fun localRunFrom(
    status: Int,
    body: String,
): LocalRunOutcome =
    when (status) {
        201 -> {
            openedFrom(body)
        }

        400 -> {
            LocalRunOutcome.NeedPrompt
        }

        404 -> {
            LocalRunOutcome.MissingFolder
        }

        409 -> {
            LocalRunOutcome.NoPlatformKey
        }

        502 -> {
            LocalRunOutcome.NotStarted
        }

        else -> {
            LocalRunOutcome.Unreachable
        }
    }

private fun openedFrom(body: String): LocalRunOutcome {
    val opened =
        try {
            foldersJson.decodeFromString<OpenedRunBody>(body)
        } catch (error: IllegalArgumentException) {
            return LocalRunOutcome.Unreachable
        }
    if (opened.agentId.isBlank() || opened.runId.isBlank()) {
        return LocalRunOutcome.Unreachable
    }
    return LocalRunOutcome.Opened(opened.agentId, opened.runId)
}

fun conversationsRequest(
    secret: String,
    address: String,
): Request? {
    val url = endpoint(address, "conversas") ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun conversationsFrom(
    status: Int,
    body: String,
): List<Conversation> {
    if (status != 200) {
        return emptyList()
    }
    val parsed =
        try {
            foldersJson.decodeFromString<ConversationsBody>(body)
        } catch (error: IllegalArgumentException) {
            return emptyList()
        }
    return parsed.conversations.mapNotNull { item ->
        if (item.agentId.isBlank() || item.runId.isBlank() || item.folder.isBlank()) {
            null
        } else {
            Conversation(item.agentId, item.runId, item.folder, item.status)
        }
    }
}

fun followRequest(
    secret: String,
    address: String,
    agentId: String,
    runId: String,
): Request? {
    val url = endpoint(address, "runs/$agentId/$runId") ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun transcriptFrom(
    status: Int,
    body: String,
): Transcript {
    if (status != 200) {
        return Transcript(emptyList(), "", false)
    }
    val lines =
        body
            .lineSequence()
            .filter { line -> line.isNotBlank() }
            .mapNotNull { line ->
                val parsed =
                    try {
                        foldersJson.decodeFromString<TranscriptLineBody>(line)
                    } catch (error: IllegalArgumentException) {
                        return@mapNotNull null
                    }
                ConversationLine(parsed.kind, parsed.text, parsed.name, parsed.state)
            }.toList()
    val state = lines.lastOrNull { line -> line.kind == "status" }?.state.orEmpty()
    return Transcript(lines, state, true)
}

fun continueRequest(
    secret: String,
    address: String,
    agentId: String,
    prompt: String,
): Request? {
    val url = endpoint(address, "runs/$agentId") ?: return null
    val body = foldersJson.encodeToString(ContinueBody(prompt))
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .post(body.toRequestBody(jsonType))
        .build()
}

fun continueFrom(
    status: Int,
    body: String,
): LocalRunOutcome =
    when (status) {
        201 -> openedFrom(body)
        400 -> LocalRunOutcome.NeedPrompt
        404 -> LocalRunOutcome.MissingFolder
        409 -> LocalRunOutcome.Busy
        502 -> LocalRunOutcome.NotStarted
        else -> LocalRunOutcome.Unreachable
    }

private fun endpoint(
    address: String,
    path: String,
): okhttp3.HttpUrl? {
    val base = address.trim().trimEnd('/')
    return "$base/$path".toHttpUrlOrNull()
}
