package dev.remoteagent.application

import dev.remoteagent.domain.ConversationLine

data class ToolUse(
    val name: String,
    val state: String,
)

sealed class ConversationItem {
    data class Prompt(
        val text: String,
    ) : ConversationItem()

    data class Answer(
        val text: String,
    ) : ConversationItem()

    data class Tools(
        val uses: List<ToolUse>,
    ) : ConversationItem() {
        val summary: String = if (uses.size == 1) "1 ferramenta" else "${uses.size} ferramentas"
    }
}

/** O que a tela mostra. Linhas sem desenho, como `thinking`, não separam um grupo de ferramentas. */
fun conversationItems(lines: List<ConversationLine>): List<ConversationItem> {
    val items = mutableListOf<ConversationItem>()
    var tools = mutableListOf<ToolUse>()

    fun flush() {
        if (tools.isNotEmpty()) {
            items += ConversationItem.Tools(tools)
            tools = mutableListOf()
        }
    }
    joined(lines).forEach { line ->
        when {
            line.kind == "tool" && line.name.isNotBlank() -> {
                tools.receive(line)
            }

            line.kind == "user" && line.text.isNotBlank() -> {
                flush()
                items += ConversationItem.Prompt(line.text)
            }

            line.kind == "assistant" && line.text.isNotBlank() -> {
                flush()
                items += ConversationItem.Answer(line.text)
            }
        }
    }
    flush()
    return items
}

private fun MutableList<ToolUse>.receive(line: ConversationLine) {
    val open = if (line.state == RUNNING) -1 else indexOfFirst { use -> use.name == line.name && use.state == RUNNING }
    if (open >= 0) {
        this[open] = ToolUse(line.name, line.state)
    } else {
        add(ToolUse(line.name, line.state))
    }
}

private const val RUNNING = "running"
