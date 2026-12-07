package dev.remoteagent.application

import dev.remoteagent.domain.ListedRepository

data class ModelParameterValue(
    val value: String,
    val displayName: String,
)

data class ModelParameter(
    val id: String,
    val displayName: String,
    val values: List<ModelParameterValue>,
    val defaultValue: String,
)

data class ModelParamSelection(
    val id: String,
    val value: String,
)

data class ModelChoice(
    val id: String,
    val displayName: String,
    val parameters: List<ModelParameter> = emptyList(),
)

data class CreateCommand(
    val repositoryUrl: String,
    val startingRef: String?,
    val prompt: String,
    val modelId: String?,
    val autoCreatePr: Boolean,
    val modelParams: List<ModelParamSelection> = emptyList(),
)

sealed class RepositoryResult {
    data class Ready(
        val items: List<ListedRepository>,
    ) : RepositoryResult()

    data object Failed : RepositoryResult()
}

sealed class ModelResult {
    data class Ready(
        val models: List<ModelChoice>,
    ) : ModelResult()

    data object Failed : ModelResult()
}

sealed class CreateOutcome {
    data class Created(
        val agentId: String,
        val name: String,
        val webUrl: String,
        val runStatus: String,
        val repositoryUrl: String,
    ) : CreateOutcome()

    data class Rejected(
        val status: Int,
        val code: String?,
        val retryAfterSeconds: Long?,
        val resetEpochSeconds: Long?,
    ) : CreateOutcome()

    data object Transport : CreateOutcome()
}

interface CreateCatalog {
    fun repositories(secret: String): RepositoryResult

    fun models(secret: String): ModelResult

    fun create(
        secret: String,
        command: CreateCommand,
    ): CreateOutcome
}

interface Elapsed {
    fun nowEpochSeconds(): Long

    fun waitMillis(millis: Long)
}

class SystemElapsed : Elapsed {
    override fun nowEpochSeconds(): Long = System.currentTimeMillis() / 1000

    override fun waitMillis(millis: Long) {
        if (millis > 0) {
            Thread.sleep(millis)
        }
    }
}
