package dev.remoteagent.application

import dev.remoteagent.data.api.createJson
import dev.remoteagent.domain.Account
import dev.remoteagent.domain.ListedRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateAgentTest {
    @Test
    fun defaultModelSendsBranchAndOmitsModel() {
        val catalog = catalogWith(created())
        val form = filled().withModel(null)

        val secret = localSecret()
        val session = CreateAgent(vaultWith(secret), catalog, FakeClock()).execute(form) as Session.Create

        val command = catalog.commands.single()
        assertEquals("Acrescente um health check em /health.", command.prompt)
        assertEquals("https://github.com/loja/loja-api", command.repositoryUrl)
        assertEquals("main", command.startingRef)
        assertTrue(command.autoCreatePr)
        assertNull(command.modelId)
        assertEquals(
            """{"prompt":{"text":"Acrescente um health check em /health."},"repos":[{"url":"https://github.com/loja/loja-api","startingRef":"main"}],"autoCreatePR":true}""",
            createJson(command),
        )
        val names = session.form.conversations.joinToString { item -> item.name }
        assertFalse(session.form.prompt.contains(secret))
        assertFalse(names.contains(secret))
    }

    @Test
    fun blankBranchOmitsStartingRef() {
        val catalog = catalogWith(created())

        CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled().withBranch("  "))

        assertNull(catalog.commands.single().startingRef)
    }

    @Test
    fun chosenModelSendsTheId() {
        val catalog = catalogWith(created())

        CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled().withModel("composer-2"))

        val command = catalog.commands.single()
        assertEquals("composer-2", command.modelId)
        assertTrue(command.modelParams.isEmpty())
        assertFalse(createJson(command).contains("params"))
    }

    @Test
    fun chosenModelSendsItsParameters() {
        val effort =
            ModelParameter(
                id = "reasoning",
                displayName = "Esforço",
                values =
                    listOf(
                        ModelParameterValue("low", "Baixo"),
                        ModelParameterValue("high", "Alto"),
                    ),
                defaultValue = "high",
            )
        val catalog = catalogWith(created())
        val source =
            filled().copy(
                models = listOf(ModelChoice("composer-2", "Composer 2", listOf(effort))),
            )

        val picked = source.toggleModelMenu().withModel("composer-2")
        val changed = picked.withParam("reasoning", "low")
        CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(changed)

        val command = catalog.commands.single()
        assertEquals("Composer 2", picked.currentModelLabel)
        assertFalse(picked.modelMenuOpen)
        assertEquals("Esforço", picked.parameterRows.single().label)
        assertFalse(picked.parameterRows.single().switch)
        assertEquals("Alto", picked.parameterRows.single().valueLabel)
        assertEquals("Baixo", changed.parameterRows.single().valueLabel)
        assertEquals(
            """{"prompt":{"text":"Acrescente um health check em /health."},"repos":[{"url":"https://github.com/loja/loja-api","startingRef":"main"}],"model":{"id":"composer-2","params":[{"id":"reasoning","value":"low"}]},"autoCreatePR":true}""",
            createJson(command),
        )
    }

    @Test
    fun fastParameterIsASwitch() {
        val fast =
            ModelParameter(
                id = "fast",
                displayName = "Fast",
                values =
                    listOf(
                        ModelParameterValue("false", "Fast"),
                        ModelParameterValue("true", "Fast"),
                    ),
                defaultValue = "true",
            )
        val catalog = catalogWith(created())
        val picked =
            filled()
                .copy(models = listOf(ModelChoice("grok-4.6", "Grok 4.6", listOf(fast))))
                .withModel("grok-4.6")
        val off = picked.withParam("fast", picked.parameterRows.single().flipped())

        CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(off)

        assertTrue(picked.parameterRows.single().switch)
        assertTrue(picked.parameterRows.single().switchedOn)
        assertFalse(off.parameterRows.single().switchedOn)
        assertTrue(createJson(catalog.commands.single()).contains(""""params":[{"id":"fast","value":"false"}]"""))
    }

    @Test
    fun switchOffSendsFalse() {
        val catalog = catalogWith(created())

        CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled().withPullRequest(false))

        assertFalse(catalog.commands.single().autoCreatePr)
    }

    @Test
    fun incompleteUrlDoesNotPost() {
        val catalog = catalogWith(created())

        val form = CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled().copy(repositoryUrl = "loja-api"))

        val create = form as Session.Create
        assertEquals(0, catalog.commands.size)
        assertEquals(CreateForm.INCOMPLETE_URL, create.form.urlError)
    }

    @Test
    fun blankPromptDoesNotPost() {
        val catalog = catalogWith(created())

        val form = CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled().withPrompt("   "))

        val create = form as Session.Create
        assertEquals(0, catalog.commands.size)
        assertEquals(CreateForm.Phase.Ready, create.form.phase)
        assertNull(create.form.notice)
    }

    @Test
    fun firstRepositoryReadShowsLabels() {
        val catalog =
            FakeCreateCatalog().apply {
                repositories =
                    RepositoryResult.Ready(
                        listOf(
                            ListedRepository("https://github.com/loja/loja-api", ""),
                            ListedRepository("https://github.com/loja/loja-web", ""),
                        ),
                    )
                models = ModelResult.Ready(listOf(ModelChoice("composer-2", "Composer 2")))
            }
        val open = OpenCreate(vaultWith(localSecret()), catalog, RepositoryMemory())
        val opening = open.prepare(readyList()) as Session.Create

        val form = (open.load(opening.form) as Session.Create).form

        assertEquals(listOf("github.com/loja/loja-api", "github.com/loja/loja-web"), form.repositories.map { it.label })
        assertEquals(1, catalog.repositoryCalls)
    }

    @Test
    fun reopeningSkipsRepositories() {
        val memory = RepositoryMemory()
        memory.save(listOf(ListedRepository("https://github.com/loja/loja-api", "github.com/loja/loja-api")))
        val catalog = FakeCreateCatalog().apply { models = ModelResult.Ready(emptyList()) }
        val open = OpenCreate(vaultWith(localSecret()), catalog, memory)

        val form = (open.load(CreateForm.opening(readyList(), memory.read())) as Session.Create).form

        assertEquals(0, catalog.repositoryCalls)
        assertEquals("github.com/loja/loja-api", form.repositories.single().label)
    }

    @Test
    fun pickingARepositoryFillsTheUrl() {
        val form =
            filled().withLists(
                listOf(ListedRepository("https://github.com/loja/loja-web", "github.com/loja/loja-web")),
                emptyList(),
            )

        val picked = form.withRepository("https://github.com/loja/loja-web")

        assertEquals("https://github.com/loja/loja-web", picked.repositoryUrl)
        assertEquals(picked.repositoryUrl, picked.selectedUrl)
    }

    @Test
    fun repositoriesLoadingKeepsTheUrlEditable() {
        val catalog = FakeCreateCatalog()
        val form = (OpenCreate(vaultWith(localSecret()), catalog, RepositoryMemory()).prepare(readyList()) as Session.Create).form

        assertEquals("Buscando repositórios do GitHub…", form.repositoryHelp)
        assertTrue(form.showsRepoSkeleton)
        assertTrue(form.fieldsEnabled)
        assertEquals(0, catalog.repositoryCalls)
    }

    @Test
    fun emptyRepositoryListUsesTheManualUrl() {
        val catalog = FakeCreateCatalog().apply { repositories = RepositoryResult.Ready(emptyList()) }
        val open = OpenCreate(vaultWith(localSecret()), catalog, RepositoryMemory())
        val opening = open.prepare(readyList()) as Session.Create

        val form = (open.load(opening.form) as Session.Create).form

        assertEquals("Nenhum repositório do GitHub nesta conta. Cole a URL.", form.repositoryHelp)
        assertFalse(form.showsRepoSkeleton)
    }

    @Test
    fun unavailableRepositoriesDoNotRetry() {
        val catalog = FakeCreateCatalog().apply { repositories = RepositoryResult.Failed }
        val open = OpenCreate(vaultWith(localSecret()), catalog, RepositoryMemory())
        val opening = open.prepare(readyList()) as Session.Create

        val form = (open.load(opening.form) as Session.Create).form

        assertEquals(1, catalog.repositoryCalls)
        assertEquals("Nenhum repositório do GitHub nesta conta. Cole a URL.", form.repositoryHelp)
        assertTrue(form.fieldsEnabled)
    }

    @Test
    fun modelsStartWithTheAccountDefault() {
        val catalog =
            FakeCreateCatalog().apply {
                repositories = RepositoryResult.Ready(emptyList())
                models = ModelResult.Ready(listOf(ModelChoice("composer-2", "Composer 2")))
            }
        val open = OpenCreate(vaultWith(localSecret()), catalog, RepositoryMemory())
        val opening = open.prepare(readyList()) as Session.Create

        val form = (open.load(opening.form) as Session.Create).form

        assertEquals(listOf("Padrão da conta", "Composer 2"), form.modelLabels)
    }

    @Test
    fun failedModelsLeaveOnlyTheDefault() {
        val catalog =
            FakeCreateCatalog().apply {
                repositories = RepositoryResult.Ready(emptyList())
                models = ModelResult.Failed
            }
        val open = OpenCreate(vaultWith(localSecret()), catalog, RepositoryMemory())
        val opening = open.prepare(readyList()) as Session.Create

        val form = (open.load(opening.form) as Session.Create).form

        assertEquals(listOf("Padrão da conta"), form.modelLabels)
        assertEquals(CreateForm.Phase.Ready, form.phase)
    }

    @Test
    fun creatingDisablesTheFields() {
        val form = CreateAgent(vaultWith(localSecret()), FakeCreateCatalog(), FakeClock()).creating(filled())

        assertFalse(form.fieldsEnabled)
        assertTrue(form.busy)
    }

    @Test
    fun apiValidationKeepsTheForm() {
        val catalog = catalogWith(CreateOutcome.Rejected(400, "validation_error", null, null))

        val form = (CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled()) as Session.Create).form

        assertEquals(CreateForm.API_REJECTED, form.notice)
        assertEquals(CreateForm.Phase.Ready, form.phase)
    }

    @Test
    fun planRequiredExplainsTheAccount() {
        val catalog = catalogWith(CreateOutcome.Rejected(403, "plan_required", null, null))

        val form = (CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled()) as Session.Create).form

        assertEquals(CreateForm.PLAN, form.notice)
    }

    @Test
    fun rateLimitRetriesOnce() {
        val catalog =
            FakeCreateCatalog().apply {
                outcomes += CreateOutcome.Rejected(429, "rate_limit_exceeded", 2, null)
                outcomes += created()
            }
        val clock = FakeClock()

        val session = CreateAgent(vaultWith(localSecret()), catalog, clock).execute(filled()) as Session.Create

        assertEquals(listOf(2_000L), clock.waits)
        assertEquals(2, catalog.commands.size)
        assertEquals("Repositório remoto", session.form.title)
        assertEquals(listOf("Acrescentar health check"), session.form.conversations.map { item -> item.name })
    }

    @Test
    fun rateLimitUsesTheResetHeader() {
        val catalog =
            FakeCreateCatalog().apply {
                outcomes += CreateOutcome.Rejected(429, "rate_limit_exceeded", null, 1_005)
                outcomes += CreateOutcome.Rejected(429, "rate_limit_exceeded", null, 1_005)
            }
        val clock = FakeClock()

        val form = (CreateAgent(vaultWith(localSecret()), catalog, clock).execute(filled()) as Session.Create).form

        assertEquals(listOf(5_000L), clock.waits)
        assertEquals(2, catalog.commands.size)
        assertEquals(CreateForm.LIMITED, form.notice)
    }

    @Test
    fun exhaustedRateLimitStops() {
        val catalog =
            FakeCreateCatalog().apply {
                outcomes += CreateOutcome.Rejected(429, "rate_limit_exceeded", 2, null)
                outcomes += CreateOutcome.Rejected(429, "rate_limit_exceeded", 2, null)
            }

        val form = (CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled()) as Session.Create).form

        assertEquals(2, catalog.commands.size)
        assertEquals(CreateForm.LIMITED, form.notice)
        assertTrue(form.noticeWait)
    }

    @Test
    fun successListsTheConversation() {
        val catalog = catalogWith(created())
        val source = filled()

        val form = (CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(source) as Session.Create).form

        assertEquals("Repositório remoto", form.title)
        assertEquals(listOf("Acrescentar health check"), form.conversations.map { item -> item.name })
        assertEquals("bc-1", form.conversations.single().agentId)
        assertEquals(source.repositoryUrl, form.repositoryUrl)
        assertEquals(source.branch, form.branch)
        assertEquals(source.prompt, form.prompt)
        assertEquals(source.selectedModelId, form.selectedModelId)
        assertEquals(source.autoCreatePr, form.autoCreatePr)
        assertNull(form.notice)
        val names = form.conversations.joinToString { item -> item.name }
        assertFalse(form.prompt.contains("A run vai instalar o ambiente antes de editar o repositório."))
        assertFalse(names.contains("Agente criado."))
        assertEquals(1, catalog.commands.size)
    }

    @Test
    fun secondCreateAppendsTheConversation() {
        val catalog =
            FakeCreateCatalog().apply {
                outcomes += created()
                outcomes +=
                    CreateOutcome.Created(
                        agentId = "bc-2",
                        name = "README de instalação",
                        webUrl = "https://cursor.com/agents/bc-2",
                        runStatus = "CREATING",
                        repositoryUrl = "https://github.com/loja/loja-api",
                    )
            }
        val agent = CreateAgent(vaultWith(localSecret()), catalog, FakeClock())
        val first = (agent.execute(filled()) as Session.Create).form

        val form = (agent.execute(first) as Session.Create).form

        assertEquals(listOf("Acrescentar health check", "README de instalação"), form.conversations.map { item -> item.name })
    }

    @Test
    fun backRestoresTheSameList() {
        val list = readyList()
        val form = filled().copy(list = list)
        val close = CloseCreate()

        val fromForm = close.fromForm(form) as Session.Agents

        assertEquals(list.lines, fromForm.form.lines)
    }

    @Test
    fun missingCredentialSkipsTheApi() {
        val catalog = FakeCreateCatalog()

        val session = OpenCreate(FakeVault(), catalog, RepositoryMemory()).prepare(readyList()) as Session.Key

        assertEquals("Entre com a sua chave para ver os agentes.", session.form.notice)
        assertEquals(0, catalog.repositoryCalls)
        assertEquals(0, catalog.commands.size)
    }

    @Test
    fun readyFormMatchesTheMockup() {
        val catalog =
            FakeCreateCatalog().apply {
                repositories = RepositoryResult.Ready(listOf(ListedRepository("https://github.com/loja/loja-api", "")))
                models = ModelResult.Ready(listOf(ModelChoice("composer-2", "Composer 2")))
            }
        val open = OpenCreate(vaultWith(localSecret()), catalog, RepositoryMemory())
        val opening = open.prepare(readyList()) as Session.Create

        val form = (open.load(opening.form) as Session.Create).form

        assertEquals("Repositório remoto", form.title)
        assertEquals("Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.", form.phrase)
        assertEquals("Repositório", form.repositoryField)
        assertEquals("Branch", form.branchField)
        assertEquals("O que fazer", form.promptField)
        assertEquals("Abrir pull request ao terminar", form.pullRequestField)
        assertEquals("GitHub, GitLab, Bitbucket ou Azure DevOps.", form.repositoryHelp)
        assertEquals("Opcional. Em branco, vale a branch padrão do repositório.", form.branchHelp)
        assertEquals("Criar", form.createLabel)
        assertTrue(form.autoCreatePr)
        assertEquals("Modelo", form.modelField)
        assertEquals("Padrão da conta", form.currentModelLabel)
        assertEquals("Padrão da conta omite o modelo.", form.modelHelp)
        assertFalse(form.modelMenuOpen)
        assertTrue(form.parameterRows.isEmpty())
        assertEquals("Padrão da conta", form.modelLabels.first())
        assertEquals("Conversas", form.conversationsLabel)
        assertEquals("Nenhuma conversa ainda.", form.emptyConversations)
        assertTrue(form.conversations.isEmpty())
    }

    @Test
    fun createButtonOpensTheFormWithoutPost() {
        val form = readyList()

        val created = AgentListActions().create(form) as Session.Create
        val opened = AgentListActions().open(form, form.lines.single()) as Session.Run

        assertEquals("Repositório remoto", form.createLabel)
        assertEquals("Repositório remoto", created.form.title)
        assertEquals(form, created.form.list)
        assertEquals("bc-1", opened.form.agentId)
        assertTrue(opened.form.list.opensRun)
    }

    @Test
    fun deletingTheKeyClearsRepositoryMemory() {
        val memory = RepositoryMemory()
        memory.save(listOf(ListedRepository("https://github.com/loja/loja-api", "github.com/loja/loja-api")))

        DeleteKey(vaultWith(localSecret()), memory).confirm()

        assertNull(memory.read())
    }

    private fun filled(): CreateForm =
        CreateForm
            .opening(readyList(), emptyList())
            .copy(
                repositoryUrl = "https://github.com/loja/loja-api",
                branch = "main",
                prompt = "Acrescente um health check em /health.",
            )

    private fun readyList(): AgentsForm =
        AgentsForm.loading(null).copy(
            lines = listOf(AgentLine("bc-1", "README de instalação", "Parado", "30 nov, 11:02")),
            phase = AgentsForm.Phase.Ready,
        )

    private fun created(): CreateOutcome.Created =
        CreateOutcome.Created(
            agentId = "bc-1",
            name = "Acrescentar health check",
            webUrl = "https://cursor.com/agents/bc-1",
            runStatus = "CREATING",
            repositoryUrl = "https://github.com/loja/loja-api",
        )

    private fun catalogWith(outcome: CreateOutcome): FakeCreateCatalog =
        FakeCreateCatalog().apply {
            outcomes += outcome
        }

    private fun vaultWith(secret: String): FakeVault {
        val vault = FakeVault()
        vault.save(secret, Account("Celular", null))
        return vault
    }
}

private class FakeClock : Elapsed {
    val waits = mutableListOf<Long>()

    override fun nowEpochSeconds(): Long = 1_000

    override fun waitMillis(millis: Long) {
        waits += millis
    }
}

internal class FakeCreateCatalog : CreateCatalog {
    var repositories: RepositoryResult = RepositoryResult.Failed
    var models: ModelResult = ModelResult.Failed
    val outcomes = ArrayDeque<CreateOutcome>()
    val commands = mutableListOf<CreateCommand>()
    var repositoryCalls: Int = 0

    override fun repositories(secret: String): RepositoryResult {
        repositoryCalls += 1
        return repositories
    }

    override fun models(secret: String): ModelResult = models

    override fun create(
        secret: String,
        command: CreateCommand,
    ): CreateOutcome {
        commands += command
        return outcomes.removeFirst()
    }
}
