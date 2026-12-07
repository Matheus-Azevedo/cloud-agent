package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine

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
) {
    val title: String = folder
    val promptLabel: String = "Prompt"
    val sendLabel: String = "Enviar"
    val processingLabel: String = "Processando."
    val showsProcessing: Boolean = status == "running"
    val keepsReading: Boolean = status == "running"

    fun withPrompt(value: String): ConversationForm = copy(prompt = value)

    fun told(
        text: String,
        error: Boolean,
    ): ConversationForm = copy(notice = text, noticeIsError = error)

    companion object {
        const val BUSY: String = "Já existe uma run."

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

fun conversationStatusLabel(status: String): String =
    when (status) {
        "running" -> "Em andamento"
        "finished" -> "Terminada"
        "cancelled" -> "Cancelada"
        "error", "failed" -> "Erro"
        else -> status
    }
