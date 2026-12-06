package dev.remoteagent.data.api

import dev.remoteagent.application.localSecret
import dev.remoteagent.application.streamPiece
import dev.remoteagent.domain.SseReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RunResponseTest {
    @Test
    fun splitEventDeliversTheText() {
        val reader = SseReader()
        val first = reader.push("event: assistant\ndata: {\"text\":\"hea")
        val second = reader.push("lth\"}\n\n")
        val piece = streamPiece(second.single())

        assertTrue(first.isEmpty())
        assertTrue(piece is dev.remoteagent.application.StreamPiece.Assistant)
        assertEquals("health", (piece as dev.remoteagent.application.StreamPiece.Assistant).text)
    }

    @Test
    fun streamLogHidesTheSecretAndTheBody() {
        val secret = localSecret()
        val request = streamRequest(secret, "bc-1", "run-1", null)
        val line = httpLogLine(request.method, request.url.encodedPath, 200)

        assertTrue(line.contains("GET"))
        assertTrue(line.contains("/v1/agents/bc-1/runs/run-1/stream"))
        assertTrue(line.contains("200"))
        assertFalse(line.contains(secret))
        assertFalse(line.contains("Authorization"))
        assertFalse(line.contains("data:"))
    }
}
