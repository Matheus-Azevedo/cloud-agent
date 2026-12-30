package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.Folder

data class SpaceCard(
    val folder: Folder,
    val count: String?,
    val running: Boolean,
)

data class SpacesForm(
    val link: Link,
    val phase: Phase = Phase.Loading,
    val folders: List<Folder> = emptyList(),
    /** `null` quando `GET /conversas` falhou: a contagem não aparece, em vez de dizer que não há nenhuma. */
    val conversations: List<Conversation>? = emptyList(),
    val refreshing: Boolean = false,
    val notice: String? = null,
) {
    val title: String = "Espaços"
    val emptyCopy: String = "Nenhum espaço ainda. Crie um no Início do workspace-agent, neste computador."
    val refused: Boolean = notice == Notices.REFUSED
    val downCopy: String =
        when (notice) {
            Notices.REFUSED -> "O computador recusou o segredo gravado neste celular."
            Notices.OUTDATED -> "O app e o computador estão em versões diferentes."
            else -> "O computador não respondeu pelo ${link.path.label}."
        }
    val cards: List<SpaceCard> =
        folders.map { folder ->
            val own = conversations?.filter(folder::owns)
            SpaceCard(
                folder = folder,
                count =
                    when (own?.size) {
                        null -> null
                        0 -> "Nenhuma conversa"
                        1 -> "1 conversa"
                        else -> "${own.size} conversas"
                    },
                running = own.orEmpty().any { item -> item.running },
            )
        }

    fun listed(
        folders: List<Folder>,
        conversations: List<Conversation>?,
    ): SpacesForm =
        copy(
            link = link.copy(up = true),
            phase = if (folders.isEmpty()) Phase.Empty else Phase.Ready,
            folders = folders,
            conversations = conversations,
            refreshing = false,
            notice = if (conversations == null) Notices.NO_CONVERSATIONS_READ else null,
        )

    fun down(notice: String): SpacesForm = copy(link = link.copy(up = false), phase = Phase.Down, refreshing = false, notice = notice)

    /** Troca ou inclui a conversa na lista já lida, sem outro pedido. */
    fun with(conversation: Conversation): SpacesForm {
        val listed = conversations ?: return this
        val known = listed.any { item -> item.agentId == conversation.agentId }
        return copy(
            conversations =
                if (known) {
                    listed.map { item -> if (item.agentId == conversation.agentId) conversation else item }
                } else {
                    listOf(conversation) + listed
                },
        )
    }

    enum class Phase {
        Loading,
        Ready,
        Empty,
        Down,
    }
}

fun providerLabel(provider: String): String =
    when (provider) {
        "cursor" -> "Cursor"
        Folder.EXTENSION_PROVIDER, "claude" -> "Claude"
        else -> provider
    }
