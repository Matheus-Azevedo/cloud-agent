package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.Folder
import dev.remoteagent.domain.FolderCommand
import dev.remoteagent.domain.Permission
import dev.remoteagent.domain.Question

sealed class FolderRead {
    data class Ready(
        val folders: List<Folder>,
    ) : FolderRead()

    data object Empty : FolderRead()

    data object Refused : FolderRead()

    /** O `workspace-agent` atende, mas não com a versão que este app usa. */
    data object Outdated : FolderRead()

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

    data object ReadOnly : LocalRunOutcome()

    /** Uma recusa sem frase própria no app: mostra a do computador. */
    data class Told(
        val message: String,
    ) : LocalRunOutcome()

    data object Unreachable : LocalRunOutcome()
}

sealed class LocalCancel {
    data object Cancelled : LocalCancel()

    data object NotRunning : LocalCancel()

    data object Missing : LocalCancel()

    data object Unreachable : LocalCancel()
}

sealed class QuestionRead {
    data class Pending(
        val question: Question,
    ) : QuestionRead()

    data object None : QuestionRead()

    /** O `workspace-agent` ainda não tem a rota da pergunta. */
    data object Unsupported : QuestionRead()

    data object Unreachable : QuestionRead()
}

sealed class PermissionRead {
    data class Pending(
        val permission: Permission,
    ) : PermissionRead()

    data object None : PermissionRead()

    data object Unreachable : PermissionRead()
}

/** Vale para a pergunta e para a permissão. */
enum class QuestionOutcome { Accepted, Late, Incomplete, Unreachable }

/** `sendId` é o mesmo ao repetir um envio que não teve resposta: o computador devolve a run que já abriu. */
interface FoldersCatalog {
    fun list(
        address: String,
        secret: String,
    ): FolderRead

    /** `true` se o caminho responde `200` em pouco tempo. */
    fun probe(
        address: String,
        secret: String,
    ): Boolean

    fun open(
        address: String,
        secret: String,
        folder: String,
        prompt: String,
        sendId: String,
    ): LocalRunOutcome

    fun conversations(
        address: String,
        secret: String,
    ): List<Conversation>?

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
        sendId: String,
    ): LocalRunOutcome

    fun cancel(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): LocalCancel

    fun question(
        address: String,
        secret: String,
        agentId: String,
    ): QuestionRead

    /** `answers` nulo pula a pergunta. */
    fun answer(
        address: String,
        secret: String,
        agentId: String,
        questionId: String,
        answers: List<String>?,
    ): QuestionOutcome

    fun permission(
        address: String,
        secret: String,
        agentId: String,
    ): PermissionRead

    fun allow(
        address: String,
        secret: String,
        agentId: String,
        permissionId: String,
        allow: Boolean,
    ): QuestionOutcome

    fun commands(
        address: String,
        secret: String,
        folder: String,
    ): List<FolderCommand>

    fun localModels(
        address: String,
        secret: String,
    ): LocalModels

    fun saveModel(
        address: String,
        secret: String,
        modelId: String?,
        params: List<ModelParamSelection>,
    ): Boolean
}

sealed class LocalModels {
    data class Ready(
        val models: List<ModelChoice>,
        val selectedId: String?,
        val params: List<ModelParamSelection>,
        val failed: Boolean,
    ) : LocalModels()

    data object NoKey : LocalModels()

    data object Unreachable : LocalModels()
}

data class Transcript(
    val lines: List<ConversationLine>,
    val status: String,
    val reachable: Boolean,
)
