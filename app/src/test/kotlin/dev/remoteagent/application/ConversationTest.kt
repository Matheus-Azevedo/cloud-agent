package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.Folder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationTest {
    @Test
    fun twoConversationsShowFolderAndStatus() {
        val catalog = catalog()
        catalog.conversations =
            listOf(
                Conversation("a", "r1", "Neoron Direct", "running"),
                Conversation("a2", "r2", "Neoron Direct", "finished"),
            )
        val form = folders(OpenFolders(saved(), catalog).load(FoldersForm.asking(ready())))

        assertEquals("Diretórios", form.foldersLabel)
        assertEquals("Conversas", form.conversationsLabel)
        assertEquals(2, form.conversations.size)
        assertEquals("Em andamento", conversationStatusLabel(form.conversations[0].status))
        assertEquals("Terminada", conversationStatusLabel(form.conversations[1].status))
        assertTrue(catalog.cloud.isEmpty())
    }

    @Test
    fun emptyConversationsShowTheCopy() {
        val form = folders(OpenFolders(saved(), catalog()).load(FoldersForm.asking(ready())))

        assertTrue(form.conversations.isEmpty())
        assertEquals("Nenhuma conversa ainda.", form.emptyConversations)
    }

    @Test
    fun lineOpensTheRunWithoutPost() {
        val catalog = catalog()
        catalog.transcript = Transcript(listOf(ConversationLine("assistant", text = "olha")), "finished", true)
        val listed = folders(OpenFolders(saved(), catalog).load(FoldersForm.asking(ready())))
        val session =
            OpenConversation(saved(), catalog).open(
                listed,
                ConversationRef("agent-1", "run-1", "Neoron Direct", "finished"),
            )
        val form = (session as Session.Conversation).form

        assertEquals("GET", catalog.reads.single().method)
        assertEquals("agent-1", catalog.reads.single().agentId)
        assertTrue(catalog.opens.isEmpty())
        assertEquals("olha", form.lines.single().text)
    }

    @Test
    fun readingShowsTextToolAndProcessing() {
        val catalog = catalog()
        catalog.transcript =
            Transcript(
                listOf(
                    ConversationLine("assistant", text = "olha o teste"),
                    ConversationLine("tool", name = "Shell", state = "done"),
                    ConversationLine("status", state = "running"),
                ),
                "running",
                true,
            )
        val form = conversation(catalog)

        assertEquals("olha o teste", form.lines[0].text)
        assertEquals("Shell", form.lines[1].name)
        assertEquals("done", form.lines[1].state)
        assertTrue(form.showsProcessing)
        assertTrue(form.keepsReading)
        assertFalse(form.sendEnabled)
    }

    @Test
    fun assistantPiecesBecomeOneMessage() {
        val form =
            conversation(catalog()).copy(
                lines =
                    listOf(
                        ConversationLine("assistant", text = "Olá"),
                        ConversationLine("assistant", text = " mundo"),
                        ConversationLine("tool", name = "Shell", state = "done"),
                    ),
                status = "finished",
                prompt = "continua",
            )

        assertEquals("Olá mundo", form.messages[0].text)
        assertEquals("Shell", form.messages[1].name)
        assertTrue(form.sendEnabled)
    }

    @Test
    fun sendingLocksTheButtonAndShowsProcessing() {
        val form = conversation(catalog()).copy(status = "finished", prompt = "de novo", sending = true)

        assertTrue(form.showsProcessing)
        assertTrue(form.busy)
        assertFalse(form.sendEnabled)
    }

    @Test
    fun leavingClearsTheReadingFlagOnTheCaller() {
        val form = conversation(catalog()).copy(status = "running")
        val closed = OpenConversation(saved(), catalog()).close(form)

        assertTrue(closed is Session.Folders)
        assertFalse((closed as Session.Folders).form.showsPrompt)
    }

    @Test
    fun followUpPostsToTheAgent() {
        val catalog = catalog()
        catalog.outcome = LocalRunOutcome.Opened("agent-1", "run-2")
        val listed = folders(OpenFolders(saved(), catalog).load(FoldersForm.asking(ready())))
        val opened =
            (
                OpenConversation(saved(), catalog).open(
                    listed,
                    ConversationRef("agent-1", "run-1", "Neoron Direct", "finished"),
                ) as Session.Conversation
            ).form
        val session = OpenConversation(saved(), catalog).send(opened.copy(prompt = "explica o teste"))
        val form = (session as Session.Conversation).form

        assertEquals("agent-1", catalog.continuations.single().agentId)
        assertEquals("explica o teste", catalog.continuations.single().prompt)
        assertEquals("run-2", form.runId)
    }

    @Test
    fun busyRunShowsTheNotice() {
        val catalog = catalog()
        catalog.outcome = LocalRunOutcome.Busy
        val listed = folders(OpenFolders(saved(), catalog).load(FoldersForm.asking(ready())))
        val opened =
            (
                OpenConversation(saved(), catalog).open(
                    listed,
                    ConversationRef("agent-1", "run-1", "Neoron Direct", "running"),
                ) as Session.Conversation
            ).form
        val session = OpenConversation(saved(), catalog).send(opened.copy(prompt = "de novo"))

        assertEquals(ConversationForm.BUSY, (session as Session.Conversation).form.notice)
    }

    private fun conversation(catalog: ListingCatalog): ConversationForm {
        val listed = folders(OpenFolders(saved(), catalog).load(FoldersForm.asking(ready())))
        val session =
            OpenConversation(saved(), catalog).open(
                listed,
                ConversationRef("agent-1", "run-1", "Neoron Direct", "running"),
            )
        return (session as Session.Conversation).form
    }

    private fun folders(session: Session): FoldersForm = (session as Session.Folders).form

    private fun ready(): AgentsForm =
        AgentsForm.loading(null).copy(
            phase = AgentsForm.Phase.Ready,
            lines = listOf(AgentLine("bc-1", "Acrescentar health check", "Parado", "1 dez")),
        )

    private fun saved(): MemoryMachineStore {
        val store = MemoryMachineStore()
        store.save("http://192.168.0.8:8765", "segredo", MachinePath.Wifi)
        return store
    }

    private fun catalog(): ListingCatalog = ListingCatalog()
}

