package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.Folder
import dev.remoteagent.domain.FolderCommand
import dev.remoteagent.domain.MachinePath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationTest {
    private val listed = Conversation("agent-1", "run-1", "Projetos", "running", title = "Remover a nuvem")

    private fun Bench.opened(item: Conversation = listed): ConversationForm {
        catalog.conversations = listOf(item)
        return spaces.open(space(), item).conversation()
    }

    private fun Bench.read(form: ConversationForm): Session = conversations.received(form, conversations.read(form)!!)

    private fun Bench.fresh(): ConversationForm = spaces.create(space()).conversation()

    private fun user(text: String) = ConversationLine("user", text = text)

    private fun tool(
        name: String,
        state: String,
    ) = ConversationLine("tool", name = name, state = state)

    @Test
    fun openingReadsTheRunWithoutPost() {
        val bench = Bench()
        bench.catalog.transcript = Transcript(listOf(ConversationLine("assistant", text = "olha")), "finished", true)
        val form = bench.read(bench.opened()).conversation()

        assertEquals("GET /runs/agent-1/run-1", bench.catalog.calls.last())
        assertFalse(bench.catalog.calls.any { call -> call.startsWith("POST") })
        assertEquals(listOf(ConversationItem.Answer("olha")), form.items)
        assertEquals("Terminada", form.endLabel)
    }

    @Test
    fun repeatedSendKeepsTheIdUntilItOpens() {
        val bench = Bench()
        bench.catalog.outcome = LocalRunOutcome.Unreachable
        val lost = bench.conversations.send(bench.fresh().withPrompt("oi")).conversation()
        val again = bench.conversations.send(lost).conversation()
        val changed = bench.conversations.send(again.withPrompt("outro")).conversation()
        bench.catalog.outcome = LocalRunOutcome.Opened("agent-9", "run-9")
        val opened = bench.conversations.send(changed).conversation()
        bench.conversations.send(opened.copy(status = "finished").withPrompt("outro"))
        val ids = bench.catalog.sendIds

        assertEquals("oi", lost.prompt)
        assertEquals(ids[0], ids[1])
        assertEquals(ids[2], ids[3])
        assertNull(opened.attempt)
        assertEquals(3, ids.toSet().size)
    }

    @Test
    fun barShowsTitleSpaceAndAccount() {
        val bench = Bench()
        bench.catalog.folders = listOf(Folder("Projetos", "/p", accountName = "Cursor Pessoal"))
        val form = bench.opened()

        assertEquals("Remover a nuvem", form.title)
        assertEquals("Projetos · Cursor Pessoal", form.subtitle)
    }

    @Test
    fun withoutTitleTheFirstPromptIsUsedInOneLine() {
        val form = Bench().opened(listed.copy(title = null))

        assertEquals("Projetos", form.title)
        assertEquals("explica o teste", form.copy(lines = listOf(user("explica\no teste"))).title)
        assertEquals("Projetos", form.subtitle)
    }

    @Test
    fun runningConversationIsLive() {
        val bench = Bench()
        bench.catalog.transcript = Transcript(emptyList(), "running", true)
        val form = bench.read(bench.opened()).conversation()

        assertTrue(form.keepsReading)
        assertEquals("Ao vivo", form.liveLabel)
        assertTrue(form.canStop)
        assertFalse(form.copy(prompt = "outro").sendEnabled)
        assertEquals("Rodando", conversationStatusLabel("running"))
    }

    @Test
    fun theListTellsIfTheConversationIsOpenOnTheComputer() {
        val label = { status: String, open: Boolean? ->
            conversationListLabel(Conversation("a", "r", "Projetos", status, open = open))
        }

        assertEquals("Aberta", label("finished", true))
        assertEquals("Fechada", label("finished", false))
        assertEquals("Fechada", label("cancelled", false))
        assertEquals("Rodando", label("running", true))
        assertEquals("Erro", label("error", true))
        assertEquals("computador que ainda não diz", "Terminada", label("finished", null))
    }

    @Test
    fun readingKeepsWhatWasTyped() {
        val bench = Bench()
        val form = bench.opened()
        val reading = bench.conversations.read(form)!!
        val typed = form.withPrompt("rascunho")

        assertEquals(
            "rascunho",
            bench.conversations
                .received(typed, reading)
                .conversation()
                .prompt,
        )
    }

    @Test
    fun readingOfAnotherRunIsIgnored() {
        val bench = Bench()
        val form = bench.opened()
        val reading = bench.conversations.read(form)!!
        val moved = form.copy(runId = "run-2")

        assertEquals(moved, bench.conversations.received(moved, reading).conversation())
    }

    @Test
    fun failedReadingAsksBeforeSwitching() {
        val bench = Bench(mapOf(MachinePath.Wifi to WIFI, MachinePath.Tunnel to TUNNEL))
        val form = bench.opened()
        bench.catalog.down(WIFI)
        bench.catalog.transcript = Transcript(emptyList(), "", false)
        val session = bench.read(form)

        assertEquals(MachinePath.Tunnel, session.sheet!!.alternative)
        assertFalse(session.conversation().link.up)
        assertEquals(Notices.UNREACHABLE, session.conversation().notice)
        bench.catalog.transcript = Transcript(emptyList(), "finished", true)
        assertNull(bench.read(session.conversation()).conversation().notice)
    }

    @Test
    fun toolsInARowBecomeOneLine() {
        val items = conversationItems((1..12).map { number -> tool("shell $number", "completed") })

        assertEquals("12 ferramentas", (items.single() as ConversationItem.Tools).summary)
    }

    @Test
    fun startAndEndOfAToolCountOnce() {
        val lines =
            listOf(
                tool("shell", "running"),
                ConversationLine("thinking", text = "hum"),
                tool("shell", "completed"),
                tool("edit", "completed"),
                tool("edit", "completed"),
            )
        val tools = conversationItems(lines).single() as ConversationItem.Tools

        assertEquals(listOf("shell", "edit", "edit"), tools.uses.map { use -> use.name })
        assertTrue(tools.uses.all { use -> use.state == "completed" })
    }

    @Test
    fun textSplitsTheToolGroups() {
        val lines =
            listOf(
                user("comece"),
                tool("glob", "completed"),
                ConversationLine("assistant", text = "Olá"),
                ConversationLine("assistant", text = " mundo"),
                tool("shell", "error"),
            )
        val items = conversationItems(lines)

        assertEquals(4, items.size)
        assertEquals(ConversationItem.Answer("Olá mundo"), items[2])
        assertEquals("1 ferramenta", (items[3] as ConversationItem.Tools).summary)
    }

    @Test
    fun firstMessageOpensTheRunInTheSpace() {
        val bench = Bench()
        val form = bench.conversations.send(bench.fresh().withPrompt("explica o teste")).conversation()

        assertEquals("POST /runs Projetos: explica o teste", bench.catalog.calls.last())
        assertEquals("agent-9", form.agentId)
        assertEquals("", form.prompt)
        assertEquals("explica o teste", form.title)
        assertTrue(form.keepsReading)
        val back = bench.conversations.close(form) as Session.Space
        assertEquals(
            "explica o teste",
            back.form.conversations
                .first()
                .title,
        )
        assertTrue(
            back.form.conversations
                .first()
                .running,
        )
    }

    @Test
    fun nextMessageGoesToTheAgent() {
        val bench = Bench()
        bench.catalog.outcome = LocalRunOutcome.Opened("agent-1", "run-2")
        val form = bench.opened(listed.copy(status = "finished")).withPrompt("continua")
        val sent = bench.conversations.send(form).conversation()

        assertEquals("POST /runs/agent-1: continua", bench.catalog.calls.last())
        assertEquals("run-2", sent.runId)
    }

    @Test
    fun refusalsKeepThePrompt() {
        val expected =
            mapOf(
                LocalRunOutcome.Busy to "Já existe uma run.",
                LocalRunOutcome.ReadOnly to "Este espaço ainda não recebe mensagens pelo celular.",
                LocalRunOutcome.NeedPrompt to "Informe o prompt.",
                LocalRunOutcome.MissingFolder to "Esse diretório não está na lista.",
                LocalRunOutcome.NoPlatformKey to "Sem chave gravada, uma run local não começa.",
                LocalRunOutcome.NotStarted to "A run não começou.",
                LocalRunOutcome.Unreachable to "O processo desta máquina não respondeu.",
            )
        expected.forEach { (outcome, notice) ->
            val bench = Bench()
            bench.catalog.outcome = outcome
            val form = bench.conversations.send(bench.fresh().withPrompt("revise o contrato")).conversation()

            assertEquals(notice, form.notice)
            assertEquals("revise o contrato", form.prompt)
            assertFalse(form.sending)
        }
    }

    @Test
    fun blankPromptDoesNotPost() {
        val bench = Bench()
        bench.conversations.send(bench.fresh().withPrompt("  "))

        assertFalse(bench.catalog.calls.any { call -> call.startsWith("POST") })
    }

    @Test
    fun claudeConversationIsReadOnly() {
        val bench = Bench()
        val form = bench.opened(Conversation("ext-1", "1", "Projetos", "finished")).withPrompt("oi")
        bench.conversations.send(form)

        assertTrue(form.readOnly)
        assertFalse(form.sendEnabled)
        assertFalse(bench.catalog.calls.any { call -> call.startsWith("POST") })
    }

    @Test
    fun stopCancelsTheRunAndUpdatesTheList() {
        val bench = Bench()
        val stopped = bench.conversations.stop(bench.opened()).conversation()

        assertEquals("POST /runs/agent-1/run-1/cancel", bench.catalog.calls.last())
        assertEquals("cancelled", stopped.status)
        val before = bench.catalog.calls.size
        val back = bench.conversations.close(stopped) as Session.Space
        assertEquals(
            "cancelled",
            back.form.conversations
                .single()
                .status,
        )
        assertEquals(
            "Remover a nuvem",
            back.form.conversations
                .single()
                .title,
        )
        assertEquals(before, bench.catalog.calls.size)
    }

    @Test
    fun modelChipOnlyInNewConversations() {
        val bench = Bench()

        assertTrue(bench.fresh().showsModel)
        assertEquals("Auto", bench.fresh().model.label)
        assertFalse(bench.opened().showsModel)
    }

    @Test
    fun pickingAModelSavesAndARefusalRestores() {
        val bench = Bench()
        val fast = ModelParameter("fast", "Fast", listOf(ModelParameterValue("true", "Sim")), "false")
        bench.catalog.models =
            LocalModels.Ready(listOf(ModelChoice("opus", "Opus", listOf(fast))), null, emptyList(), false)
        val before = bench.fresh().model.received(bench.conversations.models())
        val picked = before.pick("opus")
        val form = bench.fresh().copy(model = picked.copy(saving = true), prompt = "oi")

        assertTrue(bench.conversations.saveModel(picked))
        assertEquals("POST /modelos opus", bench.catalog.calls.last())
        assertFalse(form.sendEnabled)
        val saved = bench.conversations.modelSaved(form, before, true)
        assertEquals("Opus", saved.model.label)
        assertTrue(saved.sendEnabled)
        assertTrue(
            picked
                .pickParam("fast", "true")
                .rows
                .single()
                .switchedOn,
        )
        val refused = bench.conversations.modelSaved(form, before, false)
        assertEquals("Auto", refused.model.label)
        assertEquals(Notices.UNKNOWN_MODEL, refused.notice)
    }

    @Test
    fun slashShowsTheFolderCommands() {
        val commands = listOf(FolderCommand("/opsx-fluxo", "Fluxo"), FolderCommand("/opsx-apply", "Implementar"))
        val form = Bench().fresh().copy(commands = commands, commandsReady = true, prompt = "/ops")

        assertEquals(listOf("/opsx-fluxo", "/opsx-apply"), form.visibleCommands.map { command -> command.name })
        assertFalse(form.withPrompt("/opsx-fluxo").showsCommandMenu)
        assertEquals("Nenhum comando nesta pasta.", form.copy(commands = emptyList(), prompt = "/").commandNotice)
    }

    @Test
    fun failedRunShowsTheReason() {
        val bench = Bench()
        bench.catalog.transcript =
            Transcript(listOf(ConversationLine("status", text = "Limite de uso.", state = "error")), "error", true)
        val form = bench.read(bench.opened()).conversation()

        assertEquals("Erro", form.endLabel)
        assertEquals("Limite de uso.", form.endReason)
        assertNull(form.copy(sending = true).endReason)
    }

    @Test
    fun autoAppearsOnce() {
        val listed =
            LocalModels.Ready(
                listOf(ModelChoice("default", "Auto"), ModelChoice("auto-smart", "Auto"), ModelChoice("opus", "Opus")),
                null,
                emptyList(),
                false,
            )

        assertEquals(listOf("opus"), ModelForm().received(listed).models.map { model -> model.id })
    }
}
