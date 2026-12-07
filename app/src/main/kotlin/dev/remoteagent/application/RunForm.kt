package dev.remoteagent.application

import dev.remoteagent.domain.ToolLine
import dev.remoteagent.domain.durationLabel
import dev.remoteagent.domain.repositoryLabel
import dev.remoteagent.domain.repositoryLeaf
import dev.remoteagent.domain.runIsActive
import dev.remoteagent.domain.runStatusLabel

data class RunForm(
    val list: AgentsForm,
    val agentId: String,
    val runId: String?,
    val name: String?,
    val webUrl: String?,
    val repositoryUrl: String?,
    val startingRef: String?,
    val status: String?,
    val text: String,
    val tools: List<ToolLine>,
    val branch: String?,
    val pullRequest: String?,
    val durationMs: Long?,
    val continuation: String,
    val notice: String?,
    val noticeWait: Boolean,
    val noticeError: Boolean,
    val lastEventId: String?,
    val wantsStream: Boolean,
    val retriedWithoutId: Boolean,
    val retriedTransport: Boolean,
    val sending: Boolean,
    val cancelling: Boolean,
    val remote: CreateForm? = null,
) {
    val title: String = name ?: "Agente"
    val phrase: String? = if (status != null && runIsActive(status)) ACTIVE_PHRASE else null
    val badge: String? = status?.let { runStatusLabel(it) }
    val complement: String? =
        when {
            status != null && runIsActive(status) -> activeComplement()
            durationMs != null -> durationLabel(durationMs)
            else -> null
        }
    val bubble: String =
        when {
            text.isNotEmpty() -> text
            status == "CANCELLED" -> CANCELLED_BUBBLE
            status == "ERROR" || status == "EXPIRED" -> FAILED_BUBBLE
            else -> ""
        }
    val pullRequestLabel: String? = pullRequest?.let { repositoryLabel(it) }
    val fieldLabel: String = "Continuação"
    val placeholder: String = "O que falta"
    val sendLabel: String = if (badge == "Falhou") SEND_FAILED else SEND
    val cancelLabel: String = "Cancelar run"
    val webLabel: String = "Abrir na web"
    val showsSkeleton: Boolean = name == null && notice == null
    val skeletonCount: Int = if (showsSkeleton) 2 else 0
    val showsField: Boolean = runId != null
    val active: Boolean = status != null && runIsActive(status)
    val sendEnabled: Boolean = showsField && !active && continuation.isNotBlank() && !sending
    val cancelVisible: Boolean = active
    val showsWeb: Boolean = !webUrl.isNullOrBlank()

    fun named(agent: AgentSnapshot): RunForm =
        copy(
            name = agent.name,
            webUrl = agent.webUrl,
            repositoryUrl = agent.repositoryUrl,
            startingRef = agent.startingRef,
        )

    fun withSnapshot(
        agent: AgentSnapshot,
        run: RunSnapshot,
    ): RunForm {
        val activeRun = runIsActive(run.status)
        return named(agent).copy(
            runId = run.id,
            status = run.status,
            text = run.result.orEmpty(),
            branch = run.branch,
            pullRequest = run.pullRequest,
            durationMs = run.durationMs,
            wantsStream = activeRun,
            notice = null,
        )
    }

    fun followUp(prompt: String): RunForm = copy(continuation = prompt)

    fun busySend(): RunForm = copy(sending = true, notice = null)

    fun busyCancel(): RunForm = copy(cancelling = true, notice = null)

    fun told(
        text: String,
        wait: Boolean,
        error: Boolean,
    ): RunForm =
        copy(
            notice = text,
            noticeWait = wait,
            noticeError = error,
            sending = false,
            cancelling = false,
        )

    private fun activeComplement(): String? {
        val leaf = repositoryUrl?.let { repositoryLeaf(it) } ?: return null
        val ref = startingRef?.takeIf { value -> value.isNotBlank() } ?: return leaf
        return "$leaf · $ref"
    }

    companion object {
        const val ACTIVE_PHRASE: String =
            "Esta run está em curso. Você pode mandar uma continuação quando ela terminar, ou cancelar agora."
        const val NO_RUN: String = "Este agente ainda não tem run."
        const val EXPIRED: String = "O ao vivo expirou. Mostrando o resultado já gravado."
        const val OFFLINE: String = "Sem rede. Ao voltar a conexão, a tela busca de novo."
        const val BUSY: String = "Este agente já está numa run. Cancele essa run para mandar outro prompt."
        const val CANCELLED_NOTICE: String = "Run cancelada."
        const val NOT_CANCELLABLE: String = "Essa run já não pode ser cancelada."
        const val LIMITED: String = "Muitos pedidos. Tentamos de novo em alguns segundos."
        const val OPEN_FAILED: String = "Não foi possível abrir o agente."
        const val CANCELLED_BUBBLE: String = "A run parou no meio. Outra continuação abre uma run nova."
        const val FAILED_BUBBLE: String = "A run terminou com erro antes de abrir o pull request."
        const val SEND: String = "Enviar"
        const val SEND_FAILED: String = "Enviar continuação"

        fun opening(
            agentId: String,
            list: AgentsForm,
        ): RunForm =
            RunForm(
                list = list,
                agentId = agentId,
                runId = null,
                name = null,
                webUrl = null,
                repositoryUrl = null,
                startingRef = null,
                status = null,
                text = "",
                tools = emptyList(),
                branch = null,
                pullRequest = null,
                durationMs = null,
                continuation = "",
                notice = null,
                noticeWait = false,
                noticeError = false,
                lastEventId = null,
                wantsStream = false,
                retriedWithoutId = false,
                retriedTransport = false,
                sending = false,
                cancelling = false,
            )
    }
}
