package dev.remoteagent.data.api

import dev.remoteagent.application.AgentPageResult
import dev.remoteagent.application.localSecret
import dev.remoteagent.domain.AgentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentsResponseTest {
    @Test
    fun bodyWithCursorKeepsTheAgent() {
        val body =
            """
            {"items":[{"id":"bc-1","name":"Acrescentar health check","status":"ACTIVE","updatedAt":"2026-12-01T19:40:00Z"}],"nextCursor":"pagina-2"}
            """.trimIndent()

        val page = agentPageFromResponse(200, body) as AgentPageResult.Ready

        assertEquals("bc-1", page.agents.single().id)
        assertEquals(AgentStatus.Active, page.agents.single().status)
        assertEquals("pagina-2", page.nextCursor)
    }

    @Test
    fun bodyWithoutCursorIsTheEnd() {
        val body =
            """
            {"items":[{"id":"bc-2","name":"README de instalação","status":"IDLE","updatedAt":"2026-11-30T14:02:00Z"}]}
            """.trimIndent()

        val page = agentPageFromResponse(200, body) as AgentPageResult.Ready

        assertEquals(1, page.agents.size)
        assertNull(page.nextCursor)
    }

    @Test
    fun archivedItemIsDropped() {
        val body =
            """
            {"items":[
              {"id":"bc-arq","name":"Velho","status":"ARCHIVED","updatedAt":"2026-11-01T12:00:00Z"},
              {"id":"bc-1","name":"Acrescentar health check","status":"ACTIVE","updatedAt":"2026-12-01T19:40:00Z"},
              {"id":"bc-x","name":"Outro","status":"RUNNING","updatedAt":"2026-12-01T19:40:00Z"}
            ]}
            """.trimIndent()

        val page = agentPageFromResponse(200, body) as AgentPageResult.Ready

        assertEquals(listOf("bc-1"), page.agents.map { agent -> agent.id })
    }

    @Test
    fun firstRequestOmitsTheCursorAndHidesTheSecret() {
        val secret = localSecret()
        val request = agentsRequest(secret, null)
        val line = httpLogLine(request.method, request.url.encodedPath, 200)

        assertEquals("false", request.url.queryParameter("includeArchived"))
        assertNull(request.url.queryParameter("cursor"))
        assertEquals("/v1/agents", request.url.encodedPath)
        assertEquals("Bearer $secret", request.header("Authorization"))
        assertFalse(line.contains(secret))
        assertFalse(line.contains("Authorization"))
        assertEquals("GET /v1/agents 200", line)
    }

    @Test
    fun nextRequestSendsTheCursor() {
        val request = agentsRequest(localSecret(), "pagina-2")

        assertEquals("false", request.url.queryParameter("includeArchived"))
        assertEquals("pagina-2", request.url.queryParameter("cursor"))
    }

    @Test
    fun otherStatusIsAFailure() {
        assertTrue(agentPageFromResponse(401, "{}") is AgentPageResult.Failed)
        assertTrue(agentPageFromTransportFailure() is AgentPageResult.Failed)
    }
}
