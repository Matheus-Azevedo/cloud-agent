package dev.remoteagent.application

import dev.remoteagent.data.api.followJson
import dev.remoteagent.data.api.streamRequest
import dev.remoteagent.domain.Account
import dev.remoteagent.domain.SseEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunTest {
    @Test
    fun agentWithRunAsksForThatRun() {
        val secret = localSecret()
        val catalog = catalog()
        val session = open(secret, catalog).load(RunForm.opening("bc-1", list())) as Session.Run

        assertEquals(listOf("bc-1"), catalog.agents)
        assertEquals(listOf("run-1"), catalog.runs)
        assertFalse(visible(session.form).contains(secret))
    }

    @Test
    fun agentWithoutRunDoesNotStream() {
        val catalog = catalog(latestRunId = null)

        val form = (open(localSecret(), catalog).load(RunForm.opening("bc-1", list())) as Session.Run).form

        assertFalse(form.wantsStream)
        assertEquals(RunForm.NO_RUN, form.notice)
        assertTrue(catalog.runs.isEmpty())
    }

    @Test
    fun activeRunOpensOneStream() {
        val form = loaded(status = "RUNNING")
        val request = streamRequest(localSecret(), "bc-1", "run-1", null)

        assertTrue(form.wantsStream)
        assertEquals("text/event-stream", request.header("Accept"))
        assertNull(request.header("Last-Event-ID"))
    }

    @Test
    fun leavingClosesAndReturnSendsTheId() {
        val catalog = catalog(status = "RUNNING")
        val runs = open(localSecret(), catalog)
        val watching =
            runs.apply(
                loaded(status = "RUNNING"),
                listOf(SseEvent(id = "1713033006000-0", name = "status", data = """{"status":"RUNNING"}""")),
            )

        val left = runs.leave(watching)
        val resumed = runs.resume(left)
        val request = streamRequest(localSecret(), "bc-1", "run-1", resumed.lastEventId)

        assertEquals(1, catalog.closes)
        assertFalse(left.wantsStream)
        assertEquals("1713033006000-0", request.header("Last-Event-ID"))
    }

    @Test
    fun finishedRunDoesNotOpenStream() {
        assertFalse(loaded(status = "FINISHED", result = "Health check em /health, com teste.").wantsStream)
    }

    @Test
    fun assistantTextAndToolShareTheCall() {
        val form =
            open(localSecret(), catalog()).apply(
                loaded(status = "RUNNING"),
                listOf(
                    SseEvent(null, "assistant", """{"text":"Vou acrescentar "}"""),
                    SseEvent(null, "assistant", """{"text":"o health check."}"""),
                    SseEvent(null, "tool_call", """{"callId":"call-1","name":"read_file","status":"running"}"""),
                    SseEvent(null, "tool_call", """{"callId":"call-1","name":"read_file","status":"completed"}"""),
                ),
            )

        assertEquals("Vou acrescentar o health check.", form.bubble)
        assertEquals(1, form.tools.size)
        assertEquals("concluída", form.tools.single().badge)
        assertEquals("read_file", form.tools.single().name)
    }

    @Test
    fun ignoredEventsDoNotChangeTheScreen() {
        val start = loaded(status = "RUNNING").copy(text = "Vou acrescentar o health check.")
        val form =
            open(localSecret(), catalog()).apply(
                start,
                listOf(
                    SseEvent(null, "thinking", """{"text":"interno"}"""),
                    SseEvent(null, "heartbeat", "{}"),
                    SseEvent(null, "interaction_update", """{"type":"text-delta"}"""),
                ),
            )

        assertEquals(start.bubble, form.bubble)
        assertEquals(start.tools, form.tools)
    }

    @Test
    fun resultReplacesTheBubbleAndClosesTheStream() {
        val form =
            open(localSecret(), catalog()).apply(
                loaded(status = "RUNNING").copy(text = "rascunho", wantsStream = true),
                listOf(
                    SseEvent(
                        "9",
                        "result",
                        """{"status":"FINISHED","text":"Health check em /health, com teste."}""",
                    ),
                ),
            )

        assertEquals("Health check em /health, com teste.", form.bubble)
        assertEquals("Concluída", form.badge)
        assertFalse(form.wantsStream)
    }

    @Test
    fun watchingShowsBranchAndPhrase() {
        val form =
            loaded(
                status = "RUNNING",
                repositoryUrl = "https://github.com/loja/loja-api",
                startingRef = "main",
                branch = "cursor/health-a1b2",
            )

        assertEquals("Trabalhando", form.badge)
        assertEquals(RunForm.ACTIVE_PHRASE, form.phrase)
        assertEquals("loja-api · main", form.complement)
        assertEquals("cursor/health-a1b2", form.branch)
    }

    @Test
    fun finishedShowsMinutesAndPullRequest() {
        val form =
            loaded(
                status = "FINISHED",
                durationMs = 120_000,
                pullRequest = "https://github.com/loja/loja-api/pull/128",
                result = "Health check em /health, com teste.",
            )

        assertEquals("Concluída", form.badge)
        assertEquals("2 min", form.complement)
        assertEquals("github.com/loja/loja-api/pull/128", form.pullRequestLabel)
    }

    @Test
    fun shortRunShowsSeconds() {
        assertEquals("12 s", loaded(status = "FINISHED", durationMs = 12_357, result = "ok").complement)
    }

    @Test
    fun backgroundWaitStaysActive() {
        val form = loaded(status = "WAITING_FOR_BACKGROUND_WORK")

        assertEquals("Trabalhando", form.badge)
        assertTrue(form.cancelVisible)
    }

    @Test
    fun expiredStreamReadsTheRunAndStops() {
        val catalog = catalog(status = "FINISHED", result = "Health check em /health, com teste.")
        val step = open(localSecret(), catalog).finish(loaded(status = "RUNNING"), StreamEnd.Status(410, "stream_expired"))

        assertEquals("Health check em /health, com teste.", step.form.bubble)
        assertEquals(RunForm.EXPIRED, step.form.notice)
        assertFalse(step.again)
        assertFalse(step.form.wantsStream)
    }

    @Test
    fun rejectedEventIdReconnectsOnceWithoutTheHeader() {
        val runs = open(localSecret(), catalog(status = "RUNNING"))
        val first = runs.finish(loaded(status = "RUNNING").copy(lastEventId = "velho"), StreamEnd.Status(400, "invalid_last_event_id"))
        val request = streamRequest(localSecret(), "bc-1", "run-1", first.form.lastEventId)
        val second = runs.finish(first.form, StreamEnd.Status(400, "invalid_last_event_id"))

        assertTrue(first.again)
        assertNull(request.header("Last-Event-ID"))
        assertFalse(second.again)
    }

    @Test
    fun returnWithoutNetworkKeepsTheBubble() {
        val start = loaded(status = "RUNNING").copy(text = "Vou acrescentar o health check.", retriedTransport = true)
        val step = open(localSecret(), catalog()).finish(start, StreamEnd.Transport)

        assertEquals("Vou acrescentar o health check.", step.form.bubble)
        assertEquals(RunForm.OFFLINE, step.form.notice)
        assertFalse(step.again)
    }

    @Test
    fun followUpOnFinishedRunOmitsDelivery() {
        val catalog = catalog(follow = FollowOutcome.Started("run-2", "CREATING"))
        val form = loaded(status = "FINISHED", result = "feito").followUp("Cubra também o caso sem banco.")

        val session = open(localSecret(), catalog).execute(form) as Session.Run

        assertEquals("Cubra também o caso sem banco.", catalog.prompts.single())
        assertEquals(
            """{"prompt":{"text":"Cubra também o caso sem banco."}}""",
            followJson(catalog.prompts.single()),
        )
        assertEquals("run-2", session.form.runId)
        assertTrue(session.form.wantsStream)
    }

    @Test
    fun blankFollowUpDoesNotPost() {
        val catalog = catalog()
        val form = loaded(status = "FINISHED", result = "feito")

        open(localSecret(), catalog).execute(form)

        assertTrue(catalog.prompts.isEmpty())
        assertFalse(form.sendEnabled)
    }

    @Test
    fun activeRunDoesNotSend() {
        val catalog = catalog()
        val form = loaded(status = "RUNNING").followUp("agora")

        open(localSecret(), catalog).execute(form)

        assertTrue(catalog.prompts.isEmpty())
        assertFalse(form.sendEnabled)
    }

    @Test
    fun busyAgentKeepsTheSameRun() {
        val catalog = catalog(follow = FollowOutcome.Rejected(409, "agent_busy", null, null))
        val form = loaded(status = "FINISHED", result = "feito").followUp("outro")

        val session = open(localSecret(), catalog).execute(form) as Session.Run

        assertEquals("run-1", session.form.runId)
        assertEquals(RunForm.BUSY, session.form.notice)
    }

    @Test
    fun cancelActiveRun() {
        val catalog = catalog(cancel = CancelOutcome.Cancelled)
        val form = loaded(status = "RUNNING", wantsStream = true)

        val session = open(localSecret(), catalog).cancel(form) as Session.Run

        assertEquals(listOf("run-1"), catalog.cancels)
        assertEquals("Cancelada", session.form.badge)
        assertEquals(RunForm.CANCELLED_NOTICE, session.form.notice)
        assertFalse(session.form.wantsStream)
    }

    @Test
    fun finishedRunDoesNotCancel() {
        val catalog = catalog()
        val form = loaded(status = "FINISHED", result = "feito")

        open(localSecret(), catalog).cancel(form)

        assertFalse(form.cancelVisible)
        assertTrue(catalog.cancels.isEmpty())
    }

    @Test
    fun runThatCannotBeCancelledExplains() {
        val catalog = catalog(cancel = CancelOutcome.Rejected(409, "run_not_cancellable", null, null))

        val session = open(localSecret(), catalog).cancel(loaded(status = "RUNNING")) as Session.Run

        assertEquals(RunForm.NOT_CANCELLABLE, session.form.notice)
        assertEquals(1, catalog.cancels.size)
    }

    @Test
    fun followUpWaitsAndRetries() {
        val catalog =
            catalog(
                follows =
                    ArrayDeque(
                        listOf(
                            FollowOutcome.Rejected(429, "rate_limit_exceeded", 2, null),
                            FollowOutcome.Started("run-2", "CREATING"),
                        ),
                    ),
            )
        val clock = RunClock()
        val form = loaded(status = "FINISHED", result = "feito").followUp("de novo")

        val session = OpenRun(vaultWith(localSecret()), catalog, clock).execute(form) as Session.Run

        assertEquals(listOf(2_000L), clock.waits)
        assertEquals(2, catalog.prompts.size)
        assertEquals("run-2", session.form.runId)
    }

    @Test
    fun cancelWithoutRateHeadersDoesNotRetry() {
        val catalog = catalog(cancel = CancelOutcome.Rejected(429, "rate_limit_exceeded", null, null))
        val clock = RunClock()

        val session = OpenRun(vaultWith(localSecret()), catalog, clock).cancel(loaded(status = "RUNNING")) as Session.Run

        assertTrue(clock.waits.isEmpty())
        assertEquals(1, catalog.cancels.size)
        assertEquals(RunForm.LIMITED, session.form.notice)
    }

    @Test
    fun webActionExposesTheUrl() {
        val catalog = catalog()
        val runs = open(localSecret(), catalog)
        val form = loaded(webUrl = "https://cursor.com/agents/bc-1")

        assertEquals("https://cursor.com/agents/bc-1", runs.webUrl(form))
        assertTrue(catalog.agents.isEmpty())
    }

    @Test
    fun backRestoresTheList() {
        val catalog = catalog()
        val list = list()

        val session = open(localSecret(), catalog).close(loaded().copy(list = list)) as Session.Agents

        assertEquals(list.lines, session.form.lines)
        assertEquals(1, catalog.closes)
        assertTrue(catalog.agents.isEmpty())
    }

    @Test
    fun missingKeyOpensTheKeyScreen() {
        val catalog = catalog()

        val session = OpenRun(FakeVault(), catalog, RunClock()).prepare("bc-1", list())

        assertTrue(session is Session.Key)
        assertTrue(catalog.agents.isEmpty())
        assertEquals(KeyForm.needsCredential().notice, (session as Session.Key).form.notice)
    }

    @Test
    fun failedOpenDoesNotStream() {
        val catalog = catalog(agentFails = true)

        val form = (open(localSecret(), catalog).load(RunForm.opening("bc-1", list())) as Session.Run).form

        assertFalse(form.wantsStream)
        assertEquals(RunForm.OPEN_FAILED, form.notice)
    }

    @Test
    fun loadingShowsTwoBlocks() {
        val form = RunForm.opening("bc-1", list())

        assertEquals("Agente", form.title)
        assertEquals(2, form.skeletonCount)
    }

    @Test
    fun failedRunKeepsTheField() {
        val form = loaded(status = "ERROR")

        assertEquals(RunForm.FAILED_BUBBLE, form.bubble)
        assertTrue(form.showsField)
        assertEquals(RunForm.SEND_FAILED, form.sendLabel)
    }

    @Test
    fun cancelledRunWithoutTextUsesThePhrase() {
        val form = loaded(status = "CANCELLED")

        assertEquals(RunForm.CANCELLED_BUBBLE, form.bubble)
        assertEquals(RunForm.SEND, form.sendLabel)
    }

    @Test
    fun lineOpensTheRun() {
        val list = list()
        val catalog = catalog()
        val opened = AgentListActions().open(list, list.lines.single()) as Session.Run
        val loaded = open(localSecret(), catalog).load(opened.form) as Session.Run

        assertEquals("bc-1", loaded.form.agentId)
        assertEquals(listOf("bc-1"), catalog.agents)
    }

    @Test
    fun createdConversationOpensTheRun() {
        val createCatalog =
            FakeCreateCatalog().apply {
                outcomes +=
                    CreateOutcome.Created(
                        agentId = "bc-1",
                        name = "Acrescentar health check",
                        webUrl = "https://cursor.com/agents/bc-1",
                        runStatus = "CREATING",
                        repositoryUrl = "https://github.com/loja/loja-api",
                    )
            }
        val created = CreateAgent(vaultWith(localSecret()), createCatalog, RunClock()).execute(filled()) as Session.Create
        val opened = created.form.enter(created.form.conversations.single()) as Session.Run
        val catalog = catalog(status = "CREATING")
        val loaded = open(localSecret(), catalog).load(opened.form) as Session.Run

        assertEquals("Repositório remoto", created.form.title)
        assertEquals(1, createCatalog.commands.size)
        assertEquals("bc-1", loaded.form.agentId)
        assertEquals(listOf("bc-1"), catalog.agents)
        assertFalse(created.form.prompt.contains("Agente criado."))
        assertFalse(created.form.prompt.contains("A run vai instalar o ambiente antes de editar o repositório."))
    }

    @Test
    fun backRestoresTheConfiguration() {
        val remote = filled().listed("bc-1", "Acrescentar health check")
        val run = (remote.enter(remote.conversations.single()) as Session.Run).form
        val catalog = catalog()

        val session = open(localSecret(), catalog).close(run) as Session.Create

        assertEquals("Repositório remoto", session.form.title)
        assertEquals("https://github.com/loja/loja-api", session.form.repositoryUrl)
        assertEquals("main", session.form.branch)
        assertEquals("Acrescente um health check em /health.", session.form.prompt)
        assertEquals(listOf("Acrescentar health check"), session.form.conversations.map { item -> item.name })
        assertTrue(catalog.agents.isEmpty())
    }

    private fun open(
        secret: String,
        catalog: FakeRunCatalog,
    ): OpenRun = OpenRun(vaultWith(secret), catalog, RunClock())

    private fun loaded(
        status: String = "RUNNING",
        result: String? = null,
        durationMs: Long? = null,
        branch: String? = null,
        pullRequest: String? = null,
        repositoryUrl: String? = "https://github.com/loja/loja-api",
        startingRef: String? = null,
        webUrl: String? = "https://cursor.com/agents/bc-1",
        wantsStream: Boolean = false,
    ): RunForm =
        RunForm
            .opening("bc-1", list())
            .withSnapshot(
                AgentSnapshot(
                    name = "Acrescentar health check",
                    webUrl = webUrl,
                    latestRunId = "run-1",
                    repositoryUrl = repositoryUrl,
                    startingRef = startingRef,
                ),
                RunSnapshot(
                    id = "run-1",
                    status = status,
                    result = result,
                    durationMs = durationMs,
                    branch = branch,
                    pullRequest = pullRequest,
                ),
            ).copy(wantsStream = wantsStream || status == "CREATING" || status == "RUNNING" || status == "WAITING_FOR_BACKGROUND_WORK")

    private fun catalog(
        latestRunId: String? = "run-1",
        status: String = "RUNNING",
        result: String? = null,
        agentFails: Boolean = false,
        follow: FollowOutcome? = null,
        follows: ArrayDeque<FollowOutcome>? = null,
        cancel: CancelOutcome? = null,
    ): FakeRunCatalog =
        FakeRunCatalog(
            latestRunId = latestRunId,
            status = status,
            result = result,
            agentFails = agentFails,
            follows = follows ?: ArrayDeque(listOfNotNull(follow)),
            cancel = cancel,
        )

    private fun list(): AgentsForm =
        AgentsForm.loading(null).copy(
            lines = listOf(AgentLine("bc-1", "Acrescentar health check", "Em curso", "1 dez, 16:40")),
            phase = AgentsForm.Phase.Ready,
        )

    private fun filled(): CreateForm =
        CreateForm
            .opening(list(), emptyList())
            .copy(
                repositoryUrl = "https://github.com/loja/loja-api",
                branch = "main",
                prompt = "Acrescente um health check em /health.",
            )

    private fun vaultWith(secret: String): FakeVault {
        val vault = FakeVault()
        vault.save(secret, Account("Celular", null))
        return vault
    }

    private fun visible(form: RunForm): String =
        listOf(form.name, form.badge, form.bubble, form.phrase, form.notice, form.webUrl).joinToString("\n")
}

