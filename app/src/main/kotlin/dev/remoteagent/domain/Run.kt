package dev.remoteagent.domain

data class ToolLine(
    val callId: String,
    val name: String,
    val badge: String,
)

data class SseEvent(
    val id: String?,
    val name: String,
    val data: String,
)

fun runStatusLabel(status: String): String =
    when (status) {
        "CREATING" -> "Preparando"
        "RUNNING", "WAITING_FOR_BACKGROUND_WORK" -> "Trabalhando"
        "FINISHED" -> "Concluída"
        "CANCELLED" -> "Cancelada"
        "ERROR", "EXPIRED" -> "Falhou"
        else -> "Preparando"
    }

fun runIsActive(status: String): Boolean = status == "CREATING" || status == "RUNNING" || status == "WAITING_FOR_BACKGROUND_WORK"

fun toolBadge(status: String): String? =
    when (status) {
        "running" -> "em curso"
        "completed" -> "concluída"
        else -> null
    }

fun durationLabel(durationMs: Long): String =
    if (durationMs >= 60_000) {
        "${durationMs / 60_000} min"
    } else {
        "${durationMs / 1000} s"
    }

class SseReader {
    private var pending: String = ""

    fun push(chunk: String): List<SseEvent> {
        pending += chunk.replace("\r\n", "\n")
        val events = mutableListOf<SseEvent>()
        while (true) {
            val end = pending.indexOf("\n\n")
            if (end < 0) {
                break
            }
            val block = pending.substring(0, end)
            pending = pending.substring(end + 2)
            readBlock(block)?.let { event -> events += event }
        }
        return events
    }

    private fun readBlock(block: String): SseEvent? {
        var id: String? = null
        var name: String? = null
        val data = StringBuilder()
        var started = false
        block.split('\n').forEach { line ->
            when {
                line.startsWith("id:") -> {
                    id = line.removePrefix("id:").trim()
                }

                line.startsWith("event:") -> {
                    name = line.removePrefix("event:").trim()
                }

                line.startsWith("data:") -> {
                    if (started) {
                        data.append('\n')
                    }
                    started = true
                    data.append(line.removePrefix("data:").removePrefix(" "))
                }
            }
        }
        val eventName = name ?: return null
        return SseEvent(id = id, name = eventName, data = data.toString())
    }
}
