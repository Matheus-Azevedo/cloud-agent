package dev.remoteagent.application

class OpenConversation(
    private val store: MachineStore,
    private val catalog: FoldersCatalog,
) {
    fun begin(
        form: FoldersForm,
        folder: String,
    ): Session = Session.Conversation(ConversationForm.fresh(form, folder))

    fun open(
        form: FoldersForm,
        conversation: ConversationRef,
    ): Session {
        val started =
            ConversationForm.opened(
                form,
                dev.remoteagent.domain.Conversation(
                    agentId = conversation.agentId,
                    runId = conversation.runId,
                    folder = conversation.folder,
                    status = conversation.status,
                ),
            )
        return follow(started)
    }

    fun prompt(
        form: ConversationForm,
        value: String,
    ): Session = Session.Conversation(form.withPrompt(value))

    fun send(form: ConversationForm): Session {
        if (form.prompt.isBlank()) {
            return Session.Conversation(form)
        }
        val target = store.load() ?: return Session.Folders(FoldersForm.asking(form.folders.list))
        val agentId = form.agentId
        val outcome =
            if (agentId == null) {
                catalog.open(target.address, target.secret, form.folder, form.prompt)
            } else {
                catalog.continueRun(target.address, target.secret, agentId, form.prompt)
            }
        return when (outcome) {
            is LocalRunOutcome.Opened -> {
                follow(
                    form.copy(
                        agentId = outcome.agentId,
                        runId = outcome.runId,
                        prompt = "",
                        notice = null,
                        noticeIsError = false,
                    ),
                )
            }

            LocalRunOutcome.Busy -> {
                Session.Conversation(form.told(ConversationForm.BUSY, error = true))
            }

            LocalRunOutcome.NeedPrompt -> {
                Session.Conversation(form.told(FoldersForm.NEED_PROMPT, error = true))
            }

            LocalRunOutcome.MissingFolder -> {
                Session.Conversation(form.told(FoldersForm.MISSING, error = true))
            }

            LocalRunOutcome.NoPlatformKey -> {
                Session.Conversation(form.told(FoldersForm.NO_KEY, error = true))
            }

            LocalRunOutcome.NotStarted -> {
                Session.Conversation(form.told(FoldersForm.NOT_STARTED, error = true))
            }

            LocalRunOutcome.Unreachable -> {
                Session.Conversation(form.told(FoldersForm.UNREACHABLE, error = true))
            }
        }
    }

    fun follow(form: ConversationForm): Session {
        val agentId = form.agentId
        val runId = form.runId
        if (agentId == null || runId == null) {
            return Session.Conversation(form)
        }
        val target = store.load() ?: return Session.Folders(FoldersForm.asking(form.folders.list))
        val transcript = catalog.read(target.address, target.secret, agentId, runId)
        if (!transcript.reachable) {
            return Session.Conversation(form.told(FoldersForm.UNREACHABLE, error = true).copy(status = null))
        }
        return Session.Conversation(
            form.copy(lines = transcript.lines, status = transcript.status, notice = null, noticeIsError = false),
        )
    }

    fun close(form: ConversationForm): Session = Session.Folders(form.folders)
}

data class ConversationRef(
    val agentId: String,
    val runId: String,
    val folder: String,
    val status: String,
)
