package dev.remoteagent.application

import dev.remoteagent.domain.Account
import dev.remoteagent.domain.AgentStatus
import dev.remoteagent.domain.ListedAgent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class ListAgentsTest {
    private val zone: ZoneId = ZoneId.of("America/Sao_Paulo")

    @Test
    fun firstPageShowsCourseAndIdleInOrder() {
        val catalog =
            FakeCatalog(
                AgentPageResult.Ready(
                    agents =
                        listOf(
                            agent("bc-1", "Acrescentar health check", AgentStatus.Active, "2026-12-01T19:40:00Z"),
                            agent("bc-2", "README de instalação", AgentStatus.Idle, "2026-11-30T14:02:00Z"),
                        ),
                    nextCursor = "pagina-2",
                ),
            )
        val secret = localSecret()
        val vault = vaultWith(secret)

        val form = listed(ListAgents(vault, catalog, zone).execute(AgentsForm.loading(null), Fetch.First))

        assertEquals(listOf<String?>(null), catalog.cursors)
        assertEquals("Acrescentar health check", form.lines[0].name)
        assertEquals("Em curso", form.lines[0].stateLabel)
        assertEquals("1 dez, 16:40", form.lines[0].whenLabel)
        assertEquals("README de instalação", form.lines[1].name)
        assertEquals("Parado", form.lines[1].stateLabel)
        assertEquals("30 nov, 11:02", form.lines[1].whenLabel)
        assertFalse(visibleAgents(form).contains(secret))
    }

    @Test
    fun lastPageHidesMore() {
        val catalog =
            FakeCatalog(
                AgentPageResult.Ready(
                    agents = listOf(agent("bc-1", "README de instalação", AgentStatus.Idle, "2026-11-30T14:02:00Z")),
                    nextCursor = null,
                ),
            )

        val form = listed(ListAgents(vaultWith(localSecret()), catalog, zone).execute(AgentsForm.loading(null), Fetch.First))

        assertFalse(form.showsMore)
    }

    @Test
    fun nextPageAppends() {
        val first =
            AgentPageResult.Ready(
                agents = listOf(agent("bc-1", "Acrescentar health check", AgentStatus.Active, "2026-12-01T19:40:00Z")),
                nextCursor = "pagina-2",
            )
        val second =
            AgentPageResult.Ready(
                agents = listOf(agent("bc-2", "README de instalação", AgentStatus.Idle, "2026-11-30T14:02:00Z")),
                nextCursor = null,
            )
        val catalog = FakeCatalog(first, second)
        val useCase = ListAgents(vaultWith(localSecret()), catalog, zone)
        val opened = listed(useCase.execute(AgentsForm.loading(null), Fetch.First))

        val form = listed(useCase.execute(opened, Fetch.More))

        assertEquals(listOf("pagina-2"), catalog.cursors.drop(1))
        assertEquals(listOf("Acrescentar health check", "README de instalação"), form.lines.map { line -> line.name })
        assertFalse(form.showsMore)
    }

    @Test
    fun refreshReplacesThePage() {
        val catalog =
            FakeCatalog(
                AgentPageResult.Ready(
                    agents = listOf(agent("bc-2", "README de instalação", AgentStatus.Idle, "2026-11-30T14:02:00Z")),
                    nextCursor = null,
                ),
            )
        val current =
            AgentsForm.loading(null).copy(
                lines = listOf(AgentLine("bc-1", "Acrescentar health check", "Em curso", "1 dez, 16:40")),
                phase = AgentsForm.Phase.Ready,
            )

        val form = listed(ListAgents(vaultWith(localSecret()), catalog, zone).execute(current, Fetch.Refresh))

        assertEquals(listOf<String?>(null), catalog.cursors)
        assertEquals(listOf("README de instalação"), form.lines.map { line -> line.name })
    }

    @Test
    fun emptyAccountShowsTheEmptyCopy() {
        val catalog = FakeCatalog(AgentPageResult.Ready(agents = emptyList(), nextCursor = null))

        val form = listed(ListAgents(vaultWith(localSecret()), catalog, zone).execute(AgentsForm.loading(null), Fetch.First))

        assertTrue(form.showsEmpty)
        assertEquals("Agentes", form.title)
        assertEquals("Nenhum agente ainda. Crie um com o repositório e o que ele deve fazer.", form.emptyCopy)
        assertEquals("Repositório remoto", form.createLabel)
        assertEquals("Diretório local", form.machineLabel)
        assertTrue(form.showsCreate)
        assertTrue(form.showsMachine)
        assertFalse(form.showsMore)
    }

    @Test
    fun failedRefreshKeepsTheLine() {
        val catalog = FakeCatalog(AgentPageResult.Failed)
        val current =
            AgentsForm.loading(null).copy(
                lines = listOf(AgentLine("bc-2", "README de instalação", "Parado", "30 nov, 11:02")),
                phase = AgentsForm.Phase.Ready,
            )

        val form = listed(ListAgents(vaultWith(localSecret()), catalog, zone).execute(current, Fetch.Refresh))

        assertEquals("README de instalação", form.lines.single().name)
        assertEquals("Não foi possível atualizar os agentes.", form.notice)
        assertTrue(form.showsRetry)
        assertFalse(form.showsCreate)
    }

    @Test
    fun failedFirstReadHasNoLine() {
        val catalog = FakeCatalog(AgentPageResult.Failed)

        val form = listed(ListAgents(vaultWith(localSecret()), catalog, zone).execute(AgentsForm.loading(null), Fetch.First))

        assertTrue(form.lines.isEmpty())
        assertEquals("Não foi possível atualizar os agentes.", form.notice)
        assertTrue(form.showsRetry)
    }

    @Test
    fun missingSecretReturnsToTheKey() {
        val catalog = FakeCatalog(AgentPageResult.Failed)

        val session = ListAgents(FakeVault(), catalog, zone).execute(AgentsForm.loading(null), Fetch.First)

        val form = (session as Session.Key).form
        assertEquals(0, catalog.calls)
        assertTrue(form.asksForKey)
        assertEquals("Entre com a sua chave para ver os agentes.", form.notice)
    }

    @Test
    fun loadingCopyMatchesTheMockup() {
        val form = AgentsForm.loading(null)

        assertEquals("Agentes", form.title)
        assertEquals("Agentes de nuvem desta conta. Puxe a lista para atualizar.", form.phrase)
        assertEquals("Configurações", form.settingsLabel)
        assertEquals(3, form.skeletonCount)
    }

    @Test
    fun openStaysOnTheListAndCreateOpensTheForm() {
        val form =
            AgentsForm.loading(null).copy(
                lines = listOf(AgentLine("bc-1", "README de instalação", "Parado", "30 nov, 11:02")),
                phase = AgentsForm.Phase.Ready,
            )
        val actions = AgentListActions()

        val created = actions.create(form) as Session.Create
        val opened = actions.open(form, form.lines.single()) as Session.Run

        assertEquals("Repositório remoto", form.createLabel)
        assertEquals("Repositório remoto", created.form.title)
        assertEquals(form, created.form.list)
        assertTrue(opened.form.list.opensRun)
        assertEquals("bc-1", opened.form.agentId)
        assertEquals(form.lines, opened.form.list.lines)
    }

    @Test
    fun settingsRoundTripDoesNotListAgain() {
        val secret = localSecret()
        val vault = vaultWith(secret)
        val catalog = FakeCatalog()
        val listed =
            AgentsForm.loading(null).copy(
                lines = listOf(AgentLine("bc-1", "README de instalação", "Parado", "30 nov, 11:02")),
                phase = AgentsForm.Phase.Ready,
            )

        val settings = OpenSettings(vault).execute(listed) as Session.Settings
        val back = CloseSettings().execute(settings.form) as Session.Agents

        assertTrue(settings.form.showsBack)
        assertEquals("Configurações", settings.form.title)
        assertEquals("Voltar", settings.form.backLabel)
        assertEquals(listed.lines, back.form.lines)
        assertEquals(0, catalog.calls)
        assertFalse(visibleText(settings.form).contains(secret))
    }

    private fun listed(session: Session): AgentsForm = (session as Session.Agents).form

    private fun vaultWith(secret: String): FakeVault {
        val vault = FakeVault()
        vault.save(secret, Account("Celular", null))
        return vault
    }

    private fun agent(
        id: String,
        name: String,
        status: AgentStatus,
        updatedAt: String,
    ): ListedAgent = ListedAgent(id, name, status, Instant.parse(updatedAt))
}

private class FakeCatalog(
    private vararg val pages: AgentPageResult,
) : AgentCatalog {
    val cursors = mutableListOf<String?>()
    var calls: Int = 0

    override fun list(
        secret: String,
        cursor: String?,
    ): AgentPageResult {
        cursors += cursor
        val page = pages[calls]
        calls += 1
        return page
    }
}
