package dev.remoteagent.data.api

import dev.remoteagent.application.FolderRead
import dev.remoteagent.application.LocalCancel
import dev.remoteagent.application.LocalModels
import dev.remoteagent.application.LocalRunOutcome
import dev.remoteagent.application.ModelChoice
import dev.remoteagent.application.ModelParamSelection
import dev.remoteagent.application.ModelParameter
import dev.remoteagent.application.ModelParameterValue
import dev.remoteagent.application.Notices
import dev.remoteagent.application.PermissionRead
import dev.remoteagent.application.QuestionOutcome
import dev.remoteagent.application.QuestionRead
import dev.remoteagent.application.Transcript
import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.Directory
import dev.remoteagent.domain.Folder
import dev.remoteagent.domain.FolderCommand
import dev.remoteagent.domain.OptionDetail
import dev.remoteagent.domain.Permission
import dev.remoteagent.domain.Question
import dev.remoteagent.domain.QuestionItem
import dev.remoteagent.domain.machineAddress
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

private val foldersJson = Json { ignoreUnknownKeys = true }

/** O computador não oferece a conexão cifrada ou pede uma mais nova. */
const val OUTDATED: Int = 426

private const val MAX_MESSAGE = 200
private val jsonType = "application/json".toMediaType()

@Serializable
private class FoldersBody(
    val folders: List<FolderBody> = emptyList(),
)

@Serializable
private class FolderBody(
    val name: String = "",
    val path: String = "",
    val id: String? = null,
    val provider: String? = null,
    val account: String? = null,
    val accountName: String? = null,
    val color: String? = null,
    val dirs: List<DirectoryBody>? = null,
    val canSend: Boolean? = null,
)

@Serializable
private class DirectoryBody(
    val name: String = "",
    val path: String = "",
)

@Serializable
private class OpenRunBody(
    val folder: String,
    val prompt: String,
    val sendId: String,
)

@Serializable
private class OpenedRunBody(
    val agentId: String = "",
    val runId: String = "",
)

@Serializable
private class ContinueBody(
    val prompt: String,
    val sendId: String,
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
    val space: String? = null,
    val title: String? = null,
    val updatedAt: String? = null,
    val account: String? = null,
    val open: Boolean? = null,
)

@Serializable
private class TranscriptLineBody(
    val kind: String = "",
    val text: String = "",
    val message: String = "",
    val name: String = "",
    val state: String = "",
)

@Serializable
private class CommandsBody(
    val commands: List<CommandBody> = emptyList(),
)

@Serializable
private class CommandBody(
    val name: String = "",
    val description: String = "",
)

fun commandsRequest(
    secret: String,
    address: String,
    folder: String,
): Request? {
    val url = endpoint(address, "comandos")?.newBuilder()?.addQueryParameter("pasta", folder)?.build() ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun commandsFrom(
    status: Int,
    body: String,
): List<FolderCommand> {
    if (status != 200) {
        return emptyList()
    }
    val parsed =
        try {
            foldersJson.decodeFromString<CommandsBody>(body)
        } catch (error: IllegalArgumentException) {
            return emptyList()
        }
    return parsed.commands
        .filter { command -> command.name.isNotBlank() }
        .map { command -> FolderCommand(command.name, command.description) }
}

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
    sendId: String,
): Request? {
    val url = endpoint(address, "runs") ?: return null
    val body = foldersJson.encodeToString(OpenRunBody(folder = folder, prompt = prompt, sendId = sendId))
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
    if (status == 401) {
        return FolderRead.Refused
    }
    // `204` é o `workspace-agent` anterior à versão 1. `404` com este código é um que já não tem a versão 1.
    if (status == OUTDATED || status == 204 || errorFrom(body)?.code == "route_not_found") {
        return FolderRead.Outdated
    }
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
                Folder(
                    name = item.name,
                    path = item.path,
                    id = item.id.present(),
                    provider = item.provider.present(),
                    account = item.account.present(),
                    accountName = item.accountName.present(),
                    color = item.color.present(),
                    dirs =
                        item.dirs
                            .orEmpty()
                            .filter { dir -> dir.name.isNotBlank() && dir.path.isNotBlank() }
                            .map { dir -> Directory(dir.name, dir.path) },
                    canSend = item.canSend,
                )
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

        401 -> {
            LocalRunOutcome.Told(Notices.REFUSED)
        }

        404 -> {
            LocalRunOutcome.MissingFolder
        }

        409 -> {
            refusalFrom(body) ?: LocalRunOutcome.NoPlatformKey
        }

        502 -> {
            refusalFrom(body) ?: LocalRunOutcome.NotStarted
        }

        else -> {
            refusalFrom(body) ?: LocalRunOutcome.Unreachable
        }
    }

