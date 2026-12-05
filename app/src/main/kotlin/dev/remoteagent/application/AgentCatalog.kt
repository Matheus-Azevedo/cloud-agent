package dev.remoteagent.application

import dev.remoteagent.domain.ListedAgent

sealed class AgentPageResult {
    data class Ready(
        val agents: List<ListedAgent>,
        val nextCursor: String?,
    ) : AgentPageResult()

    data object Failed : AgentPageResult()
}

interface AgentCatalog {
    fun list(
        secret: String,
        cursor: String?,
    ): AgentPageResult
}
