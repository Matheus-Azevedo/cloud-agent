package dev.remoteagent.application

import dev.remoteagent.domain.ListedRepository
import dev.remoteagent.domain.createdAgent
import dev.remoteagent.domain.repositoryLabel

class OpenCreate(
    private val vault: CredentialVault,
    private val catalog: CreateCatalog,
    private val memory: RepositoryMemory,
) {
    fun prepare(list: AgentsForm): Session {
        if (vault.readSecret() == null) {
            return Session.Key(KeyForm.needsCredential())
        }
        return Session.Create(CreateForm.opening(list, memory.read()))
    }

    fun load(form: CreateForm): Session {
        val secret = vault.readSecret() ?: return Session.Key(KeyForm.needsCredential())
        val repositories = repositories(secret)
        val models =
            when (val result = catalog.models(secret)) {
                is ModelResult.Ready -> result.models
                ModelResult.Failed -> emptyList()
            }
        return Session.Create(form.withLists(repositories, models))
    }

    private fun repositories(secret: String): List<ListedRepository> {
        memory.read()?.let { cached -> return cached }
        return when (val result = catalog.repositories(secret)) {
            is RepositoryResult.Ready -> {
                val items = result.items.map { item -> item.copy(label = repositoryLabel(item.url)) }
                memory.save(items)
                items
            }

            RepositoryResult.Failed -> {
                emptyList()
            }
        }
    }
}

class CreateAgent(
    private val vault: CredentialVault,
    private val catalog: CreateCatalog,
    private val clock: Elapsed,
) {
    fun creating(form: CreateForm): CreateForm = form.creating()

    fun rejected(form: CreateForm): Session? {
        if (vault.readSecret() == null) {
            return Session.Key(KeyForm.needsCredential())
        }
        if (!form.repositoryUrl.startsWith("https://") && !form.repositoryUrl.startsWith("http://")) {
            return Session.Create(
                form.copy(
                    phase = CreateForm.Phase.Ready,
                    urlError = CreateForm.INCOMPLETE_URL,
                    notice = null,
                    noticeWait = false,
                ),
            )
        }
        if (form.prompt.isBlank()) {
            return Session.Create(
                form.copy(
                    phase = CreateForm.Phase.Ready,
                    urlError = null,
                    notice = null,
                    noticeWait = false,
                ),
            )
        }
        return null
    }

    fun execute(form: CreateForm): Session {
        rejected(form)?.let { blocked -> return blocked }
        val secret = vault.readSecret() ?: return Session.Key(KeyForm.needsCredential())
        val command = form.toCommand()
        val first = catalog.create(secret, command)
        val delay = delayMillis(first)
        val outcome =
            if (delay == null) {
                first
            } else {
                clock.waitMillis(delay)
                catalog.create(secret, command)
            }
        return presented(form, outcome)
    }

    fun webUrl(form: CreatedForm): String = form.webUrl

    private fun delayMillis(outcome: CreateOutcome): Long? {
        val rejected = outcome as? CreateOutcome.Rejected ?: return null
        if (rejected.status != 429) {
            return null
        }
        rejected.retryAfterSeconds?.let { seconds -> return seconds * 1000 }
        val reset = rejected.resetEpochSeconds ?: return null
        val delta = reset - clock.nowEpochSeconds()
        return (if (delta < 0) 0 else delta) * 1000
    }

    private fun presented(
        form: CreateForm,
        outcome: CreateOutcome,
    ): Session =
        when (outcome) {
            is CreateOutcome.Created -> {
                val agent =
                    createdAgent(
                        name = outcome.name,
                        webUrl = outcome.webUrl,
                        runStatus = outcome.runStatus,
                        repositoryUrl = outcome.repositoryUrl.ifBlank { form.repositoryUrl },
                    )
                Session.Created(
                    CreatedForm(
                        list = form.list,
                        name = agent.name,
                        badge = agent.badge,
                        leaf = agent.leaf,
                        webUrl = agent.webUrl,
                    ),
                )
            }

            CreateOutcome.Transport -> {
                Session.Create(form.notice(CreateForm.FAILED, wait = false))
            }

            is CreateOutcome.Rejected -> {
                Session.Create(
                    when {
                        outcome.status == 400 -> form.notice(CreateForm.API_REJECTED, wait = false)
                        outcome.status == 403 && outcome.code == "plan_required" -> form.notice(CreateForm.PLAN, wait = false)
                        outcome.status == 429 -> form.notice(CreateForm.LIMITED, wait = true)
                        else -> form.notice(CreateForm.FAILED, wait = false)
                    },
                )
            }
        }
}

private fun CreateForm.notice(
    text: String,
    wait: Boolean,
): CreateForm =
    copy(
        phase = CreateForm.Phase.Ready,
        notice = text,
        noticeWait = wait,
        urlError = null,
    )

class CloseCreate {
    fun fromForm(form: CreateForm): Session = Session.Agents(form.list)

    fun fromCreated(form: CreatedForm): Session = Session.Agents(form.list)
}