class ApiError(
    val code: String,
    val message: String,
)

@Serializable
private class ErrorEnvelope(
    val error: ErrorBody = ErrorBody(),
)

@Serializable
private class ErrorBody(
    val code: String = "",
    val message: String = "",
)

/** O erro da versão 1. O app decide pelo código e mostra o texto do computador quando não tem frase própria. */
fun errorFrom(body: String): ApiError? {
    val error =
        try {
            foldersJson.decodeFromString<ErrorEnvelope>(body).error
        } catch (error: IllegalArgumentException) {
            return null
        }
    return ApiError(error.code, error.message.trim().take(MAX_MESSAGE)).takeIf { item -> item.code.isNotBlank() }
}

private fun refusalFrom(body: String): LocalRunOutcome? {
    val error = errorFrom(body) ?: return null
    return when (error.code) {
        "read_only" -> LocalRunOutcome.ReadOnly
        "no_key" -> LocalRunOutcome.NoPlatformKey
        "busy" -> LocalRunOutcome.Busy
        "run_not_started" -> LocalRunOutcome.NotStarted
        else -> error.message.present()?.let(LocalRunOutcome::Told)
    }
}

private fun String?.present(): String? = this?.takeIf { value -> value.isNotBlank() }

private fun String?.instant(): Instant? =
    try {
        present()?.let { value -> OffsetDateTime.parse(value).toInstant() }
    } catch (error: DateTimeParseException) {
        null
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
): List<Conversation>? {
    if (status != 200) {
        return null
    }
    val parsed =
        try {
            foldersJson.decodeFromString<ConversationsBody>(body)
        } catch (error: IllegalArgumentException) {
            return null
        }
    return parsed.conversations.mapNotNull { item ->
        if (item.agentId.isBlank() || item.runId.isBlank() || item.folder.isBlank()) {
            null
        } else {
            Conversation(
                agentId = item.agentId,
                runId = item.runId,
                folder = item.folder,
                status = item.status,
                space = item.space.present(),
                title = item.title.present(),
                updatedAt = item.updatedAt.instant(),
                account = item.account.present(),
                open = item.open,
            )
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
                ConversationLine(parsed.kind, parsed.text.ifBlank { parsed.message }, parsed.name, parsed.state)
            }.toList()
    val state = lines.lastOrNull { line -> line.kind == "status" }?.state.orEmpty()
    return Transcript(lines, state, true)
}

fun continueRequest(
    secret: String,
    address: String,
    agentId: String,
    prompt: String,
    sendId: String,
): Request? {
    val url = endpoint(address, "runs/$agentId") ?: return null
    val body = foldersJson.encodeToString(ContinueBody(prompt, sendId))
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .post(body.toRequestBody(jsonType))
        .build()
}

fun cancelRequest(
    secret: String,
    address: String,
    agentId: String,
    runId: String,
): Request? {
    val url = endpoint(address, "runs/$agentId/$runId/cancel") ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .post("".toRequestBody(jsonType))
        .build()
}

fun cancelFrom(status: Int): LocalCancel =
    when (status) {
        200 -> LocalCancel.Cancelled
        404 -> LocalCancel.Missing
        409 -> LocalCancel.NotRunning
        else -> LocalCancel.Unreachable
    }

fun continueFrom(
    status: Int,
    body: String,
): LocalRunOutcome =
    when (status) {
        201 -> openedFrom(body)
        400 -> LocalRunOutcome.NeedPrompt
        401 -> LocalRunOutcome.Told(Notices.REFUSED)
        404 -> LocalRunOutcome.MissingFolder
        409 -> refusalFrom(body) ?: LocalRunOutcome.Busy
        502 -> refusalFrom(body) ?: LocalRunOutcome.NotStarted
        else -> refusalFrom(body) ?: LocalRunOutcome.Unreachable
    }

@Serializable
private class QuestionBody(
    val id: String = "",
    val title: String = "",
    val questions: List<QuestionItemBody> = emptyList(),
)

@Serializable
private class QuestionItemBody(
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val multiple: Boolean = false,
    val details: List<OptionDetailBody> = emptyList(),
) {
    /** Tamanho diferente descarta tudo: uma descrição nunca cai na opção errada. */
    fun item(): QuestionItem =
        QuestionItem(
            prompt = prompt,
            options = options,
            multiple = multiple,
            details =
                details
                    .takeIf { list -> list.size == options.size }
                    .orEmpty()
                    .map { detail -> OptionDetail(detail.description, detail.recommended) },
        )
}

@Serializable
private class OptionDetailBody(
    val description: String = "",
    val recommended: Boolean = false,
)

@Serializable
private class AnswerBody(
    val id: String,
    val answers: List<String>,
)

@Serializable
private class SkipBody(
    val id: String,
    val skip: Boolean,
)

fun questionRequest(
    secret: String,
    address: String,
    agentId: String,
): Request? {
    val url = endpoint(address, "runs/$agentId/pergunta") ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun questionFrom(
    status: Int,
    body: String,
): QuestionRead {
    if (status == 204) {
        return QuestionRead.None
    }
    if (status == 404) {
        return QuestionRead.Unsupported
    }
    if (status != 200) {
        return QuestionRead.Unreachable
    }
    val parsed =
        try {
            foldersJson.decodeFromString<QuestionBody>(body)
        } catch (error: IllegalArgumentException) {
            return QuestionRead.Unreachable
        }
    if (parsed.id.isBlank() || parsed.questions.isEmpty()) {
        return QuestionRead.None
    }
    return QuestionRead.Pending(
        Question(
            id = parsed.id,
            title = parsed.title,
            items = parsed.questions.map { body -> body.item() },
        ),
    )
}

fun answerRequest(
    secret: String,
    address: String,
    agentId: String,
    questionId: String,
    answers: List<String>?,
): Request? {
    val url = endpoint(address, "runs/$agentId/pergunta") ?: return null
    val body =
        if (answers == null) {
            foldersJson.encodeToString(SkipBody(questionId, skip = true))
        } else {
            foldersJson.encodeToString(AnswerBody(questionId, answers))
        }
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .post(body.toRequestBody(jsonType))
        .build()
}

fun answerFrom(status: Int): QuestionOutcome =
    when (status) {
        200 -> QuestionOutcome.Accepted
        400 -> QuestionOutcome.Incomplete
        409 -> QuestionOutcome.Late
        else -> QuestionOutcome.Unreachable
    }

@Serializable
private class PermissionBody(
    val id: String = "",
    val title: String = "",
    val where: String = "",
    val preview: String = "",
    val truncated: Boolean = false,
)

@Serializable
private class AllowBody(
    val id: String,
    val allow: Boolean,
)

fun permissionRequest(
    secret: String,
    address: String,
    agentId: String,
): Request? {
    val url = endpoint(address, "runs/$agentId/permissao") ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun permissionFrom(
    status: Int,
    body: String,
): PermissionRead {
    // `404` é um computador que ainda não tem a rota.
    if (status == 204 || status == 404) {
        return PermissionRead.None
    }
    if (status != 200) {
        return PermissionRead.Unreachable
    }
    val parsed =
        try {
            foldersJson.decodeFromString<PermissionBody>(body)
        } catch (error: IllegalArgumentException) {
            return PermissionRead.Unreachable
        }
    if (parsed.id.isBlank() || parsed.title.isBlank()) {
        return PermissionRead.None
    }
    return PermissionRead.Pending(
        Permission(parsed.id, parsed.title, parsed.where, parsed.preview, parsed.truncated),
    )
}

fun allowRequest(
    secret: String,
    address: String,
    agentId: String,
    permissionId: String,
    allow: Boolean,
): Request? {
    val url = endpoint(address, "runs/$agentId/permissao") ?: return null
    val body = foldersJson.encodeToString(AllowBody(permissionId, allow))
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .post(body.toRequestBody(jsonType))
        .build()
}

@Serializable
private class LocalModelsBody(
    val failed: Boolean = false,
    val models: List<LocalModelBody> = emptyList(),
    val choice: LocalChoiceBody = LocalChoiceBody(),
)

@Serializable
private class LocalModelBody(
    val id: String = "",
    val displayName: String = "",
    val parameters: List<LocalParameterBody> = emptyList(),
)

@Serializable
private class LocalParameterBody(
    val id: String = "",
    val displayName: String = "",
    val defaultValue: String = "",
    val values: List<LocalValueBody> = emptyList(),
)

@Serializable
private class LocalValueBody(
    val value: String = "",
    val displayName: String = "",
)

@Serializable
private class LocalChoiceBody(
    val id: String = "auto",
    val params: List<LocalParamBody> = emptyList(),
)

@Serializable
private class LocalParamBody(
    val id: String = "",
    val value: String = "",
)

@Serializable
private class SaveModelBody(
    val id: String,
    val params: List<LocalParamBody>,
)

fun localModelsRequest(
    secret: String,
    address: String,
): Request? {
    val url = endpoint(address, "modelos") ?: return null
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .get()
        .build()
}

fun saveModelRequest(
    secret: String,
    address: String,
    modelId: String?,
    params: List<ModelParamSelection>,
): Request? {
    val url = endpoint(address, "modelos") ?: return null
    val body =
        foldersJson.encodeToString(
            SaveModelBody(
                id = modelId ?: "auto",
                params = params.map { item -> LocalParamBody(item.id, item.value) },
            ),
        )
    return Request
        .Builder()
        .url(url)
        .header("Authorization", "Bearer $secret")
        .post(body.toRequestBody(jsonType))
        .build()
}

fun localModelsFrom(
    status: Int,
    body: String,
): LocalModels {
    if (status == 409) {
        return LocalModels.NoKey
    }
    if (status != 200) {
        return LocalModels.Unreachable
    }
    val parsed =
        try {
            foldersJson.decodeFromString<LocalModelsBody>(body)
        } catch (error: IllegalArgumentException) {
            return LocalModels.Unreachable
        }
    val models =
        parsed.models
            .filter { model -> model.id.isNotBlank() }
            .map { model ->
                ModelChoice(
                    id = model.id,
                    displayName = model.displayName.ifBlank { model.id },
                    parameters =
                        model.parameters.map { param ->
                            ModelParameter(
                                id = param.id,
                                displayName = param.displayName.ifBlank { param.id },
                                values =
                                    param.values.map { item ->
                                        ModelParameterValue(item.value, item.displayName.ifBlank { item.value })
                                    },
                                defaultValue = param.defaultValue,
                            )
                        },
                )
            }
    val selected = parsed.choice.id.takeUnless { id -> id.isBlank() || id == "auto" }
    val params = parsed.choice.params.map { item -> ModelParamSelection(item.id, item.value) }
    return LocalModels.Ready(models, selected, params, parsed.failed)
}

private fun endpoint(
    address: String,
    path: String,
): okhttp3.HttpUrl? = "${machineAddress(address)}/v1/$path".toHttpUrlOrNull()
