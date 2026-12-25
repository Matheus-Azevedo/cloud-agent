package dev.remoteagent.data.api

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class HttpLogTest {
    @Test
    fun logLineKeepsMethodPathAndStatus() {
        val line = httpLogLine("GET", "/pastas", 200)
        val source = repositoryFile("app/src/main/kotlin/dev/remoteagent/data/api/HttpLog.kt").readText()

        assertEquals("GET /pastas 200", line)
        assertFalse(line.contains("Authorization"))
        assertFalse(source.contains("Authorization"))
    }
}
