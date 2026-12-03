package dev.remoteagent.ui

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRulesTest {
    @Test
    fun backupRulesExcludeTheCredentialFile() {
        val manifest = repositoryFile("app/src/main/AndroidManifest.xml").readText()
        val legacy = repositoryFile("app/src/main/res/xml/backup_rules.xml").readText()
        val rules = repositoryFile("app/src/main/res/xml/data_extraction_rules.xml").readText()

        assertTrue(manifest.contains("android:allowBackup=\"false\""))
        assertTrue(legacy.contains("credential.bin"))
        assertTrue(rules.contains("credential.bin"))
        assertTrue(rules.contains("cloud-backup"))
        assertTrue(rules.contains("device-transfer"))
    }
}
