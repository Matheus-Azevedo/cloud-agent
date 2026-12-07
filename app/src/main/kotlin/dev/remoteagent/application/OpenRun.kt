package dev.remoteagent.application

import dev.remoteagent.domain.SseEvent
import dev.remoteagent.domain.ToolLine
import dev.remoteagent.domain.runIsActive
import dev.remoteagent.domain.toolBadge

class OpenRun(
    private val vault: CredentialVault,
    private val catalog: RunCatalog,
    private val elapsed: Elapsed,
) {
    fun prepare(
        agentId: String,
        list: AgentsForm,
    ): Session {
        if (vault.readSecret() == null) {
            return Session.Key(KeyForm.needsCredential())
        }
        return Session.Run(RunForm.opening(agentId, list))
    }

    fun load(form: RunForm): Session {
        val secret = vault.readSecret() ?: return Session.Key(KeyForm.needsCredential())
        val agent =
            when (val read = catalog.agent(secret, form.agentId)) {
                AgentRead.Failed -> return Session.Run(form.told(RunForm.OPEN_FAILED, wait = false, error = true))
                is AgentRead.Ready -> read.agent
            }
        val runId = agent.latestRunId ?: return Session.Run(form.named(agent).told(RunForm.NO_RUN, wait = false, error = false))
        val run =
            when (val read = catalog.run(secret, form.agentId, runId)) {
                RunRead.Failed -> return Session.Run(form.named(agent).told(RunForm.OPEN_FAILED, wait = false, error = true))
                is RunRead.Ready -> read.run
            }
        return Session.Run(form.withSnapshot(agent, run))
    }

    fun apply(
        form: RunForm,
        events: List<SseEvent>,
    ): RunForm {
        var next = form
        events.forEach { event ->
            if (event.id != null) {
                next = next.copy(lastEventId = event.id)
            }
            next =
                when (val piece = streamPiece(event)) {
                    is StreamPiece.Assistant -> {
                        next.copy(text = next.text + piece.text)
                    }

                    is StreamPiece.Tool -> {
                        next.copy(tools = upsert(next.tools, piece.line))
                    }

                    is StreamPiece.Result -> {
                        next.copy(
                            status = piece.status,
                            text = piece.text ?: next.text,
                            durationMs = piece.durationMs ?: next.durationMs,
                            branch = piece.branch ?: next.branch,
                            pullRequest = piece.pullRequest ?: next.pullRequest,
                            wantsStream = false,
                        )
                    }

                    is StreamPiece.Status -> {
                        next.copy(status = piece.status)
                    }

                    StreamPiece.Ignored -> {
                        next
                    }
                }
        }
        return next
    }

    fun finish(
        form: RunForm,
        ending: StreamEnd,
    ): StreamStep =
        when (ending) {
            is StreamEnd.Status -> {
                finishStatus(form, ending)
            }

            StreamEnd.Transport -> {
                if (form.retriedTransport) {
                    StreamStep(form.told(RunForm.OFFLINE, wait = false, error = true), again = false)
                } else {
                    StreamStep(form.copy(retriedTransport = true), again = true)
                }
            }

            StreamEnd.Completed -> {
                StreamStep(form.copy(wantsStream = false), again = false)
            }
        }

    fun leave(form: RunForm): RunForm {
        catalog.close()
        return form.copy(wantsStream = false)
    }

    fun resume(form: RunForm): RunForm {
        val again = form.status != null && runIsActive(form.status)
        return form.copy(
            wantsStream = again,
            retriedTransport = false,
            retriedWithoutId = false,
        )
    }

    fun rejected(form: RunForm): Session? {
        if (form.active || form.continuation.isBlank()) {
            return Session.Run(form)
        }
        return null
    }

    fun execute(form: RunForm): Session {
        rejected(form)?.let { blocked -> return blocked }
        val secret = vault.readSecret() ?: return Session.Key(KeyForm.needsCredential())
        val prompt = form.continuation.trim()
        val first = catalog.follow(secret, form.agentId, prompt)
        val delay = followDelay(first)
        val outcome =
            if (delay == null) {
                first
            } else {
                clockWait(delay)
                catalog.follow(secret, form.agentId, prompt)
            }
        return presentedFollow(form, outcome)
    }

    fun cancel(form: RunForm): Session {
        if (!form.active || form.runId == null) {
            return Session.Run(form)
        }
        val secret = vault.readSecret() ?: return Session.Key(KeyForm.needsCredential())
        val runId = form.runId
        val first = catalog.cancel(secret, form.agentId, runId)
        val delay = cancelDelay(first)
        val outcome =
            if (delay == null) {
                first
            } else {
                clockWait(delay)
                catalog.cancel(secret, form.agentId, runId)
            }
        return presentedCancel(form, outcome)
    }

    fun webUrl(form: RunForm): String? = form.webUrl

    fun close(form: RunForm): Session {
        catalog.close()
        val remote = form.remote
        if (remote != null) {
            return Session.Create(remote)
        }
        return Session.Agents(form.list)
    }

    private fun finishStatus(
        form: RunForm,
        ending: StreamEnd.Status,
    ): StreamStep {
        if (ending.status == 410 || ending.code == "stream_expired") {
            return StreamStep(readTerminal(form).told(RunForm.EXPIRED, wait = false, error = false), again = false)
        }
        if (ending.status == 400 && ending.code == "invalid_last_event_id" && !form.retriedWithoutId) {
            return StreamStep(
                form.copy(lastEventId = null, retriedWithoutId = true),
                again = true,
            )
        }
        if (ending.status == 429) {
            return StreamStep(form.told(RunForm.LIMITED, wait = true, error = false), again = false)
        }
        return StreamStep(form.told(RunForm.OPEN_FAILED, wait = false, error = true), again = false)
    }

    private fun readTerminal(form: RunForm): RunForm {
        val secret = vault.readSecret() ?: return form.copy(wantsStream = false)
        val runId = form.runId ?: return form.copy(wantsStream = false)
        val read = catalog.run(secret, form.agentId, runId)
        val ready = (read as? RunRead.Ready)?.run ?: return form.copy(wantsStream = false)
        return form.copy(
            status = ready.status,
            text = ready.result ?: form.text,
            durationMs = ready.durationMs ?: form.durationMs,
            branch = ready.branch ?: form.branch,
            pullRequest = ready.pullRequest ?: form.pullRequest,
            wantsStream = false,
        )
    }

    private fun presentedFollow(
        form: RunForm,
        outcome: FollowOutcome,
    ): Session =
        when (outcome) {
            is FollowOutcome.Started -> {
                Session.Run(
                    form.copy(
                        runId = outcome.runId,
                        status = outcome.status,
                        text = "",
                        tools = emptyList(),
                        continuation = "",
                        lastEventId = null,
                        wantsStream = runIsActive(outcome.status),
                        sending = false,
                        notice = null,
                        retriedWithoutId = false,
                        retriedTransport = false,
                    ),
                )
            }

            FollowOutcome.Transport -> {
                Session.Run(form.told(RunForm.OPEN_FAILED, wait = false, error = true))
            }

            is FollowOutcome.Rejected -> {
                Session.Run(
                    when {
                        outcome.status == 409 && outcome.code == "agent_busy" -> {
                            form.told(RunForm.BUSY, wait = true, error = false)
                        }

                        outcome.status == 429 -> {
                            form.told(RunForm.LIMITED, wait = true, error = false)
                        }

                        else -> {
                            form.told(RunForm.OPEN_FAILED, wait = false, error = true)
                        }
                    },
                )
            }
        }

    private fun presentedCancel(
        form: RunForm,
        outcome: CancelOutcome,
    ): Session =
        when (outcome) {
            CancelOutcome.Cancelled -> {
                Session.Run(
                    form.copy(
                        status = "CANCELLED",
                        wantsStream = false,
                        cancelling = false,
                        notice = RunForm.CANCELLED_NOTICE,
                        noticeWait = false,
                        noticeError = false,
                    ),
                )
            }

            CancelOutcome.Transport -> {
                Session.Run(form.told(RunForm.OPEN_FAILED, wait = false, error = true))
            }

            is CancelOutcome.Rejected -> {
                Session.Run(
                    when {
                        outcome.status == 409 && outcome.code == "run_not_cancellable" -> {
                            form.told(RunForm.NOT_CANCELLABLE, wait = false, error = true)
                        }

                        outcome.status == 429 -> {
                            form.told(RunForm.LIMITED, wait = true, error = false)
                        }

                        else -> {
                            form.told(RunForm.OPEN_FAILED, wait = false, error = true)
                        }
                    },
                )
            }
        }

    private fun followDelay(outcome: FollowOutcome): Long? {
        val rejected = outcome as? FollowOutcome.Rejected ?: return null
        return delayMillis(rejected.status, rejected.retryAfterSeconds, rejected.resetEpochSeconds)
    }

    private fun cancelDelay(outcome: CancelOutcome): Long? {
        val rejected = outcome as? CancelOutcome.Rejected ?: return null
        return delayMillis(rejected.status, rejected.retryAfterSeconds, rejected.resetEpochSeconds)
    }

    private fun delayMillis(
        status: Int,
        retryAfterSeconds: Long?,
        resetEpochSeconds: Long?,
    ): Long? {
        if (status != 429) {
            return null
        }
        retryAfterSeconds?.let { seconds -> return seconds * 1000 }
        val reset = resetEpochSeconds ?: return null
        val delta = reset - elapsed.nowEpochSeconds()
        return (if (delta < 0) 0 else delta) * 1000
    }

    private fun clockWait(millis: Long) {
        elapsed.waitMillis(millis)
    }
}

private fun upsert(
    tools: List<ToolLine>,
    line: ToolLine,
): List<ToolLine> {
    val index = tools.indexOfFirst { tool -> tool.callId == line.callId }
    if (index < 0) {
        return tools + line
    }
    return tools.toMutableList().also { copy -> copy[index] = line }
}
