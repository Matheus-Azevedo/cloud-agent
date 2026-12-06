package dev.remoteagent.application

import dev.remoteagent.domain.ListedRepository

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
) {
    val title: String = "Novo agente"
    val phrase: String = "Diga o repositório e o que o agente deve fazer. A run acontece na nuvem."
    val repositoryField: String = "Repositório"
    val branchField: String = "Branch"
    val promptField: String = "O que fazer"
    val pullRequestField: String = "Abrir pull request ao terminar"
    val createLabel: String = "Criar"
    val branchHelp: String = "Opcional. Em branco, vale a branch padrão do repositório."
    val defaultModel: String = "Padrão da conta"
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

    fun withModel(id: String?): CreateForm = copy(selectedModelId = id)

    fun withLists(
        repositories: List<ListedRepository>,
        models: List<ModelChoice>,
    ): CreateForm =
        copy(
            repositories = repositories,
            models = models,
            phase = Phase.Ready,
        )

    fun creating(): CreateForm = copy(phase = Phase.Creating, notice = null, noticeWait = false, urlError = null)

    fun toCommand(): CreateCommand =
        CreateCommand(
            repositoryUrl = repositoryUrl,
            startingRef = branch.trim().ifBlank { null },
            prompt = prompt,
            modelId = selectedModelId,
            autoCreatePr = autoCreatePr,
        )

    enum class Phase {
        LoadingRepos,
        Ready,
        Creating,
    }

    companion object {
        const val INCOMPLETE_URL: String = "Informe a URL completa do repositório."
        const val API_REJECTED: String = "A API não aceitou este pedido."
        const val PLAN: String = "Esta conta entra no app e não inicia agente. É preciso um plano com cloud agents."
        const val LIMITED: String = "Muitos pedidos. Tentamos de novo em alguns segundos."
        const val FAILED: String = "Não foi possível criar o agente."
        const val CREATED_PHRASE: String = "A run vai instalar o ambiente antes de editar o repositório."
        const val CREATED_NOTICE: String = "Agente criado."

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

data class CreatedForm(
    val list: AgentsForm,
    val name: String,
    val badge: String,
    val leaf: String,
    val webUrl: String,
) {
    val phrase: String = CreateForm.CREATED_PHRASE
    val notice: String = CreateForm.CREATED_NOTICE
    val webLabel: String = "Abrir na web"
    val backLabel: String = "Voltar"
}
