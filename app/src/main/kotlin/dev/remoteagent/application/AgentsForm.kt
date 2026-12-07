package dev.remoteagent.application

data class AgentLine(
    val id: String,
    val name: String,
    val stateLabel: String,
    val whenLabel: String,
)

enum class Fetch {
    First,
    Refresh,
    More,
    Retry,
}

data class AgentsForm(
    val lines: List<AgentLine>,
    val nextCursor: String?,
    val phase: Phase,
    val notice: String?,
    val refreshing: Boolean,
    val retryFromStart: Boolean,
    val retryCursor: String?,
) {
    val title: String = "Agentes"
    val phrase: String = "Agentes de nuvem desta conta. Puxe a lista para atualizar."
    val emptyCopy: String = "Nenhum agente ainda. Crie um com o repositório e o que ele deve fazer."
    val moreLabel: String = "Mostrar mais"
    val createLabel: String = "Repositório remoto"
    val machineLabel: String = "Diretório local"
    val retryLabel: String = "Tentar de novo"
    val settingsLabel: String = "Configurações"
    val listsAgents: Boolean = true
    val opensCreate: Boolean = true
    val opensRun: Boolean = true
    val failed: Boolean = phase == Phase.Failed
    val noticeIsError: Boolean = failed
    val showsSkeleton: Boolean = phase == Phase.Loading && lines.isEmpty()
    val skeletonCount: Int = if (showsSkeleton) 3 else 0
    val showsEmpty: Boolean = phase == Phase.Empty
    val showsMore: Boolean = phase == Phase.Ready && nextCursor != null
    val showsCreate: Boolean = phase == Phase.Ready || phase == Phase.Empty
    val showsMachine: Boolean = showsCreate
    val showsRetry: Boolean = failed

    enum class Phase {
        Loading,
        Ready,
        Empty,
        Failed,
    }

    companion object {
        fun loading(notice: String?): AgentsForm =
            AgentsForm(
                lines = emptyList(),
                nextCursor = null,
                phase = Phase.Loading,
                notice = notice,
                refreshing = false,
                retryFromStart = false,
                retryCursor = null,
            )
    }
}
