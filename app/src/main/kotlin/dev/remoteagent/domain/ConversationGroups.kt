package dev.remoteagent.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class ConversationGroup(
    val label: String?,
    val rows: List<ConversationRow>,
)

data class ConversationRow(
    val conversation: Conversation,
    val time: String?,
)

private val WEEKDAYS = listOf("seg", "ter", "qua", "qui", "sex", "sáb", "dom")
private val MONTHS = listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")
private val LABELS = listOf("Hoje", "Ontem", "Esta semana", "Antes")

fun conversationGroups(
    conversations: List<Conversation>,
    today: LocalDate,
    zone: ZoneId,
): List<ConversationGroup> {
    if (conversations.isEmpty()) {
        return emptyList()
    }
    if (conversations.all { item -> item.updatedAt == null }) {
        return listOf(ConversationGroup(null, conversations.map { item -> ConversationRow(item, null) }))
    }
    val ordered =
        conversations.sortedWith(
            compareByDescending<Conversation> { item -> item.running }.thenByDescending { item -> item.updatedAt },
        )
    val grouped = ordered.groupBy { item -> labelOf(item, today, zone) }
    return LABELS.mapNotNull { label ->
        grouped[label]?.let { items ->
            ConversationGroup(label, items.map { item -> ConversationRow(item, timeOf(item, today, zone)) })
        }
    }
}

private fun labelOf(
    item: Conversation,
    today: LocalDate,
    zone: ZoneId,
): String {
    val day = item.updatedAt?.atZone(zone)?.toLocalDate()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    return when {
        // A que roda agora fica no topo, mesmo que tenha começado em outro dia.
        item.running -> "Hoje"

        day == null -> "Antes"

        !day.isBefore(today) -> "Hoje"

        day == today.minusDays(1) -> "Ontem"

        !day.isBefore(monday) -> "Esta semana"

        else -> "Antes"
    }
}

private fun timeOf(
    item: Conversation,
    today: LocalDate,
    zone: ZoneId,
): String? {
    val moment = item.updatedAt?.atZone(zone) ?: return null
    val day = moment.toLocalDate()
    if (!day.isBefore(today.minusDays(1))) {
        return "%02d:%02d".format(moment.hour, moment.minute)
    }
    val base = "${WEEKDAYS[day.dayOfWeek.value - 1]}, ${day.dayOfMonth} ${MONTHS[day.monthValue - 1]}"
    return if (day.year == today.year) base else "$base ${day.year}"
}
