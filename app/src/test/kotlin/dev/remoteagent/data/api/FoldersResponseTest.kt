package dev.remoteagent.data.api

import dev.remoteagent.application.FolderRead
import dev.remoteagent.application.localSecret
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldersResponseTest {
    @Test
    fun bodyReadsNameAndPath() {
        val read =
            foldersFrom(
                200,
                """{"folders":[{"name":"Neoron Direct","path":"/home/ana/dev/Neoron/neoron-direct"}]}""",
            )

        assertTrue(read is FolderRead.Ready)
        val folder = (read as FolderRead.Ready).folders.single()
        assertEquals("Neoron Direct", folder.name)
        assertEquals("/home/ana/dev/Neoron/neoron-direct", folder.path)
    }

    @Test
    fun openRunLogHidesTheSecretAndThePrompt() {
        val secret = localSecret()
        val request =
            openRunRequest(
                secret,
                "http://192.168.0.8:8765",
                "Neoron Direct",
                "acrescente um teste",
            )
        val line = httpLogLine(request!!.method, request.url.encodedPath, 201)

        assertTrue(line.contains("POST"))
        assertTrue(line.contains("/runs"))
        assertTrue(line.contains("201"))
        assertFalse(line.contains(secret))
        assertFalse(line.contains("acrescente um teste"))
        assertFalse(line.contains("Authorization"))
        assertEquals("Bearer $secret", request.header("Authorization"))
        assertEquals(
            """{"folder":"Neoron Direct","prompt":"acrescente um teste"}""",
            request.body!!.let { body ->
                val buffer = okio.Buffer()
                body.writeTo(buffer)
                buffer.readUtf8()
            },
        )
    }

    @Test
    fun createdRunReadsTheAgentId() {
        val opened = localRunFrom(201, """{"agentId":"local-1","runId":"run-1","status":"running"}""")
        val missing = localRunFrom(201, """{}""")

        assertTrue(opened is dev.remoteagent.application.LocalRunOutcome.Opened)
        val created = opened as dev.remoteagent.application.LocalRunOutcome.Opened
        assertEquals("local-1", created.agentId)
        assertEquals("run-1", created.runId)
        assertTrue(missing is dev.remoteagent.application.LocalRunOutcome.Unreachable)
    }

    @Test
    fun conversationLogHidesTheSecret() {
        val secret = localSecret()
        val listed = conversationsRequest(secret, "http://192.168.0.8:8765")
        val follow = followRequest(secret, "http://192.168.0.8:8765", "local-1", "run-1")
        val continued = continueRequest(secret, "http://192.168.0.8:8765", "local-1", "o próximo")
        val lines =
            listOf(listed, follow, continued).map { request ->
                httpLogLine(request!!.method, request.url.encodedPath, 200)
            }

        assertEquals(listOf("GET", "GET", "POST"), listOf(listed!!.method, follow!!.method, continued!!.method))
        assertTrue(lines[0].contains("/conversas"))
        assertTrue(lines[1].contains("/runs/local-1/run-1"))
        assertTrue(lines[2].contains("/runs/local-1"))
        lines.forEach { line ->
            assertFalse(line.contains(secret))
            assertFalse(line.contains("Authorization"))
            assertFalse(line.contains("o próximo"))
        }
        val buffer = okio.Buffer()
        continued.body!!.writeTo(buffer)
        assertEquals("""{"prompt":"o próximo"}""", buffer.readUtf8())
    }
}
