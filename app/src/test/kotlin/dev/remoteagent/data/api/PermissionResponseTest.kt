package dev.remoteagent.data.api

import dev.remoteagent.application.FolderRead
import dev.remoteagent.application.LocalRunOutcome
import dev.remoteagent.application.PermissionRead
import dev.remoteagent.application.localSecret
import dev.remoteagent.domain.Permission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PermissionResponseTest {
    private val address = "http://192.168.0.8:8765"

    @Test
    fun permissionIsRead() {
        val body = """{"id":"p-1","title":"Alterar este arquivo?","where":"src/a.ts","preview":"- a","truncated":true}"""

        assertEquals(
            PermissionRead.Pending(Permission("p-1", "Alterar este arquivo?", "src/a.ts", "- a", true)),
            permissionFrom(200, body),
        )
        assertEquals(PermissionRead.None, permissionFrom(204, ""))
        assertEquals(PermissionRead.None, permissionFrom(404, ""))
        assertEquals(PermissionRead.Unreachable, permissionFrom(200, "<html>"))
        assertEquals(PermissionRead.Unreachable, permissionFrom(-1, ""))
    }

    @Test
    fun replyCarriesOnlyTheIdAndTheChoice() {
        val request = allowRequest(localSecret(), address, "ext-1", "p-1", allow = false)!!
        val buffer = okio.Buffer()
        request.body!!.writeTo(buffer)

        assertEquals("""{"id":"p-1","allow":false}""", buffer.readUtf8())
        assertEquals(
            "POST /v1/runs/ext-1/permissao 200",
            httpLogLine(request.method, request.url.encodedPath, 200),
        )
    }

    @Test
    fun spaceSaysIfItAcceptsThePhone() {
        val body = """{"folders":[{"name":"Orion","path":"/i","canSend":true},{"name":"Lab","path":"/l"}]}"""
        val folders = (foldersFrom(200, body) as FolderRead.Ready).folders

        assertEquals(true, folders[0].canSend)
        assertNull(folders[1].canSend)
    }

    @Test
    fun claudeRefusalShowsTheComputerText() {
        val body = """{"error":{"code":"claude_not_ready","message":"Entre pela extensão do Claude, no computador."}}"""

        assertEquals(LocalRunOutcome.Told("Entre pela extensão do Claude, no computador."), continueFrom(409, body))
    }
}
