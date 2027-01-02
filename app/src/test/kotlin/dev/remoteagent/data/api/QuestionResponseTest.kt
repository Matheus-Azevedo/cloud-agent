package dev.remoteagent.data.api

import dev.remoteagent.application.QuestionOutcome
import dev.remoteagent.application.QuestionRead
import dev.remoteagent.application.localSecret
import dev.remoteagent.domain.OptionDetail
import dev.remoteagent.domain.Question
import dev.remoteagent.domain.QuestionItem
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionResponseTest {
    private val address = "http://192.168.0.8:8765"

    private fun Request.text(): String {
        val buffer = okio.Buffer()
        body!!.writeTo(buffer)
        return buffer.readUtf8()
    }

    @Test
    fun questionIsRead() {
        val body =
            """{"id":"pergunta-3","title":"Antes de seguir","questions":[""" +
                """{"prompt":"Qual banco?","options":["Postgres","SQLite"],"multiple":false}]}"""
        val item = QuestionItem("Qual banco?", listOf("Postgres", "SQLite"), multiple = false)

        assertEquals(
            QuestionRead.Pending(Question("pergunta-3", "Antes de seguir", listOf(item))),
            questionFrom(200, body),
        )
    }

    private fun firstItem(fields: String): QuestionItem {
        val body = """{"id":"pergunta-4","questions":[{"prompt":"Qual banco?",$fields}]}"""
        return (questionFrom(200, body) as QuestionRead.Pending).question.items.single()
    }

    @Test
    fun questionWithoutOptionsIsOpen() {
        assertTrue(firstItem(""""options":[]""").open)
        assertFalse(firstItem(""""options":["SQLite"]""").open)
    }

    @Test
    fun detailsFollowTheOptions() {
        val options = """"options":["SQLite","Postgres"]"""
        val both = """$options,"details":[{"description":"Sem servidor","recommended":true},{}]"""

        assertEquals(listOf(OptionDetail("Sem servidor", true), OptionDetail()), firstItem(both).details)
        assertEquals(emptyList<OptionDetail>(), firstItem(options).details)
    }

    @Test
    fun detailsOfAnotherSizeAreIgnored() {
        val item = firstItem(""""options":["SQLite","Postgres"],"details":[{"recommended":true}]""")

        assertEquals(emptyList<OptionDetail>(), item.details)
        assertEquals(listOf("SQLite", "Postgres"), item.options)
    }

    @Test
    fun statusSeparatesNoQuestionFromNoRouteAndNoAnswer() {
        assertEquals(QuestionRead.None, questionFrom(204, ""))
        assertEquals(QuestionRead.Unsupported, questionFrom(404, "Essa run não existe."))
        assertEquals(QuestionRead.Unreachable, questionFrom(-1, ""))
        assertEquals(QuestionRead.Unreachable, questionFrom(200, "<html>"))
        assertEquals(
            listOf(
                QuestionOutcome.Accepted,
                QuestionOutcome.Incomplete,
                QuestionOutcome.Late,
                QuestionOutcome.Unreachable,
            ),
            listOf(200, 400, 409, -1).map(::answerFrom),
        )
    }

    @Test
    fun answerAndSkipBodies() {
        val secret = localSecret()

        assertEquals(
            """{"id":"pergunta-3","answers":["Testes, Lint"]}""",
            answerRequest(secret, address, "agent-1", "pergunta-3", listOf("Testes, Lint"))!!.text(),
        )
        assertEquals(
            """{"id":"pergunta-3","skip":true}""",
            answerRequest(secret, address, "agent-1", "pergunta-3", null)!!.text(),
        )
    }

    @Test
    fun questionLogHidesTheSecretAndTheTexts() {
        val secret = localSecret()
        val read = questionRequest(secret, address, "agent-1")!!
        val answer = answerRequest(secret, address, "agent-1", "pergunta-3", listOf("SQLite"))!!
        val lines = listOf(read, answer).map { request -> httpLogLine(request.method, request.url.encodedPath, 200) }

        assertEquals(listOf("GET /v1/runs/agent-1/pergunta 200", "POST /v1/runs/agent-1/pergunta 200"), lines)
        assertEquals("Bearer $secret", answer.header("Authorization"))
        lines.forEach { line ->
            listOf(secret, "Qual banco?", "SQLite", "Authorization").forEach { text ->
                assertFalse(line.contains(text))
            }
        }
    }
}
