package dev.remoteagent.data.credencial

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class LegacyCredentialTest {
    @Test
    fun discardRemovesTheOldKeyAndKeepsTheMachine() {
        val folder = Files.createTempDirectory("app").toFile()
        val old = folder.resolve("credential.bin").apply { writeBytes(byteArrayOf(1, 2, 3)) }
        val machine = folder.resolve("machine.bin").apply { writeBytes(byteArrayOf(4, 5, 6)) }

        LegacyCredential(old).discard()

        assertFalse(old.exists())
        assertTrue(machine.exists())
    }

    @Test
    fun discardWithoutOldKeyDoesNothing() {
        val folder = Files.createTempDirectory("app").toFile()
        val old = folder.resolve("credential.bin")

        LegacyCredential(old).discard()

        assertFalse(old.exists())
        assertEquals(0, folder.listFiles()?.size ?: 0)
    }
}
