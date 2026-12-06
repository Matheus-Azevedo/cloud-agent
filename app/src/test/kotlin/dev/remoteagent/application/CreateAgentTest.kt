package dev.remoteagent.application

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
        val session = CreateAgent(vaultWith(secret), catalog, FakeClock()).execute(form) as Session.Created

        val command = catalog.commands.single()
        assertEquals("Acrescente um health check em /health.", command.prompt)
        assertEquals("https://github.com/loja/loja-api", command.repositoryUrl)
        assertEquals("main", command.startingRef)
        assertTrue(command.autoCreatePr)
        assertNull(command.modelId)
        assertFalse(visible(session.form).contains(secret))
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

        assertEquals("composer-2", catalog.commands.single().modelId)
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

        val session = CreateAgent(vaultWith(localSecret()), catalog, clock).execute(filled()) as Session.Created

        assertEquals(listOf(2_000L), clock.waits)
        assertEquals(2, catalog.commands.size)
        assertEquals("Acrescentar health check", session.form.name)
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
    fun createdRunShowsPreparing() {
        val catalog = catalogWith(created())

        val form = (CreateAgent(vaultWith(localSecret()), catalog, FakeClock()).execute(filled()) as Session.Created).form

        assertEquals("Acrescentar health check", form.name)
        assertEquals("Preparando", form.badge)
        assertEquals("loja-api", form.leaf)
        assertEquals(CreateForm.CREATED_PHRASE, form.phrase)
        assertEquals(CreateForm.CREATED_NOTICE, form.notice)
        assertEquals(1, catalog.commands.size)
    }

    @Test
    fun webActionExposesTheUrl() {
        val catalog = catalogWith(created())
        val agent = CreateAgent(vaultWith(localSecret()), catalog, FakeClock())
        val form = (agent.execute(filled()) as Session.Created).form

        assertEquals("https://cursor.com/agents/bc-1", agent.webUrl(form))
        assertEquals(1, catalog.commands.size)
    }

    @Test
    fun backRestoresTheSameList() {
        val list = readyList()
        val form = filled().copy(list = list)
        val close = CloseCreate()

        val fromForm = close.fromForm(form) as Session.Agents
        val created =
            CreateAgent(
                vaultWith(localSecret()),
                catalogWith(created()),
                FakeClock(),
            ).execute(form) as Session.Created
        val fromCreated = close.fromCreated(created.form) as Session.Agents

        assertEquals(list.lines, fromForm.form.lines)
        assertEquals(list.lines, fromCreated.form.lines)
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

        assertEquals("Novo agente", form.title)
        assertEquals("Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.", form.phrase)
        assertEquals("Repositório", form.repositoryField)
        assertEquals("Branch", form.branchField)
        assertEquals("O que fazer", form.promptField)
        assertEquals("Abrir pull request ao terminar", form.pullRequestField)
        assertEquals("GitHub, GitLab, Bitbucket ou Azure DevOps.", form.repositoryHelp)
        assertEquals("Opcional. Em branco, vale a branch padrão do repositório.", form.branchHelp)
        assertEquals("Criar", form.createLabel)
        assertTrue(form.autoCreatePr)
    }

    @Test
    fun createButtonOpensTheFormWithoutPost() {
        val form = readyList()

        val created = AgentListActions().create(form) as Session.Create
        val opened = AgentListActions().open(form) as Session.Agents

        assertEquals("Novo agente", created.form.title)
        assertEquals(form, created.form.list)
        assertEquals(form.lines, opened.form.lines)
        assertFalse(opened.form.opensRun)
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

    private fun visible(form: CreatedForm): String =
        listOf(
            form.name,
            form.badge,
            form.leaf,
            form.phrase,
            form.notice,
            form.webUrl,
        ).joinToString("\n")
}

private class FakeClock : Elapsed {
    val waits = mutableListOf<Long>()

    override fun nowEpochSeconds(): Long = 1_000

    override fun waitMillis(millis: Long) {
        waits += millis
    }
}

private class FakeCreateCatalog : CreateCatalog {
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
