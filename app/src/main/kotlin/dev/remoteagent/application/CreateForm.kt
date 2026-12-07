package dev.remoteagent.application

import dev.remoteagent.domain.ListedRepository

data class RemoteConversation(
    val agentId: String,
    val name: String,
)

data class CreateForm(
    val list: AgentsForm,
    val repositoryUrl: String,
    val branch: String,
    val prompt: String,
    val autoCreatePr: Boolean,
    val repositories: List<ListedRepository>,
    val selectedUrl: String?,
    val models: List<ModelChoice>,
    val selectedModelId: String?,
    val phase: Phase,
    val notice: String?,
    val noticeWait: Boolean,
    val urlError: String?,
    val conversations: List<RemoteConversation> = emptyList(),
    val modelMenuOpen: Boolean = false,
    val openParamId: String? = null,
    val selectedParams: List<ModelParamSelection> = emptyList(),
) {
    val title: String = "Repositório remoto"
    val phrase: String = "Diga o repositório e o que o agente deve fazer. A run acontece na nuvem."
    val repositoryField: String = "Repositório"
    val branchField: String = "Branch"
    val promptField: String = "O que fazer"
    val pullRequestField: String = "Abrir pull request ao terminar"
    val createLabel: String = "Criar"
    val conversationsLabel: String = "Conversas"
    val emptyConversations: String = "Nenhuma conversa ainda."
    val branchHelp: String = "Opcional. Em branco, vale a branch padrão do repositório."
    val defaultModel: String = "Padrão da conta"
    val modelField: String = "Modelo"
    val modelHelp: String = "Padrão da conta omite o modelo."
    val fieldsEnabled: Boolean = phase != Phase.Creating
    val busy: Boolean = phase == Phase.Creating
    val showsRepoSkeleton: Boolean = phase == Phase.LoadingRepos
    val showsRepositories: Boolean = phase == Phase.Ready && repositories.isNotEmpty()
    val showsExtras: Boolean = phase != Phase.Creating

    val repositoryHelp: String =
        when {
            phase == Phase.LoadingRepos -> "Buscando repositórios do GitHub…"
            repositories.isEmpty() -> "Nenhum repositório do GitHub nesta conta. Cole a URL."
            else -> "GitHub, GitLab, Bitbucket ou Azure DevOps."
        }

    val modelLabels: List<String> = listOf(defaultModel) + models.map { model -> model.displayName }
    val currentModelLabel: String = models.firstOrNull { model -> model.id == selectedModelId }?.displayName ?: defaultModel
    val parameterRows: List<ParameterRow> =
        models
            .firstOrNull { model -> model.id == selectedModelId }
            ?.parameters
            .orEmpty()
            .map { param ->
                val selected = selectedParams.firstOrNull { item -> item.id == param.id }?.value ?: param.defaultValue
                ParameterRow(
                    id = param.id,
                    label = param.displayName,
                    value = selected,
                    valueLabel = param.values.firstOrNull { item -> item.value == selected }?.displayName ?: selected,
                    open = openParamId == param.id,
                    options = param.values,
                    switch = param.id.equals("fast", ignoreCase = true),
                )
            }

    val urlPlaceholder: String =
        if (repositories.isEmpty() && phase != Phase.LoadingRepos) {
            "https://gitlab.com/grupo/repo"
        } else {
            "https://…"
        }

    fun withRepository(url: String): CreateForm = copy(repositoryUrl = url, selectedUrl = url, urlError = null)

    fun withBranch(value: String): CreateForm = copy(branch = value)

    fun withPrompt(value: String): CreateForm = copy(prompt = value)

    fun withPullRequest(enabled: Boolean): CreateForm = copy(autoCreatePr = enabled)

    fun withModel(id: String?): CreateForm {
        val chosen = models.firstOrNull { model -> model.id == id }
        val params =
            chosen
                ?.parameters
                ?.map { param -> ModelParamSelection(param.id, param.defaultValue) }
                .orEmpty()
        return copy(
            selectedModelId = id,
            selectedParams = params,
            modelMenuOpen = false,
            openParamId = null,
        )
    }

    fun toggleModelMenu(): CreateForm = copy(modelMenuOpen = !modelMenuOpen, openParamId = null)

    fun toggleParam(id: String): CreateForm = copy(openParamId = if (openParamId == id) null else id, modelMenuOpen = false)

    fun withParam(
        id: String,
        value: String,
    ): CreateForm =
        copy(
            selectedParams = selectedParams.map { item -> if (item.id == id) item.copy(value = value) else item },
            openParamId = null,
        )

    fun withLists(
        repositories: List<ListedRepository>,
        models: List<ModelChoice>,
    ): CreateForm =
        copy(
            repositories = repositories,
            models = models,
            phase = Phase.Ready,
        )

    fun creating(): CreateForm =
        copy(
            phase = Phase.Creating,
            notice = null,
            noticeWait = false,
            urlError = null,
            modelMenuOpen = false,
            openParamId = null,
        )

    fun listed(
        agentId: String,
        name: String,
    ): CreateForm =
        copy(
            conversations = conversations + RemoteConversation(agentId, name),
            phase = Phase.Ready,
            notice = null,
            noticeWait = false,
            urlError = null,
        )

    fun enter(conversation: RemoteConversation): Session = Session.Run(RunForm.opening(conversation.agentId, list).copy(remote = this))

    fun toCommand(): CreateCommand =
        CreateCommand(
            repositoryUrl = repositoryUrl,
            startingRef = branch.trim().ifBlank { null },
            prompt = prompt,
            modelId = selectedModelId,
            autoCreatePr = autoCreatePr,
            modelParams = if (selectedModelId == null) emptyList() else selectedParams,
        )

    enum class Phase {
        LoadingRepos,
        Ready,
        Creating,
    }

    data class ParameterRow(
        val id: String,
        val label: String,
        val value: String,
        val valueLabel: String,
        val open: Boolean,
        val options: List<ModelParameterValue>,
        val switch: Boolean,
    ) {
        val switchedOn: Boolean = value.equals("true", ignoreCase = true)

        fun flipped(): String {
            val enabled = options.firstOrNull { option -> option.value.equals("true", ignoreCase = true) }?.value
            val disabled = options.firstOrNull { option -> option.value.equals("false", ignoreCase = true) }?.value
            return if (switchedOn) disabled ?: "false" else enabled ?: "true"
        }
    }

    companion object {
        const val INCOMPLETE_URL: String = "Informe a URL completa do repositório."
        const val API_REJECTED: String = "A API não aceitou este pedido."
        const val PLAN: String = "Esta conta entra no app e não inicia agente. É preciso um plano com cloud agents."
        const val LIMITED: String = "Muitos pedidos. Tentamos de novo em alguns segundos."
        const val FAILED: String = "Não foi possível criar o agente."

        fun opening(
            list: AgentsForm,
            cached: List<ListedRepository>?,
        ): CreateForm {
            val known = cached != null
            return CreateForm(
                list = list,
                repositoryUrl = "",
                branch = "",
                prompt = "",
                autoCreatePr = true,
                repositories = cached.orEmpty(),
                selectedUrl = null,
                models = emptyList(),
                selectedModelId = null,
                phase = if (known) Phase.Ready else Phase.LoadingRepos,
                notice = null,
                noticeWait = false,
                urlError = null,
            )
        }
    }
}
