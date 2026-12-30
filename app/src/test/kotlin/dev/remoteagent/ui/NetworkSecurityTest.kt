package dev.remoteagent.ui

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkSecurityTest {
    @Test
    fun onlyTheCableMayGoWithoutEncryption() {
        val manifest = repositoryFile("app/src/main/AndroidManifest.xml").readText()
        val rules = repositoryFile("app/src/main/res/xml/network_security_config.xml").readText()

        assertFalse(manifest.contains("usesCleartextTraffic"))
        assertTrue(manifest.contains("@xml/network_security_config"))
        assertTrue(rules.contains("<base-config cleartextTrafficPermitted=\"false\""))
        val open = Regex("<domain [^>]*>([^<]+)<").findAll(rules).map { match -> match.groupValues[1] }.toList()
        assertEquals(listOf("127.0.0.1", "localhost"), open)
    }
}
