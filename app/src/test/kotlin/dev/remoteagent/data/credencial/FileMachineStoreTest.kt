package dev.remoteagent.data.credencial

import dev.remoteagent.application.localSecret
import dev.remoteagent.domain.Machine
import dev.remoteagent.domain.MachinePath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.nio.file.Files
import javax.crypto.KeyGenerator

class FileMachineStoreTest {
    private val secret = localSecret()
    private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val file = Files.createTempDirectory("app").toFile().resolve("machine.bin")
    private val store = FileMachineStore(file) { key }

    @Test
    fun oldFileBecomesTheNewMachine() {
        val old = """{"address":"http://127.0.0.1:8765","secret":"$secret","path":"cabo"}"""
        file.writeBytes(AesGcm().encrypt(key, old.encodeToByteArray()))

        val expected =
            Machine(secret, mapOf(MachinePath.Cable to "http://127.0.0.1:8765"), MachinePath.Cable)
        assertEquals(expected, store.load())
        store.save(store.load()!!)
        assertEquals(expected, store.load())
    }

    @Test
    fun savedMachineComesBackAndIsEncrypted() {
        val machine =
            Machine(
                secret,
                mapOf(MachinePath.Cable to "http://127.0.0.1:8765", MachinePath.Tunnel to "https://t.exemplo"),
                MachinePath.Tunnel,
            )
        store.save(machine)

        assertEquals(machine, store.load())
        assertFalse(file.readBytes().decodeToString().contains(secret))
        store.clear()
        assertFalse(file.exists())
        assertNull(store.load())
    }
}
