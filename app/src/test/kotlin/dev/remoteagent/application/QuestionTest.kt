package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.OptionDetail
import dev.remoteagent.domain.Question
import dev.remoteagent.domain.QuestionItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionTest {
    private val bank = QuestionItem("Qual banco?", listOf("Postgres", "SQLite"), multiple = false)
    private val end = QuestionItem("O que rodar no fim?", listOf("Testes", "Lint"), multiple = true)
    private val users = QuestionItem("Quem vai usar o cadastro?", emptyList(), multiple = false)
    private val free = Question("pergunta-4", "", listOf(users))
    private val mixed = free.copy(title = "Antes de seguir", items = listOf(bank, users))
    private val one = Question("pergunta-3", "Antes de seguir", listOf(bank))
    private val two = one.copy(items = listOf(bank, end))
    private val bench = Bench()

    private fun opened(agentId: String = "agent-1"): ConversationForm {
        val item = Conversation(agentId, "run-1", "Projetos", "running")
        bench.catalog.conversations = listOf(item)
        bench.catalog.transcript = Transcript(emptyList(), "running", true)
        return bench.spaces.open(bench.space(), item).conversation()
    }

    private fun ConversationForm.read(): ConversationForm =
        bench.conversations.received(this, bench.conversations.read(this)!!).conversation()

    private fun asked(question: Question = one): ConversationForm {
        bench.catalog.question = QuestionRead.Pending(question)
        return opened().read()
    }

    private fun ConversationForm.reply(skip: Boolean = false): ConversationForm =
        bench.conversations.answered(this, skip, bench.conversations.answer(this, skip))

    private fun questionCalls() = bench.catalog.calls.filter { call -> call.contains("pergunta") }

    @Test
    fun pendingQuestionShowsTheCard() {
        val form = asked()

        assertEquals(one, form.question!!.question)
        assertNull(form.question.title)
        assertEquals("Antes de seguir", asked(two).question!!.title)
        assertTrue(form.canStop)
        assertEquals("GET /runs/agent-1/pergunta", bench.catalog.calls.last())
    }

    @Test
    fun withoutQuestionThereIsNoCard() {
        assertNull(opened().read().question)
        assertEquals(listOf("GET /runs/agent-1/pergunta"), questionCalls())
    }

    @Test
    fun computerWithoutTheRouteIsAskedOnce() {
        bench.catalog.question = QuestionRead.Unsupported
        val form = opened().read().read()

        assertNull(form.question)
        assertNull(form.notice)
        assertTrue(form.keepsReading)
        assertEquals(1, questionCalls().size)
        assertEquals(2, bench.catalog.calls.count { call -> call == "GET /runs/agent-1/run-1" })
    }

    @Test
    fun claudeConversationDoesNotAsk() {
        opened("ext-1").read()

        assertTrue(questionCalls().isEmpty())
    }

    @Test
    fun finishedRunDoesNotAskAndDropsTheCard() {
        val form = asked()
        bench.catalog.calls.clear()
        bench.catalog.transcript = Transcript(emptyList(), "finished", true)

        assertNull(form.read().question)
        assertTrue(questionCalls().isEmpty())
    }

    @Test
    fun singleChoiceKeepsOneOptionAndDoesNotSend() {
        val form = asked()
        assertFalse(form.question!!.canAnswer)
        val picked = form.pick(0, 0).pick(0, 1)

        assertEquals(listOf("SQLite"), picked.question!!.answers)
        assertTrue(picked.question.canAnswer)
        assertFalse(bench.catalog.calls.any { call -> call.startsWith("POST") })
    }

    @Test
    fun continueWaitsForEveryQuestion() {
        val form = asked(two).pick(0, 1)

        assertFalse(form.question!!.canAnswer)
        assertTrue(form.pick(1, 0).question!!.canAnswer)
        assertFalse(
            form
                .pick(1, 0)
                .pick(1, 0)
                .question!!
                .canAnswer,
        )
    }

    @Test
    fun readingTheSameQuestionKeepsTheMarks() {
        val picked = asked().pick(0, 1)

        assertEquals(listOf("SQLite"), picked.read().question!!.answers)
        bench.catalog.question = QuestionRead.Unreachable
        assertEquals(listOf("SQLite"), picked.read().question!!.answers)
        bench.catalog.question = QuestionRead.Pending(one.copy(id = "pergunta-4"))
        assertTrue(
            picked
                .read()
                .question!!
                .picked
                .isEmpty(),
        )
    }

    @Test
    fun answerIsSentAndStaysOnScreen() {
        val form = asked().pick(0, 1).reply()

        assertEquals("POST /runs/agent-1/pergunta pergunta-3 [SQLite]", bench.catalog.calls.last())
        assertNull(form.question)
        val shown = listOf(ConversationItem.Asked(listOf(AnswerRow("Qual banco?", "SQLite"))))
        assertEquals(shown, form.items)
        bench.catalog.question = QuestionRead.None
        val line = ConversationLine("question", text = "Antes de seguir")
        bench.catalog.transcript = Transcript(listOf(line), "running", true)
        assertEquals(shown, form.read().items)
    }

    @Test
    fun severalOptionsGoInListOrder() {
        asked(two)
            .pick(0, 1)
            .pick(1, 1)
            .pick(1, 0)
            .reply()

        assertEquals("POST /runs/agent-1/pergunta pergunta-3 [SQLite, Testes, Lint]", bench.catalog.calls.last())
        val answers =
            asked(two)
                .pick(0, 1)
                .pick(1, 1)
                .pick(1, 0)
                .question!!
                .answers
        assertEquals(listOf("SQLite", "Testes, Lint"), answers)
    }

    @Test
    fun writtenAnswerIsSentAndStaysOnScreen() {
        val written = asked(free).write(0, "  A recepção \n")
        assertFalse(bench.catalog.calls.any { call -> call.startsWith("POST") })
        val form = written.reply()

        assertEquals("POST /runs/agent-1/pergunta pergunta-4 [A recepção]", bench.catalog.calls.last())
        assertNull(form.question)
        assertEquals(
            listOf(ConversationItem.Asked(listOf(AnswerRow("Quem vai usar o cadastro?", "A recepção")))),
            form.items,
        )
    }

    @Test
    fun blankTextDoesNotAnswer() {
        assertFalse(asked(free).question!!.canAnswer)
        assertFalse(asked(free).write(0, "  \n ").question!!.canAnswer)
        assertTrue(asked(free).write(0, "A").question!!.canAnswer)
    }

    @Test
    fun optionAndTextAreBothRequired() {
        val picked = asked(mixed).pick(0, 1)

        assertFalse(picked.question!!.canAnswer)
        val both = picked.write(1, "A recepção")
        assertTrue(both.question!!.canAnswer)
        assertEquals(listOf("SQLite", "A recepção"), both.question.answers)
    }

    @Test
    fun readingTheSameQuestionKeepsTheText() {
        val written = asked(free).write(0, "A rec")

        assertEquals(mapOf(0 to "A rec"), written.read().question!!.written)
        bench.catalog.question = QuestionRead.Pending(free.copy(id = "pergunta-5"))
        assertEquals(emptyMap<Int, String>(), written.read().question!!.written)
    }

    @Test
    fun lostAnswerKeepsTheTextAndSendingLocksIt() {
        bench.catalog.answered = QuestionOutcome.Unreachable
        val written = asked(free).write(0, "A recepção")

        assertEquals(written.question, written.reply().question)
        val sending = written.copy(question = written.question!!.copy(sending = QuestionForm.Sending.Answer))
        assertEquals(sending, sending.write(0, "Outra"))
    }

    @Test
    fun recommendedOptionStartsUnmarkedAndSendsOnlyItsName() {
        val details = listOf(OptionDetail(), OptionDetail("Sem servidor", recommended = true))
        val form = asked(one.copy(items = listOf(bank.copy(details = details))))

        assertTrue(form.question!!.picked.isEmpty())
        assertFalse(form.question.canAnswer)
        assertEquals(listOf("SQLite"), form.pick(0, 1).question!!.answers)
    }

    @Test
    fun skipSendsWithoutAnyMark() {
        val form = asked().reply(skip = true)

        assertEquals("POST /runs/agent-1/pergunta pergunta-3 skip", bench.catalog.calls.last())
        assertEquals(listOf(ConversationItem.Asked(listOf(AnswerRow("Qual banco?", "Pulada")))), form.items)
    }

    @Test
    fun whileSendingTheCardIsLocked() {
        val form = asked().pick(0, 1)
        val sending = form.copy(question = form.question!!.copy(sending = QuestionForm.Sending.Answer))

        assertEquals(sending, sending.pick(0, 0))
        assertFalse(sending.question!!.canAnswer)
        assertFalse(sending.canStop)
    }

    @Test
    fun lateAnswerClosesTheCard() {
        bench.catalog.answered = QuestionOutcome.Late
        val form = asked().pick(0, 1).reply()

        assertNull(form.question)
        assertEquals("Essa pergunta já foi respondida.", form.notice)
        assertTrue(form.items.isEmpty())
    }

    @Test
    fun refusedOrLostAnswerKeepsTheMarks() {
        val picked = asked().pick(0, 1)
        bench.catalog.answered = QuestionOutcome.Unreachable
        val lost = picked.reply()
        bench.catalog.answered = QuestionOutcome.Incomplete
        val refused = picked.reply()

        assertEquals(picked.question, lost.question)
        assertEquals("O processo desta máquina não respondeu.", lost.notice)
        assertEquals(picked.question, refused.question)
        assertEquals("Responda todas as perguntas.", refused.notice)
    }

    @Test
    fun questionAnsweredInTheEditorLeavesWithoutNotice() {
        val form = asked()
        bench.catalog.question = QuestionRead.None

        assertNull(form.read().question)
        assertNull(form.read().notice)
    }

    @Test
    fun stoppingTheRunDropsTheCard() {
        assertNull(
            bench.conversations
                .stop(asked())
                .conversation()
                .question,
        )
    }

    @Test
    fun answersPairWithTheNewestLineOfTheSameText() {
        val line = ConversationLine("question", text = "Antes de seguir")
        val answer = QuestionForm(one).pick(0, 0).answered(skip = false)
        val items = conversationItems(listOf(line, ConversationLine("assistant", text = "ok"), line), listOf(answer))

        assertEquals(ConversationItem.Asked(listOf(AnswerRow("Antes de seguir", null))), items.first())
        assertEquals(ConversationItem.Asked(listOf(AnswerRow("Qual banco?", "Postgres"))), items.last())
    }
}
