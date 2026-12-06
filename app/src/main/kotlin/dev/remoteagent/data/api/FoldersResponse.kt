package dev.remoteagent.data.api

import dev.remoteagent.application.FolderRead
import dev.remoteagent.application.LocalRunOutcome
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
            if (openedAgentId(body).isBlank()) {
                LocalRunOutcome.Unreachable
            } else {
                LocalRunOutcome.Opened
            }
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

private fun openedAgentId(body: String): String =
    try {
        foldersJson.decodeFromString<OpenedRunBody>(body).agentId
    } catch (error: IllegalArgumentException) {
        ""
    }

private fun endpoint(
    address: String,
    path: String,
): okhttp3.HttpUrl? {
    val base = address.trim().trimEnd('/')
    return "$base/$path".toHttpUrlOrNull()
}
