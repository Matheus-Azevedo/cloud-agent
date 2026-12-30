package dev.remoteagent.application

import dev.remoteagent.domain.ConversationLine
import dev.remoteagent.domain.FolderCommand
import java.util.UUID

/** Uma leitura da run, aplicada depois ao que estiver na tela. */
data class Reading(
    val runId: String,
    val transcript: Transcript,
    val fallen: MachineSheet?,
    /** `null` quando esta leitura não pediu a pergunta. */
    val question: QuestionRead? = null,
    val permission: PermissionRead? = null,
)

class OpenConversation(
    private val store: MachineStore,
    private val catalog: FoldersCatalog,
    private val machines: OpenMachine,
    private val newSendId: () -> String = { UUID.randomUUID().toString() },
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

    fun send(asked: ConversationForm): Session {
        if (asked.prompt.isBlank() || asked.readOnly) {
            return Session.Conversation(asked.copy(sending = false))
        }
        val attempt = asked.attempt?.takeIf { last -> last.prompt == asked.prompt } ?: SendAttempt(newSendId(), asked.prompt)
        val form = asked.copy(attempt = attempt)
        val machine = store.load() ?: return Session.Connect(ConnectForm())
        val agentId = form.agentId
        val outcome =
            if (agentId == null) {
                catalog.open(machine.address, machine.secret, form.folder, form.prompt, attempt.id)
            } else {
                catalog.continueRun(machine.address, machine.secret, agentId, form.prompt, attempt.id)
            }
        val refusal =
            when (outcome) {
                is LocalRunOutcome.Opened -> {
                    return Session.Conversation(
                        form.copy(
                            agentId = outcome.agentId,
                            runId = outcome.runId,
                            prompt = "",
                            attempt = null,
                            status = "running",
                            lines = form.lines + ConversationLine("user", text = form.prompt),
                            sending = false,
                            notice = null,
                            noticeIsError = false,
                        ),
                    )
                }

                is LocalRunOutcome.Told -> {
                    outcome.message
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
                LocalCancel.Cancelled -> {
                    form.copy(status = "cancelled", question = null, permission = null, notice = null, noticeIsError = false)
                }

                LocalCancel.NotRunning -> {
                    form.told(Notices.NOT_STOPPABLE, error = true)
                }

                LocalCancel.Missing -> {
                    form.told(Notices.MISSING, error = true)
                }

                LocalCancel.Unreachable -> {
                    form.told(Notices.UNREACHABLE, error = true)
                }
            }
        return Session.Conversation(next.copy(sending = false))
    }

    fun read(form: ConversationForm): Reading? {
        val agentId = form.agentId ?: return null
        val runId = form.runId ?: return null
        val machine = store.load() ?: return null
        val transcript = catalog.read(machine.address, machine.secret, agentId, runId)
        if (!transcript.reachable) {
            return Reading(runId, transcript, machines.fallen())
        }
        val waits = transcript.status == "running" && !form.readOnly
        val permission =
            if (waits && form.isClaude) catalog.permission(machine.address, machine.secret, agentId) else null
        // O Claude espera uma coisa por vez.
        val asks = waits && form.asksQuestion && permission !is PermissionRead.Pending
        val question = if (asks) catalog.question(machine.address, machine.secret, agentId) else null
        return Reading(runId, transcript, null, question, permission)
    }

    /** Envia a resposta do cartão ou, com `skip`, pula a pergunta. */
    fun answer(
        form: ConversationForm,
        skip: Boolean,
    ): QuestionOutcome {
        val agentId = form.agentId ?: return QuestionOutcome.Unreachable
        val card = form.question ?: return QuestionOutcome.Late
        val machine = store.load() ?: return QuestionOutcome.Unreachable
        val answers = if (skip) null else card.answers
        return catalog.answer(machine.address, machine.secret, agentId, card.question.id, answers)
    }

    fun answered(
        form: ConversationForm,
        skip: Boolean,
        outcome: QuestionOutcome,
    ): ConversationForm {
        val card = form.question ?: return form
        val open = form.copy(question = card.copy(sending = null))
        return when (outcome) {
            QuestionOutcome.Accepted -> form.copy(question = null).keeping(card.answered(skip))
            QuestionOutcome.Late -> form.copy(question = null).told(Notices.QUESTION_DONE, error = true)
            QuestionOutcome.Incomplete -> open.told(Notices.QUESTION_INCOMPLETE, error = true)
            QuestionOutcome.Unreachable -> open.told(Notices.UNREACHABLE, error = true)
        }
    }

    /** O Claude não manda a linha da pergunta: a resposta fica no lugar em que foi dada. */
    private fun ConversationForm.keeping(answer: AnsweredQuestion): ConversationForm =
        if (isClaude) noted(ConversationItem.Asked(answer.rows)) else copy(answered = answered + answer)

    /** Permite ou nega a ação que o Claude pediu. Vale só para ela. */
    fun allow(
        form: ConversationForm,
        allow: Boolean,
    ): QuestionOutcome {
        val agentId = form.agentId ?: return QuestionOutcome.Unreachable
        val card = form.permission ?: return QuestionOutcome.Late
        val machine = store.load() ?: return QuestionOutcome.Unreachable
        return catalog.allow(machine.address, machine.secret, agentId, card.permission.id, allow)
    }

    fun allowed(
        form: ConversationForm,
        allow: Boolean,
        outcome: QuestionOutcome,
    ): ConversationForm {
        val card = form.permission ?: return form
        return when (outcome) {
            QuestionOutcome.Accepted -> {
                form.copy(permission = null).noted(card.done(allow))
            }

            QuestionOutcome.Late -> {
                form.copy(permission = null).told(Notices.PERMISSION_DONE, error = true)
            }

            QuestionOutcome.Incomplete, QuestionOutcome.Unreachable -> {
                form.copy(permission = card.copy(sending = null)).told(Notices.UNREACHABLE, error = true)
            }
        }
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
                question = form.questionAfter(reading),
                permission = form.permissionAfter(reading),
                asksQuestion = form.asksQuestion && reading.question != QuestionRead.Unsupported,
                notice = form.notice.takeUnless { recovered },
                noticeIsError = form.noticeIsError && !recovered,
            ),
        )
    }

    fun close(form: ConversationForm): Session = Session.Space(form.spaceAfter())

    private fun ConversationForm.permissionAfter(reading: Reading): PermissionForm? =
        when (val read = reading.permission) {
            is PermissionRead.Pending -> {
                permission?.takeIf { card -> card.permission.id == read.permission.id } ?: PermissionForm(read.permission)
            }

            PermissionRead.Unreachable -> {
                permission
            }

            PermissionRead.None, null -> {
                null
            }
        }

    /** A mesma pergunta relida mantém o que a pessoa marcou. */
    private fun ConversationForm.questionAfter(reading: Reading): QuestionForm? =
        when (val read = reading.question) {
            is QuestionRead.Pending -> {
                question?.takeIf { card -> card.question.id == read.question.id } ?: QuestionForm(read.question)
            }

            QuestionRead.Unreachable -> {
                question
            }

            QuestionRead.None, QuestionRead.Unsupported, null -> {
                null
            }
        }
}
