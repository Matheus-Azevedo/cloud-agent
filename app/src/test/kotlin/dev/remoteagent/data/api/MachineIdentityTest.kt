package dev.remoteagent.data.api

import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLHandshakeException

class MachineIdentityTest {
    private val secret = "wsa_exemplo"
    private val base =
        OkHttpClient
            .Builder()
            .callTimeout(5, TimeUnit.SECONDS)
            .build()
    private val identity = MachineIdentity()
    private val servers = mutableListOf<MockWebServer>()

    @After
    fun close() = servers.forEach { server -> server.shutdown() }

    @Test
    fun proofMatchesTheComputer() {
        // O mesmo vetor está em `tests/test_contrato_celular.py`, no workspace-agent.
        assertEquals(
            "b03a37af6559e63896a5edca42acd323f63b28798ed1b8027891fc16434ab855",
            identityProof(secret, "abcdefghijklmnopqrstuv", "ab".repeat(32)),
        )
    }

    @Test
    fun provenComputerReceivesTheSecretOnlyAfterTheProof() {
        val held = certificate()
        val server = computer(held) { nonce -> identityProof(secret, nonce, print(held)) }
        val trust = identity.clientFor(server.pastas(), secret, base) as Trust.Proven

        assertNull(server.takeRequest().getHeader("Authorization"))
        assertEquals(200, trust.client.get(server.pastas()))
        assertEquals("Bearer $secret", server.takeRequest().getHeader("Authorization"))
        identity.clientFor(server.pastas(), secret, base)
        assertEquals("a prova vale enquanto o certificado for o mesmo", 2, server.requestCount)
    }

    @Test
    fun relayedProofIsRefusedAndTheSecretStaysHere() {
        val real = certificate()
        val server = computer(certificate()) { nonce -> identityProof(secret, nonce, print(real)) }

        assertEquals(Trust.Refused, identity.clientFor(server.pastas(), secret, base))
        assertEquals(1, server.requestCount)
        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun otherSecretIsRefused() {
        val held = certificate()
        val server = computer(held) { nonce -> identityProof("wsa_outro", nonce, print(held)) }

        assertEquals(Trust.Refused, identity.clientFor(server.pastas(), secret, base))
    }

    @Test
    fun changedCertificateFailsBeforeTheRequestLeaves() {
        val held = certificate()
        val server = computer(held) { nonce -> identityProof(secret, nonce, print(held)) }
        val trust = identity.clientFor(server.pastas(), secret, base) as Trust.Proven
        val other = computer(certificate()) { "" }

        try {
            trust.client.get(other.pastas())
            fail("aceitou outro certificado")
        } catch (error: SSLHandshakeException) {
            assertEquals(0, other.requestCount)
        }
    }

    @Test
    fun computerWithoutEncryptionIsOutdatedAndAbsentIsDown() {
        val plain = MockWebServer().also { server -> servers += server }
        plain.start()
        val url =
            plain
                .pastas()
                .newBuilder()
                .scheme("https")
                .build()
        assertEquals(Trust.Outdated, identity.clientFor(url, secret, base))

        plain.shutdown()
        assertEquals(Trust.Down, identity.clientFor(url, secret, base))
    }

    @Test
    fun answerWithoutProofIsOutdated() {
        val server = computer(certificate()) { null }

        assertEquals(Trust.Outdated, identity.clientFor(server.pastas(), secret, base))
    }

    @Test
    fun appliesOnlyToTheLocalNetwork() {
        val applies = { address: String -> identity.applies(foldersRequest(secret, address)!!.url) }

        assertTrue(applies("http://192.168.0.8:8765"))
        assertEquals(listOf(false, false), listOf("http://127.0.0.1:8765", "https://exemplo.trycloudflare.com").map(applies))
    }

    private fun certificate(): HeldCertificate = HeldCertificate.Builder().commonName("workspace-agent").build()

    private fun print(held: HeldCertificate): String =
        MessageDigest
            .getInstance("SHA-256")
            .digest(held.certificate.encoded)
            .joinToString("") { byte -> "%02x".format(byte) }

    private fun computer(
        held: HeldCertificate,
        proof: (String) -> String?,
    ): MockWebServer {
        val server = MockWebServer()
        servers += server
        val tls = HandshakeCertificates.Builder().heldCertificate(held).build()
        server.useHttps(tls.sslSocketFactory(), false)
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val url = request.requestUrl!!
                    if (url.encodedPath != "/v1/identidade") {
                        return MockResponse().setBody("{}")
                    }
                    val body = proof(url.queryParameter("n")!!) ?: return MockResponse().setResponseCode(404)
                    return MockResponse().setBody("""{"proof":"$body"}""")
                }
            }
        server.start()
        return server
    }

    private fun MockWebServer.pastas(): HttpUrl = url("/v1/pastas")

    private fun OkHttpClient.get(url: HttpUrl): Int =
        newCall(
            Request
                .Builder()
                .url(url)
                .header("Authorization", "Bearer $secret")
                .build(),
        ).execute().use { response -> response.code }
}
