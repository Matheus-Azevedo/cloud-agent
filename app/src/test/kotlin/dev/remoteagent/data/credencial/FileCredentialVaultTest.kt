package dev.remoteagent.data.credencial

import dev.remoteagent.application.localSecret
import dev.remoteagent.domain.Account
import dev.remoteagent.repositoryFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import javax.crypto.KeyGenerator

class FileCredentialVaultTest {
    @Test
    fun encryptedFileOmitsTheSecretAndDeleteRemovesIt() {
        val secret = localSecret()
        val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        val file = Files.createTempDirectory("cofre").resolve("credential.bin").toFile()
        val vault = FileCredentialVault(file) { key }
        val account = Account("Celular", "ana.ribeiro@example.com")

        vault.save(secret, account)
        val stored = file.readBytes()
        val plaintext = AesGcm().decrypt(key, stored)

        assertFalse(String(stored, Charsets.UTF_8).contains(secret))
        assertTrue(String(plaintext, Charsets.UTF_8).contains(secret))
        assertEquals(account, vault.load())
        assertEquals(secret, vault.readSecret())
        vault.delete()
        assertFalse(file.exists())
        assertNull(vault.load())
        assertNull(vault.readSecret())
    }
}

class AndroidKeystoreSourceTest {
    @Test
    fun keystoreAdapterNamesTheAlias() {
        val source =
            repositoryFile(
                "app/src/main/kotlin/dev/remoteagent/data/credencial/AndroidKeystoreKeys.kt",
            ).readText()

        assertTrue(source.contains("AndroidKeyStore"))
        assertTrue(source.contains("dev.remoteagent.api-key"))
    }
}
