package dev.remoteagent.application

import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.FolderCommand

/** Uma leitura da run, aplicada depois ao que estiver na tela. */
data class Reading(
    val runId: String,
    val transcript: Transcript,
    val fallen: MachineSheet?,
)

class OpenConversation(
    private val store: MachineStore,
    private val catalog: FoldersCatalog,
    private val machines: OpenMachine,
) {
    fun commands(form: ConversationForm): List<FolderCommand> {
        val machine = store.load() ?: return emptyList()
        return catalog.commands(machine.address, machine.secret, form.folder)
    }

    fun models(): LocalModels {
        val machine = store.load() ?: return LocalModels.Unreachable
        return catalog.localModels(machine.address, machine.secret)
    }

    fun saveModel(model: ModelForm): Boolean {
        val machine = store.load() ?: return false
        return catalog.saveModel(machine.address, machine.secret, model.selectedId, model.params)
    }

    /** Se o computador recusou a escolha, o chip volta ao modelo de antes. */
    fun modelSaved(
        form: ConversationForm,
        before: ModelForm,
        saved: Boolean,
    ): ConversationForm {
        if (saved) {
            return form.copy(model = form.model.copy(saving = false))
        }
        val restored = form.model.copy(selectedId = before.selectedId, params = before.params, saving = false)
        return form.copy(model = restored).told(Notices.UNKNOWN_MODEL, error = true)
    }

    fun send(form: ConversationForm): Session {
        if (form.prompt.isBlank() || form.readOnly) {
            return Session.Conversation(form.copy(sending = false))
        }
        val machine = store.load() ?: return Session.Connect(ConnectForm())
        val agentId = form.agentId
        val outcome =
            if (agentId == null) {
                catalog.open(machine.address, machine.secret, form.folder, form.prompt)
            } else {
                catalog.continueRun(machine.address, machine.secret, agentId, form.prompt)
            }
        val refusal =
            when (outcome) {
                is LocalRunOutcome.Opened -> {
                    return Session.Conversation(
                        form.copy(
                            agentId = outcome.agentId,
                            runId = outcome.runId,
                            prompt = "",
                            status = "running",
                            lines = form.lines + ConversationLine("user", text = form.prompt),
                            sending = false,
                            notice = null,
                            noticeIsError = false,
                        ),
                    )
                }

                LocalRunOutcome.Busy -> {
                    Notices.BUSY
                }

                LocalRunOutcome.ReadOnly -> {
                    Notices.READ_ONLY
                }

                LocalRunOutcome.NeedPrompt -> {
                    Notices.NEED_PROMPT
                }

                LocalRunOutcome.MissingFolder -> {
                    Notices.MISSING
                }

                LocalRunOutcome.NoPlatformKey -> {
                    Notices.NO_KEY
                }

                LocalRunOutcome.NotStarted -> {
                    Notices.NOT_STARTED
                }

                LocalRunOutcome.Unreachable -> {
                    Notices.UNREACHABLE
                }
            }
        return Session.Conversation(form.copy(sending = false).told(refusal, error = true))
    }

    fun stop(form: ConversationForm): Session {
        val agentId = form.agentId
        val runId = form.runId
        if (agentId == null || runId == null) {
            return Session.Conversation(form)
        }
        val machine = store.load() ?: return Session.Connect(ConnectForm())
        val next =
            when (catalog.cancel(machine.address, machine.secret, agentId, runId)) {
                LocalCancel.Cancelled -> form.copy(status = "cancelled", notice = null, noticeIsError = false)
                LocalCancel.NotRunning -> form.told(Notices.NOT_STOPPABLE, error = true)
                LocalCancel.Missing -> form.told(Notices.MISSING, error = true)
                LocalCancel.Unreachable -> form.told(Notices.UNREACHABLE, error = true)
            }
        return Session.Conversation(next.copy(sending = false))
    }

    fun read(form: ConversationForm): Reading? {
        val agentId = form.agentId ?: return null
        val runId = form.runId ?: return null
        val machine = store.load() ?: return null
        val transcript = catalog.read(machine.address, machine.secret, agentId, runId)
        return Reading(runId, transcript, if (transcript.reachable) null else machines.fallen())
    }

    /** Muda só o que a leitura traz: o prompt digitado enquanto ela andava continua no campo. */
    fun received(
        form: ConversationForm,
        reading: Reading,
    ): Session {
        if (form.runId != reading.runId) {
            return Session.Conversation(form)
        }
        val linked = form.linked(form.link.copy(up = reading.transcript.reachable))
        if (!reading.transcript.reachable) {
            return Session.Conversation(
                linked.told(Notices.UNREACHABLE, error = true).copy(status = null),
                reading.fallen,
            )
        }
        val recovered = form.notice == Notices.UNREACHABLE
        return Session.Conversation(
            linked.copy(
                lines = reading.transcript.lines,
                status = reading.transcript.status,
                notice = form.notice.takeUnless { recovered },
                noticeIsError = form.noticeIsError && !recovered,
            ),
        )
    }

    fun close(form: ConversationForm): Session = Session.Space(form.spaceAfter())
}