private class RunClock : Elapsed {
    val waits = mutableListOf<Long>()

    override fun nowEpochSeconds(): Long = 1_000

    override fun waitMillis(millis: Long) {
        waits += millis
    }
}

private class FakeRunCatalog(
    private val latestRunId: String?,
    private val status: String,
    private val result: String?,
    private val agentFails: Boolean,
    private val follows: ArrayDeque<FollowOutcome>,
    private val cancel: CancelOutcome?,
) : RunCatalog {
    val agents = mutableListOf<String>()
    val runs = mutableListOf<String>()
    val prompts = mutableListOf<String>()
    val cancels = mutableListOf<String>()
    var closes: Int = 0

    override fun agent(
        secret: String,
        agentId: String,
    ): AgentRead {
        agents += agentId
        if (agentFails) {
            return AgentRead.Failed
        }
        return AgentRead.Ready(
            AgentSnapshot(
                name = "Acrescentar health check",
                webUrl = "https://cursor.com/agents/bc-1",
                latestRunId = latestRunId,
                repositoryUrl = "https://github.com/loja/loja-api",
                startingRef = "main",
            ),
        )
    }

    override fun run(
        secret: String,
        agentId: String,
        runId: String,
    ): RunRead {
        runs += runId
        return RunRead.Ready(
            RunSnapshot(
                id = runId,
                status = status,
                result = result,
                durationMs = if (status == "FINISHED") 120_000 else null,
                branch = null,
                pullRequest = null,
            ),
        )
    }

    override fun follow(
        secret: String,
        agentId: String,
        prompt: String,
    ): FollowOutcome {
        prompts += prompt
        return follows.removeFirst()
    }

    override fun cancel(
        secret: String,
        agentId: String,
        runId: String,
    ): CancelOutcome {
        cancels += runId
        return cancel ?: CancelOutcome.Cancelled
    }

    override fun close() {
        closes += 1
    }
}
