package dev.remoteagent.data.api

import dev.remoteagent.domain.Account
import dev.remoteagent.domain.Validation
import dev.remoteagent.repositoryFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MeResponseTest {
    @Test
    fun meBodyReadsNameAndEmail() {
        val body =
            """
            {"apiKeyName":"Celular","userEmail":"ana.ribeiro@example.com","createdAt":"2026-04-13T18:30:00.000Z"}
            """.trimIndent()

        assertEquals(
            Account("Celular", "ana.ribeiro@example.com"),
            accountFromMe(body),
        )
    }

    @Test
    fun meBodyOmitsEmail() {
        val body =
            """
            {"apiKeyName":"CI da loja","createdAt":"2026-04-13T18:30:00.000Z"}
            """.trimIndent()

        val account = accountFromMe(body)

        assertEquals("CI da loja", account?.keyName)
        assertNull(account?.email)
    }

    @Test
    fun statusMapsWithoutCallingTheNetwork() {
        val accepted =
            validationFromResponse(
                200,
                """{"apiKeyName":"Celular","userEmail":"ana.ribeiro@example.com"}""",
            )
        assertTrue(accepted is Validation.Accepted)
        assertEquals(Validation.Rejected, validationFromResponse(401, ""))
        assertEquals(Validation.Forbidden, validationFromResponse(403, ""))
        assertEquals(Validation.Unexpected, validationFromResponse(500, ""))
        assertEquals(Validation.Unexpected, validationFromResponse(200, "{}"))
        assertEquals(Validation.Offline, validationFromTransportFailure())
    }
}

class HttpLogTest {
    @Test
    fun logLineKeepsMethodPathAndStatus() {
        val line = httpLogLine("GET", "/v1/me", 200)
        val source = repositoryFile("app/src/main/kotlin/dev/remoteagent/data/api/HttpLog.kt").readText()

        assertEquals("GET /v1/me 200", line)
        assertFalse(line.contains("Authorization"))
        assertFalse(source.contains("Authorization"))
    }
}
