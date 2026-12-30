package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.Folder
import dev.remoteagent.domain.Permission
import dev.remoteagent.domain.Question
import dev.remoteagent.domain.QuestionItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClaudeTest {
    private val tests = Permission("p-1", "Rodar este comando?", "Na pasta farmacia", "npm test -- contrato", false)
    private val bench = Bench()

    private fun opened(
        canSend: Boolean = true,
        status: String = "running",
    ): ConversationForm {
        val item = Conversation("ext-1", "1", "Orion", status)
        bench.catalog.folders = listOf(Folder("Orion", "/i", canSend = canSend))
        bench.catalog.conversations = listOf(item)
        bench.catalog.transcript = Transcript(listOf(ConversationLine("user", text = "Rode os testes")), status, true)
        return bench.spaces.open(bench.space("Orion"), item).conversation()
    }

    private fun ConversationForm.read(): ConversationForm =
        bench.conversations.received(this, bench.conversations.read(this)!!).conversation()

    private fun asked(permission: Permission = tests): ConversationForm {
        bench.catalog.permission = PermissionRead.Pending(permission)
        return opened().read()
    }

    private fun ConversationForm.reply(allow: Boolean): ConversationForm =
        bench.conversations.allowed(this, allow, bench.conversations.allow(this, allow))

    @Test
    fun allowedSpaceSendsAndShowsNoModel() {
        val form = opened(status = "finished").withPrompt("continue")
        bench.conversations.send(form)

        assertFalse(form.readOnly)
        assertTrue(form.sendEnabled)
        assertEquals("POST /runs/ext-1: continue", bench.catalog.calls.last())
        val fresh = bench.spaces.create(bench.space("Orion")).conversation()
        assertFalse(fresh.showsModel)
        assertEquals("O que o agente deve fazer em Orion?", fresh.phrase)
    }

    @Test
    fun switchedOffSpaceOnlyReads() {
        val form = opened(canSend = false).withPrompt("continue")
        bench.conversations.send(form)
        form.read()

        assertTrue(form.readOnly)
        assertFalse(bench.catalog.calls.any { call -> call.startsWith("POST") || call.contains("permissao") })
    }

    @Test
    fun pendingPermissionShowsTheCardAndDoesNotAskForTheQuestion() {
        val form = asked()

        assertEquals(tests, form.permission!!.permission)
        assertTrue(form.canStop)
        assertFalse(bench.catalog.calls.any { call -> call.contains("pergunta") })
        bench.catalog.permission = PermissionRead.None
        assertNull(form.read().permission)
        assertEquals("GET /runs/ext-1/pergunta", bench.catalog.calls.last())
    }

    @Test
    fun cursorConversationNeverAsksForPermission() {
        val item = Conversation("agent-1", "run-1", "Projetos", "running")
        bench.catalog.conversations = listOf(item)
        bench.catalog.transcript = Transcript(emptyList(), "running", true)
        bench.spaces
            .open(bench.space(), item)
            .conversation()
            .read()

        assertFalse(bench.catalog.calls.any { call -> call.contains("permissao") })
    }

    @Test
    fun replyBecomesALineThatStaysInPlace() {
        val form = asked().reply(allow = true)

        assertEquals("POST /runs/ext-1/permissao p-1 true", bench.catalog.calls.last())
        assertNull(form.permission)
        val line = ConversationItem.Noted("Permitido: npm test -- contrato")
        assertEquals(line, form.items.last())
        bench.catalog.permission = PermissionRead.None
        bench.catalog.transcript =
            Transcript(
                listOf(ConversationLine("user", text = "Rode os testes"), ConversationLine("assistant", text = "Passaram.")),
                "finished",
                true,
            )
        val shown = listOf(ConversationItem.Prompt("Rode os testes"), line, ConversationItem.Answer("Passaram."))
        assertEquals(shown, form.read().items)
    }

    @Test
    fun denyingAFileNamesTheFile() {
        val edit = Permission("p-2", "Alterar este arquivo?", "src/estoque.ts", "- a\n+ b", false)

        assertEquals(ConversationItem.Noted("Negado: src/estoque.ts"), asked(edit).reply(allow = false).items.last())
    }

    @Test
    fun lateReplyClosesTheCardAndLostReplyKeepsIt() {
        bench.catalog.answered = QuestionOutcome.Late
        val late = asked().reply(allow = true)
        bench.catalog.answered = QuestionOutcome.Unreachable
        val lost = asked().reply(allow = true)

        assertNull(late.permission)
        assertEquals("Esse pedido já foi respondido.", late.notice)
        assertEquals(PermissionForm(tests), lost.permission)
        assertEquals("O processo desta máquina não respondeu.", lost.notice)
    }

    @Test
    fun stoppingDropsTheCard() {
        val sending = asked().copy(permission = PermissionForm(tests, sending = true))

        assertFalse(sending.canStop)
        assertNull(
            bench.conversations
                .stop(asked())
                .conversation()
                .permission,
        )
    }

    @Test
    fun answeredQuestionStaysWhereItWasAsked() {
        val item = QuestionItem("Qual banco?", listOf("Postgres", "SQLite"), multiple = false)
        bench.catalog.question = QuestionRead.Pending(Question("q-1", "", listOf(item)))
        val form = opened().read().pick(0, 1)
        val answered = bench.conversations.answered(form, false, bench.conversations.answer(form, false))
        bench.catalog.question = QuestionRead.None
        bench.catalog.transcript =
            Transcript(
                listOf(ConversationLine("user", text = "Rode os testes"), ConversationLine("assistant", text = "Feito.")),
                "finished",
                true,
            )
        val items = answered.read().items

        assertEquals(ConversationItem.Asked(listOf(AnswerRow("Qual banco?", "SQLite"))), items[1])
        assertEquals(ConversationItem.Answer("Feito."), items[2])
    }

    @Test
    fun cutTextIsTold() {
        assertNull(PermissionForm(tests).cutNotice)
        assertEquals(
            "O texto foi cortado. Veja inteiro no computador.",
            PermissionForm(tests.copy(truncated = true)).cutNotice,
        )
    }
}
