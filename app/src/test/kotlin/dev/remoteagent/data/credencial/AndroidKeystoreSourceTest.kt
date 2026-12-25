package dev.remoteagent.data.credencial

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertTrue
import org.junit.Test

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
