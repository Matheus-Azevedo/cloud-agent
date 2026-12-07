package dev.remoteagent.data.api

import dev.remoteagent.application.CreateCommand
import dev.remoteagent.application.CreateOutcome
import dev.remoteagent.application.ModelChoice
import dev.remoteagent.application.ModelParameter
import dev.remoteagent.application.ModelParameterValue
import dev.remoteagent.application.ModelResult
import dev.remoteagent.application.RepositoryResult
import dev.remoteagent.domain.ListedRepository
import dev.remoteagent.domain.repositoryLabel
import kotlinx.serialization.SerialName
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

@Serializable
private data class CreateBody(
    val prompt: PromptBody,
    val repos: List<RepoBody>,
    val model: ModelBody? = null,
    @SerialName("autoCreatePR")
    val autoCreatePr: Boolean,
)

@Serializable
private data class PromptBody(
    val text: String,
)

@Serializable
private data class RepoBody(
    val url: String,
    val startingRef: String? = null,
)

@Serializable
private data class ModelBody(
    val id: String,
    val params: List<ModelParamBody>? = null,
)

@Serializable
private data class ModelParamBody(
    val id: String,
    val value: String,
)

@Serializable
private data class CreatedBody(
    val agent: CreatedAgentBody = CreatedAgentBody(),
    val run: CreatedRunBody = CreatedRunBody(),
)

@Serializable
private data class CreatedAgentBody(
    val id: String? = null,
    val name: String? = null,
    val url: String? = null,
    val repos: List<RepoBody> = emptyList(),
)

@Serializable
private data class CreatedRunBody(
    val status: String? = null,
)

@Serializable
private data class ErrorEnvelope(
    val error: ErrorCode? = null,
)

@Serializable
private data class ErrorCode(
    val code: String? = null,
)

@Serializable
private data class RepositoriesBody(
    val items: List<RepositoryItem> = emptyList(),
)

@Serializable
private data class RepositoryItem(
    val url: String? = null,
)

@Serializable
private data class ModelsBody(
    val items: List<ModelItem> = emptyList(),
)

@Serializable
private data class ModelItem(
    val id: String? = null,
    val displayName: String? = null,
    val parameters: List<ModelParameterItem> = emptyList(),
    val variants: List<ModelVariantItem> = emptyList(),
)

@Serializable
private data class ModelParameterItem(
    val id: String? = null,
    val displayName: String? = null,
    val values: List<ModelValueItem> = emptyList(),
)

@Serializable
private data class ModelValueItem(
    val value: String? = null,
    val displayName: String? = null,
)

@Serializable
private data class ModelVariantItem(
    val isDefault: Boolean = false,
    val params: List<ModelVariantParamItem> = emptyList(),
)

@Serializable
private data class ModelVariantParamItem(
    val id: String? = null,
    val value: String? = null,
)

fun createJson(command: CreateCommand): String =
    bodyJson.encodeToString(
        CreateBody(
            prompt = PromptBody(command.prompt),
            repos =
                listOf(
                    RepoBody(
                        url = command.repositoryUrl,
                        startingRef = command.startingRef,
                    ),
                ),
            model =
                command.modelId?.let { id ->
                    val params = command.modelParams.map { item -> ModelParamBody(item.id, item.value) }
                    ModelBody(id = id, params = params.ifEmpty { null })
                },
            autoCreatePr = command.autoCreatePr,
        ),
    )

fun createRequest(
    secret: String,
    command: CreateCommand,
): Request =
    Request
        .Builder()
        .url("https://api.cursor.com/v1/agents".toHttpUrl())
        .header("Authorization", "Bearer $secret")
        .post(createJson(command).toRequestBody(jsonType))
        .build()

fun repositoriesRequest(secret: String): Request = get(secret, "https://api.cursor.com/v1/repositories")

fun modelsRequest(secret: String): Request = get(secret, "https://api.cursor.com/v1/models")

