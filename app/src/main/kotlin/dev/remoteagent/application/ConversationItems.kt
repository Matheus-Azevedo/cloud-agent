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

    /** Uma pergunta que a run já passou. */
    data class Asked(
        val rows: List<AnswerRow>,
    ) : ConversationItem()

    /** A linha que fica depois de permitir ou negar. */
    data class Noted(
        val text: String,
    ) : ConversationItem()

    data class Tools(
        val uses: List<ToolUse>,
    ) : ConversationItem() {
        val summary: String = if (uses.size == 1) "1 ferramenta" else "${uses.size} ferramentas"
    }
}

/** O que esta visita acrescenta à conversa, depois das `after` primeiras linhas do computador. */
data class Note(
    val item: ConversationItem,
    val after: Int,
)

/** O que a tela mostra. Linhas sem desenho, como `thinking`, não separam um grupo de ferramentas. */
fun conversationItems(
    lines: List<ConversationLine>,
    answered: List<AnsweredQuestion> = emptyList(),
    notes: List<Note> = emptyList(),
): List<ConversationItem> {
    val given = answersByLine(lines, answered)
    val items = mutableListOf<ConversationItem>()
    var tools = mutableListOf<ToolUse>()

    fun flush() {
        if (tools.isNotEmpty()) {
            items += ConversationItem.Tools(tools)
            tools = mutableListOf()
        }
    }
    joined(lines.withNotes(notes)).forEach { line ->
        when {
            line.kind == NOTE -> {
                flush()
                items += notes[line.text.toInt()].item
            }

            line.kind == "tool" && line.name.isNotBlank() -> {
                tools.receive(line)
            }

            line.kind == "question" && line.text.isNotBlank() -> {
                flush()
                val rows = given.removeFirst()?.rows
                items += ConversationItem.Asked(rows ?: listOf(AnswerRow(line.text, null)))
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
    // A resposta aparece na hora. A linha do computador chega na leitura seguinte.
    given.filterNotNull().forEach { late -> items += ConversationItem.Asked(late.rows) }
    return items
}

private fun List<ConversationLine>.withNotes(notes: List<Note>): List<ConversationLine> {
    val merged = toMutableList()
    notes.withIndex().reversed().forEach { (index, note) ->
        merged.add(note.after.coerceAtMost(size), ConversationLine(NOTE, text = index.toString()))
    }
    return merged
}

/**
 * A resposta de cada linha `question`, na ordem, e depois as que ainda não têm linha. O computador não manda a
 * resposta nem o `id` na linha, então o par é pelo texto, do fim para o começo: a resposta dada aqui é a mais nova.
 */
private fun answersByLine(
    lines: List<ConversationLine>,
    answered: List<AnsweredQuestion>,
): ArrayDeque<AnsweredQuestion?> {
    val left = answered.toMutableList()
    val given = ArrayDeque<AnsweredQuestion?>()
    lines.filter { line -> line.kind == "question" && line.text.isNotBlank() }.asReversed().forEach { line ->
        val match = left.indexOfLast { item -> item.heading == line.text }
        given.addFirst(if (match < 0) null else left.removeAt(match))
    }
    given.addAll(left)
    return given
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
private const val NOTE = "note"
