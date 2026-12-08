package dev.remoteagent.application

class OpenFolders(
    private val store: MachineStore,
    private val catalog: FoldersCatalog,
) {
    fun prepare(list: AgentsForm): Session {
        val target = store.load() ?: return Session.Folders(FoldersForm.asking(list))
        return Session.Folders(
            FoldersForm.asking(list).copy(phase = FoldersForm.Phase.Ready, path = target.path),
        )
    }

    fun load(form: FoldersForm): Session {
        val target = store.load() ?: return Session.Folders(FoldersForm.asking(form.list))
        val withPath = form.copy(path = target.path)
        val read = applyRead(withPath, catalog.list(target.address, target.secret))
        if (!read.showsConversationList) {
            return Session.Folders(read)
        }
        val conversations = catalog.conversations(target.address, target.secret)
        return Session.Folders(applyModels(read.copy(conversations = conversations), target))
    }

    fun refreshModels(form: FoldersForm): Session {
        val target = store.load() ?: return Session.Folders(FoldersForm.asking(form.list))
        val next = applyModels(form, target)
        val failed = next.modelsFailed || next.modelsMissingKey
        val notice =
            when {
                next.modelsMissingKey -> next.modelMissing
                next.modelsFailed -> next.modelFailed
                else -> next.modelUpdated
            }
        return Session.Folders(next.copy(notice = notice, noticeIsError = failed))
    }

    fun saveModel(form: FoldersForm): Session {
        val target = store.load() ?: return Session.Folders(FoldersForm.asking(form.list))
        val saved =
            catalog.saveModel(
                target.address,
                target.secret,
                form.selectedModelId,
                form.selectedParams,
            )
        if (saved) {
            return Session.Folders(form)
        }
        return Session.Folders(form.told("Esse modelo não está na lista.", error = true))
    }

    fun save(form: FoldersForm): Session {
        val address = form.addressDraft.trim()
        val secret = form.secretDraft
        if (address.isEmpty() || secret.isEmpty()) {
            return Session.Folders(form)
        }
        store.save(address, secret, form.path)
        val cleared = form.copy(addressDraft = "", secretDraft = "")
        return load(cleared)
    }

    fun retry(form: FoldersForm): Session = load(form)

    fun disconnect(form: FoldersForm): Session {
        store.clear()
        return Session.Folders(FoldersForm.asking(form.list))
    }

    fun select(
        form: FoldersForm,
        name: String,
    ): Session = Session.Folders(form.copy(selected = name, prompt = "", notice = null, noticeIsError = false))

    fun prompt(
        form: FoldersForm,
        value: String,
    ): Session = Session.Folders(form.copy(prompt = value))

    fun open(form: FoldersForm): Session {
        val name = form.selected
        if (name == null || form.prompt.isBlank()) {
            return Session.Folders(form)
        }
        val target = store.load() ?: return Session.Folders(FoldersForm.asking(form.list))
        val outcome =
            catalog.open(
                address = target.address,
                secret = target.secret,
                folder = name,
                prompt = form.prompt,
            )
        val told =
            when (outcome) {
                is LocalRunOutcome.Opened -> form.told(FoldersForm.OPENED, error = false)
                LocalRunOutcome.Busy -> form.told(ConversationForm.BUSY, error = true)
                LocalRunOutcome.NeedPrompt -> form.told(FoldersForm.NEED_PROMPT, error = true)
                LocalRunOutcome.MissingFolder -> form.told(FoldersForm.MISSING, error = true)
                LocalRunOutcome.NoPlatformKey -> form.told(FoldersForm.NO_KEY, error = true)
                LocalRunOutcome.NotStarted -> form.told(FoldersForm.NOT_STARTED, error = true)
                LocalRunOutcome.Unreachable -> form.unreachable()
            }
        return Session.Folders(told)
    }

    fun close(form: FoldersForm): Session = Session.Agents(form.list)

    private fun applyRead(
        form: FoldersForm,
        read: FolderRead,
    ): FoldersForm =
        when (read) {
            is FolderRead.Ready -> form.listed(read.folders)
            FolderRead.Empty -> form.emptied()
            FolderRead.Unreachable -> form.unreachable()
        }

    private fun applyModels(
        form: FoldersForm,
        target: MachineTarget,
    ): FoldersForm =
        when (val read = catalog.localModels(target.address, target.secret)) {
            is LocalModels.Ready -> form.withModels(read)
            LocalModels.NoKey -> form.copy(modelsReady = true, modelsMissingKey = true, models = emptyList(), modelsFailed = false)
            LocalModels.Unreachable -> form.copy(modelsReady = true, modelsFailed = true, modelsMissingKey = false)
        }
}
