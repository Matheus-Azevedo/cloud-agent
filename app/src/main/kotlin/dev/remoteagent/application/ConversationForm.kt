package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.FolderCommand

data class ConversationForm(
    val folders: FoldersForm,
    val folder: String,
    val agentId: String?,
    val runId: String?,
    val lines: List<ConversationLine>,
    val prompt: String,
    val status: String?,
    val notice: String?,
    val noticeIsError: Boolean,
    val sending: Boolean = false,
    val commands: List<FolderCommand> = emptyList(),
    val commandsReady: Boolean = false,
) {
    val title: String = folder
    val promptLabel: String = "Prompt"
    val sendLabel: String = "Enviar"
    val stopLabel: String = "Parar"
    val processingLabel: String = "Processando."
    val busy: Boolean = sending || status == "running"
    val showsProcessing: Boolean = busy
    val sendEnabled: Boolean = prompt.isNotBlank() && !busy
    val canStop: Boolean = busy && agentId != null && runId != null
    val keepsReading: Boolean = status == "running"
    val messages: List<ConversationLine> = joined(lines)
    val commandFilter: String? =
        if (
            busy ||
            !commandsReady ||
            !prompt.startsWith("/") ||
            prompt.contains(' ') ||
            prompt.contains('\n') ||
            commands.any { command -> command.name == prompt }
        ) {
            null
        } else {
            prompt.drop(1)
        }
    val visibleCommands: List<FolderCommand> =
        commandFilter?.let { filter ->
            commands.filter { command ->
                filter.isEmpty() || command.name.removePrefix("/").contains(filter, ignoreCase = true)
            }
        } ?: emptyList()
    val showsCommandMenu: Boolean = commandFilter != null
    val commandNotice: String? =
        when {
            !showsCommandMenu -> null
            visibleCommands.isNotEmpty() -> null
            commands.isEmpty() -> "Nenhum comando nesta pasta."
            else -> "Nenhum comando com esse nome."
        }

    fun withPrompt(value: String): ConversationForm = copy(prompt = value)

    fun told(
        text: String,
        error: Boolean,
    ): ConversationForm = copy(notice = text, noticeIsError = error)

    companion object {
        const val BUSY: String = "Já existe uma run."
        const val NOT_STOPPABLE: String = "Essa run já não pode ser cancelada."

        fun fresh(
            folders: FoldersForm,
            folder: String,
        ): ConversationForm =
            ConversationForm(
                folders = folders,
                folder = folder,
                agentId = null,
                runId = null,
                lines = emptyList(),
                prompt = "",
                status = null,
                notice = null,
                noticeIsError = false,
            )

        fun opened(
            folders: FoldersForm,
            conversation: Conversation,
        ): ConversationForm =
            ConversationForm(
                folders = folders,
                folder = conversation.folder,
                agentId = conversation.agentId,
                runId = conversation.runId,
                lines = emptyList(),
                prompt = "",
                status = conversation.status,
                notice = null,
                noticeIsError = false,
            )
    }
}

fun joined(lines: List<ConversationLine>): List<ConversationLine> {
    val merged = mutableListOf<ConversationLine>()
    for (line in lines) {
        if (line.kind == "assistant" && line.text.isEmpty()) {
            continue
        }
        val previous = merged.lastOrNull()
        if (line.kind == "assistant" && previous != null && previous.kind == "assistant") {
            val text = if (line.text.startsWith(previous.text)) line.text else previous.text + line.text
            merged[merged.lastIndex] = previous.copy(text = text)
        } else {
            merged += line
        }
    }
    return merged
}

fun conversationStatusLabel(status: String): String =
    when (status) {
        "running" -> "Em andamento"
        "finished" -> "Terminada"
        "cancelled" -> "Cancelada"
        "error", "failed" -> "Erro"
        else -> status
    }
