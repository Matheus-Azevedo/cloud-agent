package dev.remoteagent.application

import dev.remoteagent.domain.ListedAgent
import dev.remoteagent.domain.agentStatusLabel
import dev.remoteagent.domain.agentWhenLabel
import java.time.ZoneId

class ListAgents(
    private val vault: CredentialVault,
    private val catalog: AgentCatalog,
    private val zone: ZoneId,
) {
    fun execute(
        previous: AgentsForm,
        mode: Fetch,
    ): Session {
        val secret = vault.readSecret() ?: return Session.Key(KeyForm.needsCredential())
        val cursor =
            when (mode) {
                Fetch.First, Fetch.Refresh -> {
                    null
                }

                Fetch.More -> {
                    previous.nextCursor ?: return Session.Agents(previous)
                }

                Fetch.Retry -> {
                    if (previous.retryFromStart) {
                        null
                    } else {
                        previous.retryCursor ?: return Session.Agents(previous)
                    }
                }
            }
        val replace = cursor == null
        return when (val result = catalog.list(secret, cursor)) {
            is AgentPageResult.Ready -> Session.Agents(ready(previous, result, replace))
            AgentPageResult.Failed -> Session.Agents(failed(previous, cursor, replace))
        }
    }

    private fun ready(
        previous: AgentsForm,
        result: AgentPageResult.Ready,
        replace: Boolean,
    ): AgentsForm {
        val incoming = result.agents.map { agent -> line(agent) }
        val lines = if (replace) incoming else previous.lines + incoming
        val nextCursor = result.nextCursor?.takeIf { value -> value.isNotBlank() }
        val phase =
            if (lines.isEmpty() && nextCursor == null) {
                AgentsForm.Phase.Empty
            } else {
                AgentsForm.Phase.Ready
            }
        return AgentsForm(
            lines = lines,
            nextCursor = nextCursor,
            phase = phase,
            notice = if (previous.noticeIsError) null else previous.notice,
            refreshing = false,
            retryFromStart = false,
            retryCursor = null,
        )
    }

    private fun failed(
        previous: AgentsForm,
        cursor: String?,
        replace: Boolean,
    ): AgentsForm =
        previous.copy(
            phase = AgentsForm.Phase.Failed,
            notice = previous.errorNotice(),
            refreshing = false,
            retryFromStart = replace,
            retryCursor = if (replace) null else cursor,
        )

    private fun line(agent: ListedAgent): AgentLine =
        AgentLine(
            id = agent.id,
            name = agent.name,
            stateLabel = agentStatusLabel(agent.status),
            whenLabel = agentWhenLabel(agent.updatedAt, zone),
        )
}

fun AgentsForm.errorNotice(): String = "Não foi possível atualizar os agentes."
