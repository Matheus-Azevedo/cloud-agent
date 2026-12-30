package dev.remoteagent.domain

import java.time.Instant

data class Conversation(
    val agentId: String,
    val runId: String,
    val folder: String,
    val status: String,
    val space: String? = null,
    val title: String? = null,
    val updatedAt: Instant? = null,
    val account: String? = null,
    /** Se a conversa está aberta no computador. Nulo com um computador que ainda não diz. */
    val open: Boolean? = null,
) {
    val running: Boolean = status == "running"
    val failed: Boolean = status == "error" || status == "failed"

    // As conversas da extensão do Claude chegam com este prefixo e o workspace-agent só as deixa ler.
    val readOnly: Boolean = agentId.startsWith("ext-")
}

data class ConversationLine(
    val kind: String,
    val text: String = "",
    val name: String = "",
    val state: String = "",
)
