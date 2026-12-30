package dev.remoteagent.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ConversationGroupsTest {
    private val zone = ZoneId.of("America/Fortaleza")

    // Uma sexta-feira.
    private val today = LocalDate.of(2026, 12, 25)

    private fun item(
        id: String,
        moment: String?,
        status: String = "finished",
    ) = Conversation(id, "r", "Projetos", status, updatedAt = moment?.let { value -> Instant.parse(value) })

    private fun groups(vararg items: Conversation) = conversationGroups(items.toList(), today, zone)

    @Test
    fun groupsByDayWithTheLocalTime() {
        val found =
            groups(
                item("antiga", "2026-12-13T12:00:00Z"),
                item("semana", "2026-12-21T12:00:00Z"),
                item("ontem", "2026-12-25T01:40:00Z", "error"),
                item("hoje", "2026-12-25T06:18:00Z", "running"),
            )

        assertEquals(listOf("Hoje", "Ontem", "Esta semana", "Antes"), found.map { group -> group.label })
        assertEquals(
            listOf("03:18", "22:40", "seg, 21 dez", "dom, 13 dez"),
            found.map { group -> group.rows.single().time },
        )
    }

    @Test
    fun runningComesFirstEvenIfOlder() {
        val found =
            groups(
                item("nova", "2026-12-25T10:00:00Z"),
                item("rodando", "2026-12-20T10:00:00Z", "running"),
                item("cedo", "2026-12-25T05:00:00Z"),
            )

        assertEquals(
            listOf("rodando", "nova", "cedo"),
            found.single().rows.map { row -> row.conversation.agentId },
        )
    }

    @Test
    fun withoutDatesKeepsTheReceivedOrder() {
        val found = groups(item("b", null), item("a", null, "running"))

        assertNull(found.single().label)
        assertEquals(listOf("b", "a"), found.single().rows.map { row -> row.conversation.agentId })
    }
}
