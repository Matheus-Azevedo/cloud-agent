package dev.remoteagent.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MachineAddressTest {
    @Test
    fun onlyTheCableStaysWithoutEncryption() {
        val expected =
            mapOf(
                "http://127.0.0.1:8765" to "http://127.0.0.1:8765",
                "https://127.0.0.1:8765/" to "http://127.0.0.1:8765",
                "localhost:8765" to "http://localhost:8765",
                " http://192.168.0.8:8765/ " to "https://192.168.0.8:8765",
                "192.168.0.8:8765" to "https://192.168.0.8:8765",
                "http://127.0.0.1.exemplo.com" to "https://127.0.0.1.exemplo.com",
                "http://exemplo.trycloudflare.com" to "https://exemplo.trycloudflare.com",
                "" to "",
            )

        assertEquals(expected, expected.mapValues { (typed, _) -> machineAddress(typed) })
        assertEquals("https://10.0.0.2:8765", machineAddress(machineAddress("10.0.0.2:8765")))
    }

    @Test
    fun localNetworkIsWhatNoAuthoritySigns() {
        listOf("192.168.0.8", "10.0.0.2", "fe80::1", "meu-pc", "meu-pc.local").forEach { host -> assertTrue(host, isLocalNetwork(host)) }
        listOf("127.0.0.1", "localhost", "exemplo.trycloudflare.com").forEach { host -> assertFalse(host, isLocalNetwork(host)) }
    }
}