fun repositoriesFrom(
    status: Int,
    body: String,
): RepositoryResult {
    if (status != 200) {
        return RepositoryResult.Failed
    }
    val parsed =
        try {
            bodyJson.decodeFromString<RepositoriesBody>(body)
        } catch (error: SerializationException) {
            return RepositoryResult.Failed
        }
    return RepositoryResult.Ready(
        items =
            parsed.items.mapNotNull { item ->
                val url = item.url?.takeIf { value -> value.isNotBlank() } ?: return@mapNotNull null
                ListedRepository(url = url, label = repositoryLabel(url))
            },
    )
}

fun modelsFrom(
    status: Int,
    body: String,
): ModelResult {
    if (status != 200) {
        return ModelResult.Failed
    }
    val parsed =
        try {
            bodyJson.decodeFromString<ModelsBody>(body)
        } catch (error: SerializationException) {
            return ModelResult.Failed
        }
    return ModelResult.Ready(
        models =
            parsed.items.mapNotNull { item ->
                val id = item.id?.takeIf { value -> value.isNotBlank() } ?: return@mapNotNull null
                val name = item.displayName?.takeIf { value -> value.isNotBlank() } ?: return@mapNotNull null
                ModelChoice(id = id, displayName = name, parameters = parametersOf(item))
            },
    )
}

fun createOutcome(
    status: Int,
    body: String,
    retryAfter: String?,
    rateLimitReset: String?,
    repositoryUrl: String,
): CreateOutcome {
    if (status == 200 || status == 201) {
        val parsed =
            try {
                bodyJson.decodeFromString<CreatedBody>(body)
            } catch (error: SerializationException) {
                return CreateOutcome.Transport
            }
        val agentId = parsed.agent.id?.takeIf { value -> value.isNotBlank() }
        val name = parsed.agent.name?.takeIf { value -> value.isNotBlank() }
        val webUrl = parsed.agent.url?.takeIf { value -> value.isNotBlank() }
        val runStatus = parsed.run.status?.takeIf { value -> value.isNotBlank() }
        if (agentId == null || name == null || webUrl == null || runStatus == null) {
            return CreateOutcome.Transport
        }
        val url =
            parsed.agent.repos
                .firstOrNull()
                ?.url
                ?.takeIf { value -> value.isNotBlank() } ?: repositoryUrl
        return CreateOutcome.Created(
            agentId = agentId,
            name = name,
            webUrl = webUrl,
            runStatus = runStatus,
            repositoryUrl = url,
        )
    }
    val code =
        try {
            bodyJson.decodeFromString<ErrorEnvelope>(body).error?.code
        } catch (error: SerializationException) {
            null
        }
    return CreateOutcome.Rejected(
        status = status,
        code = code,
        retryAfterSeconds = retryAfter?.toLongOrNull(),
        resetEpochSeconds = rateLimitReset?.toLongOrNull(),
    )
}

private fun parametersOf(item: ModelItem): List<ModelParameter> {
    val chosen = item.variants.firstOrNull { variant -> variant.isDefault }
    val pairs =
        chosen
            ?.params
            .orEmpty()
            .mapNotNull { param ->
                val id = param.id?.takeIf { value -> value.isNotBlank() } ?: return@mapNotNull null
                val value = param.value?.takeIf { text -> text.isNotBlank() } ?: return@mapNotNull null
                id to value
            }
    val defaults = pairs.toMap()
    return item.parameters.mapNotNull { param ->
        val id = param.id?.takeIf { value -> value.isNotBlank() } ?: return@mapNotNull null
        val values =
            param.values.mapNotNull { entry ->
                val raw = entry.value?.takeIf { value -> value.isNotBlank() } ?: return@mapNotNull null
                val name = entry.displayName?.takeIf { value -> value.isNotBlank() } ?: raw
                ModelParameterValue(value = raw, displayName = name)
            }
        if (values.isEmpty()) {
            return@mapNotNull null
        }
        val known = defaults[id]?.takeIf { candidate -> values.any { entry -> entry.value == candidate } }
        val fallback = known ?: values.first().value
        val name = param.displayName?.takeIf { value -> value.isNotBlank() } ?: id
        ModelParameter(id = id, displayName = name, values = values, defaultValue = fallback)
    }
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