private class ListingCatalog : FoldersCatalog {
    var conversations: List<Conversation> = emptyList()
    var transcript: Transcript = Transcript(emptyList(), "finished", true)
    var outcome: LocalRunOutcome = LocalRunOutcome.Opened("agent-1", "run-1")
    val reads: MutableList<ReadCall> = mutableListOf()
    val opens: MutableList<String> = mutableListOf()
    val continuations: MutableList<ContinueCall> = mutableListOf()
    val cloud: MutableList<String> = mutableListOf()

    override fun list(
        address: String,
        secret: String,
    ): FolderRead = FolderRead.Ready(listOf(Folder("Neoron Direct", "/home/ana/dev/Neoron/neoron-direct")))

    override fun open(
        address: String,
        secret: String,
        folder: String,
        prompt: String,
    ): LocalRunOutcome {
        opens += prompt
        return outcome
    }

    override fun conversations(
        address: String,
        secret: String,
    ): List<Conversation> = conversations

    override fun read(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): Transcript {
        reads += ReadCall("GET", agentId, runId)
        return transcript
    }

    override fun continueRun(
        address: String,
        secret: String,
        agentId: String,
        prompt: String,
    ): LocalRunOutcome {
        continuations += ContinueCall(agentId, prompt)
        return outcome
    }
}

private data class ReadCall(
    val method: String,
    val agentId: String,
    val runId: String,
)

private data class ContinueCall(
    val agentId: String,
    val prompt: String,
)
