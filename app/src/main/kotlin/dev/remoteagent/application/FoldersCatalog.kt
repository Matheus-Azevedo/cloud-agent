package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.Folder

sealed class FolderRead {
    data class Ready(
        val folders: List<Folder>,
    ) : FolderRead()

    data object Empty : FolderRead()

    data object Unreachable : FolderRead()
}

sealed class LocalRunOutcome {
    data class Opened(
        val agentId: String,
        val runId: String,
    ) : LocalRunOutcome()

    data object NeedPrompt : LocalRunOutcome()

    data object MissingFolder : LocalRunOutcome()

    data object NoPlatformKey : LocalRunOutcome()

    data object NotStarted : LocalRunOutcome()

    data object Busy : LocalRunOutcome()

    data object Unreachable : LocalRunOutcome()
}

interface FoldersCatalog {
    fun list(
        address: String,
        secret: String,
    ): FolderRead

    fun open(
        address: String,
        secret: String,
        folder: String,
        prompt: String,
    ): LocalRunOutcome

    fun conversations(
        address: String,
        secret: String,
    ): List<Conversation>

    fun read(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): Transcript

    fun continueRun(
        address: String,
        secret: String,
        agentId: String,
        prompt: String,
    ): LocalRunOutcome
}

data class Transcript(
    val lines: List<ConversationLine>,
    val status: String,
    val reachable: Boolean,
)
