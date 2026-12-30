package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.Directory
import dev.remoteagent.domain.Folder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpacesTest {
    @Test
    fun cardsCountConversationsAndShowTheRunningOne() {
        val bench = Bench()
        bench.catalog.folders =
            listOf(
                Folder("Projetos", "/p", id = "s1", provider = "cursor", accountName = "Cursor Pessoal"),
                Folder("Orion", "/i", id = "s2", provider = "claude-extension", accountName = "Claude Orion"),
            )
        bench.catalog.conversations =
            listOf(
                Conversation("a", "r", "Projetos", "running", space = "s1"),
                Conversation("b", "r", "Projetos", "finished", space = "s1"),
            )
        val (first, second) = bench.loaded().cards

        assertEquals("2 conversas", first.count)
        assertTrue(first.running)
        assertEquals("Cursor", providerLabel(first.folder.provider!!))
        assertEquals("Cursor Pessoal", first.folder.accountLabel)
        assertEquals("Nenhuma conversa", second.count)
        assertFalse(second.running)
        assertEquals("Claude", providerLabel(second.folder.provider!!))
    }

    @Test
    fun loadAsksForFoldersAndConversations() {
        val bench = Bench()
        bench.load()

        assertEquals(listOf("GET /pastas $WIFI", "GET /conversas"), bench.catalog.calls)
    }

    @Test
    fun conversationsThatFailedAreNotCountedAsNone() {
        val bench = Bench()
        bench.catalog.conversations = null
        val form = bench.loaded()

        assertNull(form.cards.single().count)
        assertEquals(Notices.NO_CONVERSATIONS_READ, form.notice)
    }

    @Test
    fun noSpaceShowsTheCopy() {
        val bench = Bench()
        bench.catalog.folders = emptyList()
        val form = bench.loaded()

        assertEquals(SpacesForm.Phase.Empty, form.phase)
        assertTrue(form.emptyCopy.startsWith("Nenhum espaço ainda."))
    }

    @Test
    fun spaceShowsOnlyItsConversations() {
        val bench = Bench()
        bench.catalog.conversations =
            listOf(
                Conversation("a", "r", "Projetos", "finished"),
                Conversation("b", "r", "Outro", "finished"),
            )
        val form = bench.space()

        assertEquals(listOf("a"), form.conversations.map { item -> item.agentId })
        assertNull(form.emptyCopy)
    }

    @Test
    fun emptySpaceKeepsTheNewButton() {
        val form = Bench().space()

        assertEquals("Nenhuma conversa neste espaço.", form.emptyCopy)
        assertTrue(form.showsNew)
    }

    @Test
    fun leavingTheSpaceKeepsTheListWithoutAnotherCall() {
        val bench = Bench()
        val space = bench.space()
        val before = bench.catalog.calls.size
        val back = bench.spaces.leave(space)

        assertEquals(space.spaces, (back as Session.Spaces).form)
        assertEquals(before, bench.catalog.calls.size)
    }

    @Test
    fun reloadStaysInTheSameSpace() {
        val bench = Bench()
        val space = bench.space()
        bench.catalog.conversations = listOf(Conversation("a", "r", "Projetos", "finished"))

        assertEquals(1, (bench.spaces.reload(space) as Session.Space).form.conversations.size)
        bench.catalog.folders = listOf(Folder("Outro", "/o"))
        assertTrue(bench.spaces.reload(space) is Session.Spaces)
    }

    @Test
    fun newConversationWithOneDirectoryOpensEmpty() {
        val bench = Bench()
        val form = bench.spaces.create(bench.space()).conversation()

        assertEquals("Nova conversa", form.title)
        assertEquals("Projetos", form.folder)
        assertFalse(bench.catalog.calls.any { call -> call.startsWith("POST") })
    }

    @Test
    fun newConversationWithTwoDirectoriesAsksWhere() {
        val bench = Bench()
        bench.catalog.folders =
            listOf(
                Folder(
                    "Projetos",
                    "/p",
                    dirs = listOf(Directory("Remote-Agent", "/p/r"), Directory("workspace-agent", "/p/w")),
                ),
            )
        val asked = (bench.spaces.create(bench.space()) as Session.Space).form

        assertEquals(
            listOf("Projetos inteiro", "Remote-Agent", "workspace-agent"),
            asked.choices.map { choice -> choice.label },
        )
        assertEquals(
            "Projetos",
            bench.spaces
                .startAt(asked)
                .conversation()
                .folder,
        )
        val picked = bench.spaces.startAt(asked.copy(starting = 1)).conversation()
        assertEquals("Remote-Agent", picked.folder)
        assertNull(picked.space.starting)
    }

    @Test
    fun claudeSpaceIsReadOnlyWithAndWithoutTheProvider() {
        val bench = Bench()
        bench.catalog.folders = listOf(Folder("Orion", "/i"), Folder("Vazio", "/v", provider = "claude-extension"))
        bench.catalog.conversations = listOf(Conversation("ext-1", "1", "Orion", "finished"))

        assertFalse(bench.space("Orion").showsNew)
        assertFalse(bench.space("Vazio").showsNew)
        bench.catalog.folders = listOf(Folder("Orion", "/i", canSend = false))
        assertFalse(bench.space("Orion").showsNew)
        bench.catalog.folders = listOf(Folder("Orion", "/i", canSend = true))
        assertTrue(bench.space("Orion").showsNew)
    }
}
