package dev.remoteagent.domain

import java.time.Instant
import java.time.ZoneId

enum class AgentStatus {
    Active,
    Idle,
}

data class ListedAgent(
    val id: String,
    val name: String,
    val status: AgentStatus,
    val updatedAt: Instant?,
)

fun agentStatusLabel(status: AgentStatus): String =
    when (status) {
        AgentStatus.Active -> "Em curso"
        AgentStatus.Idle -> "Parado"
    }

private val agentMonths =
    listOf(
        "jan",
        "fev",
        "mar",
        "abr",
        "mai",
        "jun",
        "jul",
        "ago",
        "set",
        "out",
        "nov",
        "dez",
    )

fun agentWhenLabel(
    updatedAt: Instant?,
    zone: ZoneId,
): String {
    if (updatedAt == null) {
        return "Sem data"
    }
    val local = updatedAt.atZone(zone)
    val month = agentMonths[local.monthValue - 1]
    val hour = local.hour.toString().padStart(2, '0')
    val minute = local.minute.toString().padStart(2, '0')
    return "${local.dayOfMonth} $month, $hour:$minute"
}
