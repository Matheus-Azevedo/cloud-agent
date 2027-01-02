package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.FolderCommand

/** Um envio que ainda não teve sucesso. Repetir o mesmo texto usa o mesmo id. */
data class SendAttempt(
    val id: String,
    val prompt: String,
)

data class ConversationForm(
    val space: SpaceForm,
    /** O nome que vai em `POST /runs`: o do espaço ou o do diretório escolhido. */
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
    val name: String? = null,
    val model: ModelForm = ModelForm(),
    val question: QuestionForm? = null,
    /** Falso depois que o `workspace-agent` responde que não tem a rota da pergunta. */
    val asksQuestion: Boolean = true,
    val answered: List<AnsweredQuestion> = emptyList(),
    val attempt: SendAttempt? = null,
    val permission: PermissionForm? = null,
    /** O que a pessoa respondeu nesta visita a um espaço Claude, no lugar em que respondeu. */
    val notes: List<Note> = emptyList(),
) {
    val isNew: Boolean = agentId == null
    val isClaude: Boolean = space.folder.isClaude || Conversation.isClaude(agentId)
    val readOnly: Boolean = isClaude && space.folder.canSend != true
    val title: String =
        name?.takeIf { value -> value.isNotBlank() }
            ?: lines
                .firstOrNull { line -> line.kind == "user" && line.text.isNotBlank() }
                ?.text
                ?.trim()
                ?.replace(BREAKS, " ")
            ?: if (isNew) "Nova conversa" else folder
    val subtitle: String = listOfNotNull(space.folder.name, space.folder.accountLabel).joinToString(" · ")
    val link: Link = space.spaces.link
    val phrase: String? =
        "O que o agente deve fazer em $folder?${if (isClaude) "" else " Digite / para ver os comandos."}"
            .takeIf { isNew && lines.isEmpty() }

    /** O modelo do Claude é o da conta, escolhido na extensão. */
    val showsModel: Boolean = isNew && !isClaude

    /** O motivo que o computador mandou com o fim da run, como o limite de uso da conta. */
    val endReason: String? =
        lines
            .lastOrNull { line -> line.kind == "status" }
            ?.text
            ?.takeIf { text -> text.isNotBlank() && !sending && status != "running" }
    val promptLabel: String = "Prompt"
    val sendLabel: String = "Enviar"
    val stopLabel: String = "Parar"
    val liveLabel: String = "Ao vivo"
    val busy: Boolean = sending || status == "running"
    val sendEnabled: Boolean = prompt.isNotBlank() && !busy && !model.saving && !readOnly
    val canStop: Boolean = busy && agentId != null && runId != null && question?.sending == null && permission?.sending == null
    val keepsReading: Boolean = status == "running"
    val items: List<ConversationItem> = conversationItems(lines, answered, notes)
    val endLabel: String? =
        status?.takeIf { value -> value.isNotBlank() && !busy && !isNew }?.let(::conversationStatusLabel)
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

    fun pick(
        item: Int,
        option: Int,
    ): ConversationForm = if (sending) this else copy(question = question?.pick(item, option))

    fun write(
        item: Int,
        text: String,
    ): ConversationForm = if (sending) this else copy(question = question?.write(item, text))

    fun told(
        text: String,
        error: Boolean,
    ): ConversationForm = copy(notice = text, noticeIsError = error)

    fun noted(item: ConversationItem): ConversationForm = copy(notes = notes + Note(item, lines.count { line -> line.kind != "status" }))

    fun linked(link: Link): ConversationForm = copy(space = space.copy(spaces = space.spaces.copy(link = link)))

    /** O espaço de volta, com esta conversa atualizada na lista já lida. */
    fun spaceAfter(): SpaceForm {
        val agent = agentId ?: return space
        val run = runId ?: return space
        val known = space.conversations.firstOrNull { item -> item.agentId == agent }
        val state = status ?: known?.status ?: return space
        val updated =
            known?.copy(runId = run, status = state)
                ?: Conversation(agent, run, space.folder.name, state, space = space.folder.id, title = title)
        return space.copy(spaces = space.spaces.with(updated))
    }

    companion object {
        private val BREAKS = Regex("\\s+")

        fun fresh(
            space: SpaceForm,
            folder: String,
        ): ConversationForm =
            ConversationForm(
                space = space,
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
            space: SpaceForm,
            conversation: Conversation,
        ): ConversationForm =
            ConversationForm(
                space = space,
                folder = conversation.folder,
                agentId = conversation.agentId,
                runId = conversation.runId,
                lines = emptyList(),
                prompt = "",
                status = conversation.status,
                name = conversation.title,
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

/** Na lista importa se a conversa está aberta no computador. Rodando e com erro dizem mais do que isso. */
fun conversationListLabel(item: Conversation): String =
    when {
        item.running || item.failed || item.open == null -> conversationStatusLabel(item.status)
        item.open -> "Aberta"
        else -> "Fechada"
    }

fun conversationStatusLabel(status: String): String =
    when (status) {
        "running" -> "Rodando"
        "finished" -> "Terminada"
        "cancelled" -> "Cancelada"
        "error", "failed" -> "Erro"
        else -> status
    }
