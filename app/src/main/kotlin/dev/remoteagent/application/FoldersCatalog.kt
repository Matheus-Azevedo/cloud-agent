package dev.remoteagent.application

import dev.remoteagent.domain.Folder

sealed class FolderRead {
    data class Ready(
        val folders: List<Folder>,
    ) : FolderRead()

    data object Empty : FolderRead()

    data object Unreachable : FolderRead()
}

sealed class LocalRunOutcome {
    data object Opened : LocalRunOutcome()

    data object NeedPrompt : LocalRunOutcome()

    data object MissingFolder : LocalRunOutcome()

    data object NoPlatformKey : LocalRunOutcome()

    data object NotStarted : LocalRunOutcome()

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
}
