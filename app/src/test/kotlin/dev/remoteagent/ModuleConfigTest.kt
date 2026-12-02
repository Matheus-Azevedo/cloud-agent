package dev.remoteagent

import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleConfigTest {
    @Test
    fun moduleDeclaresMinSdk26AndPackage() {
        val text = repositoryFile("app/build.gradle.kts").readText()

        assertTrue(text.contains("minSdk = 26"))
        assertTrue(text.contains("\"dev.remoteagent\""))
    }

    @Test
    fun testTaskDependsOnKtlintCheck() {
        val text = repositoryFile("app/build.gradle.kts").readText()

        assertTrue(text.contains("tasks.named(\"test\")"))
        assertTrue(text.contains("dependsOn(\"ktlintCheck\")"))
    }
}
