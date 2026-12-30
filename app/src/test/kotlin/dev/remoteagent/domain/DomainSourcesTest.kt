package dev.remoteagent.domain

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainSourcesTest {
    @Test
    fun domainSourcesDoNotImportAndroidHttpOrKeystore() {
        val directory = repositoryFile("app/src/main/kotlin/dev/remoteagent/domain/Folder.kt").parentFile
        val sources = directory.walkTopDown().filter { file -> file.extension == "kt" }.toList()
        val forbidden = listOf("android.", "okhttp3.", "java.security.")

        assertTrue(sources.isNotEmpty())
        val folder = sources.single { file -> file.name == "Folder.kt" }
        val conversation = sources.single { file -> file.name == "Conversation.kt" }
        val question = sources.single { file -> file.name == "Question.kt" }
        listOf(folder, conversation, question).forEach { source ->
            listOf("android", "okhttp3", "java.net", "javax.crypto").forEach { token ->
                assertFalse(source.readText().contains("import $token"))
            }
        }
        sources.forEach { source ->
            source.readLines().forEach { line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("import ")) {
                    forbidden.forEach { token ->
                        assertFalse(source.name + " importa " + token, trimmed.contains(token))
                    }
                }
            }
        }
    }
}
