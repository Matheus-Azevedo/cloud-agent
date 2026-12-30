package dev.remoteagent.data.api

import dev.remoteagent.application.FolderRead
import dev.remoteagent.application.LocalRunOutcome
import dev.remoteagent.application.localSecret
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class FoldersResponseTest {
    @Test
    fun bodyReadsNameAndPath() {
        val read =
            foldersFrom(
                200,
                """{"folders":[{"name":"Acme Direct","path":"/home/ana/dev/Acme/acme-direct"}]}""",
            )

        assertTrue(read is FolderRead.Ready)
        val folder = (read as FolderRead.Ready).folders.single()
        assertEquals("Acme Direct", folder.name)
        assertEquals("/home/ana/dev/Acme/acme-direct", folder.path)
    }

    @Test
    fun openRunLogHidesTheSecretAndThePrompt() {
        val secret = localSecret()
        val request =
            openRunRequest(
                secret,
                "http://192.168.0.8:8765",
                "Acme Direct",
                "acrescente um teste",
            )
        val line = httpLogLine(request!!.method, request.url.encodedPath, 201)

        assertTrue(line.contains("POST"))
        assertTrue(line.contains("/runs"))
        assertTrue(line.contains("201"))
        assertFalse(line.contains(secret))
        assertFalse(line.contains("acrescente um teste"))
        assertFalse(line.contains("Authorization"))
        assertEquals("Bearer $secret", request.header("Authorization"))
        assertEquals(
            """{"folder":"Acme Direct","prompt":"acrescente um teste"}""",
            request.body!!.let { body ->
                val buffer = okio.Buffer()
                body.writeTo(buffer)
                buffer.readUtf8()
            },
        )
    }

    @Test
    fun createdRunReadsTheAgentId() {
        val opened = localRunFrom(201, """{"agentId":"local-1","runId":"run-1","status":"running"}""")
        val missing = localRunFrom(201, """{}""")

        assertTrue(opened is LocalRunOutcome.Opened)
        val created = opened as LocalRunOutcome.Opened
        assertEquals("local-1", created.agentId)
        assertEquals("run-1", created.runId)
        assertTrue(missing is LocalRunOutcome.Unreachable)
    }

    @Test
    fun conversationLogHidesTheSecret() {
        val secret = localSecret()
        val listed = conversationsRequest(secret, "http://192.168.0.8:8765")
        val follow = followRequest(secret, "http://192.168.0.8:8765", "local-1", "run-1")
        val continued = continueRequest(secret, "http://192.168.0.8:8765", "local-1", "o próximo")
        val lines =
            listOf(listed, follow, continued).map { request ->
                httpLogLine(request!!.method, request.url.encodedPath, 200)
            }

        assertEquals(listOf("GET", "GET", "POST"), listOf(listed!!.method, follow!!.method, continued!!.method))
        assertTrue(lines[0].contains("/conversas"))
        assertTrue(lines[1].contains("/runs/local-1/run-1"))
        assertTrue(lines[2].contains("/runs/local-1"))
        lines.forEach { line ->
            assertFalse(line.contains(secret))
            assertFalse(line.contains("Authorization"))
            assertFalse(line.contains("o próximo"))
        }
        val buffer = okio.Buffer()
        continued.body!!.writeTo(buffer)
        assertEquals("""{"prompt":"o próximo"}""", buffer.readUtf8())
    }

    @Test
    fun optionalSpaceFieldsAreRead() {
        val body =
            """{"folders":[
            {"name":"Projetos","path":"/p","id":"s1","provider":"cursor","account":"pessoal",
             "accountName":"Cursor Pessoal","color":"#2563eb","dirs":[{"name":"R","path":"/p/r"},{"name":"","path":""}]},
            {"name":"Estudos","path":"/e","dirs":null}]}"""
        val (full, bare) = (foldersFrom(200, body) as FolderRead.Ready).folders

        assertEquals("s1", full.id)
        assertEquals("cursor", full.provider)
        assertEquals("Cursor Pessoal", full.accountLabel)
        assertEquals("#2563eb", full.color)
        assertEquals("R", full.dirs.single().name)
        assertNull(bare.id)
        assertNull(bare.provider)
        assertTrue(bare.dirs.isEmpty())
    }

    @Test
    fun optionalConversationFieldsAreRead() {
        val body =
            """{"conversations":[
            {"agentId":"a","runId":"r","folder":"P","status":"running","space":"s1","title":"T",
             "updatedAt":"2026-12-25T03:18:00-03:00","account":"pessoal"},
            {"agentId":"b","runId":"r","folder":"P","status":"finished","updatedAt":"ontem"}]}"""
        val (full, bare) = conversationsFrom(200, body)!!

        assertEquals("s1", full.space)
        assertEquals("T", full.title)
        assertEquals(Instant.parse("2026-12-25T06:18:00Z"), full.updatedAt)
        assertNull(bare.updatedAt)
        assertNull(bare.title)
        assertNull(conversationsFrom(502, ""))
    }

    @Test
    fun refusedSecretIsNotTheSameAsNoAnswer() {
        assertEquals(FolderRead.Refused, foldersFrom(401, ""))
        assertEquals(FolderRead.Unreachable, foldersFrom(-1, ""))
    }

    @Test
    fun conflictSeparatesReadOnlyFromTheOthers() {
        val readOnly = "Este espaço é somente leitura no celular. Continue a conversa na extensão do Claude, no computador."

        assertEquals(LocalRunOutcome.ReadOnly, localRunFrom(409, readOnly))
        assertEquals(LocalRunOutcome.ReadOnly, continueFrom(409, readOnly))
        assertEquals(LocalRunOutcome.NoPlatformKey, localRunFrom(409, "Sem chave gravada, uma run local não começa."))
        assertEquals(LocalRunOutcome.Busy, continueFrom(409, "Enviando…"))
    }

    @Test
    fun endOfTheRunBringsTheReason() {
        val read = transcriptFrom(200, """{"kind":"status","state":"error","message":"Limite de uso."}""")

        assertEquals("error", read.status)
        assertEquals("Limite de uso.", read.lines.single().text)
    }
}
