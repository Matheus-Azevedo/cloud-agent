package dev.remoteagent

import org.junit.Assert.assertNotEquals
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
    fun publishedAndTestAppsAreDifferentApps() {
        val text = repositoryFile("app/build.gradle.kts").readText()
        val script = repositoryFile("scripts/publicar-app").readText()
        val names = listOf("main", "debug").map { set -> repositoryFile("app/src/$set/res/values/strings.xml").readText() }

        assertTrue(text.contains("applicationId = \"io.github.matheus_azevedo.cloudagent\""))
        assertTrue(script.contains("ID=\"io.github.matheus_azevedo.cloudagent\""))
        assertTrue(text.contains("variant.applicationId.set(\"dev.remoteagent\")"))
        assertNotEquals(names[0], names[1])
    }

    @Test
    fun testTaskDependsOnKtlintCheck() {
        val text = repositoryFile("app/build.gradle.kts").readText()

        assertTrue(text.contains("tasks.named(\"test\")"))
        assertTrue(text.contains("dependsOn(\"ktlintCheck\")"))
    }
}
