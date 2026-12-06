package dev.remoteagent.application

data class AgentSnapshot(
    val name: String,
    val webUrl: String?,
    val latestRunId: String?,
    val repositoryUrl: String?,
    val startingRef: String?,
)

data class RunSnapshot(
    val id: String,
    val status: String,
    val result: String?,
    val durationMs: Long?,
    val branch: String?,
    val pullRequest: String?,
)

sealed class AgentRead {
    data class Ready(
        val agent: AgentSnapshot,
    ) : AgentRead()

    data object Failed : AgentRead()
}

sealed class RunRead {
    data class Ready(
        val run: RunSnapshot,
    ) : RunRead()

    data object Failed : RunRead()
}

sealed class FollowOutcome {
    data class Started(
        val runId: String,
        val status: String,
    ) : FollowOutcome()

    data class Rejected(
        val status: Int,
        val code: String?,
        val retryAfterSeconds: Long?,
        val resetEpochSeconds: Long?,
    ) : FollowOutcome()

    data object Transport : FollowOutcome()
}

sealed class CancelOutcome {
    data object Cancelled : CancelOutcome()

    data class Rejected(
        val status: Int,
        val code: String?,
        val retryAfterSeconds: Long?,
        val resetEpochSeconds: Long?,
    ) : CancelOutcome()

    data object Transport : CancelOutcome()
}

sealed class StreamEnd {
    data class Status(
        val status: Int,
        val code: String?,
    ) : StreamEnd()

    data object Transport : StreamEnd()

    data object Completed : StreamEnd()
}

data class StreamStep(
    val form: RunForm,
    val again: Boolean,
)

interface RunCatalog {
    fun agent(
        secret: String,
        agentId: String,
    ): AgentRead

    fun run(
        secret: String,
        agentId: String,
        runId: String,
    ): RunRead

    fun follow(
        secret: String,
        agentId: String,
        prompt: String,
    ): FollowOutcome

    fun cancel(
        secret: String,
        agentId: String,
        runId: String,
    ): CancelOutcome

    fun close()
}
