package dev.remoteagent.application

data class ModelForm(
    val models: List<ModelChoice> = emptyList(),
    val selectedId: String? = null,
    val params: List<ModelParamSelection> = emptyList(),
    val open: Boolean = false,
    val openParamId: String? = null,
    val saving: Boolean = false,
    val problem: String? = null,
) {
    val help: String = "Vale para as novas conversas deste celular."
    val label: String = models.firstOrNull { model -> model.id == selectedId }?.displayName ?: AUTO
    val rows: List<ParameterRow> =
        models
            .firstOrNull { model -> model.id == selectedId }
            ?.parameters
            .orEmpty()
            .map { param ->
                val value = params.firstOrNull { item -> item.id == param.id }?.value ?: param.defaultValue
                ParameterRow(
                    id = param.id,
                    label = param.displayName,
                    value = value,
                    valueLabel = param.values.firstOrNull { item -> item.value == value }?.displayName ?: value,
                    open = openParamId == param.id,
                    options = param.values,
                    switch = param.id.equals("fast", ignoreCase = true),
                )
            }

    fun received(read: LocalModels): ModelForm =
        when (read) {
            is LocalModels.Ready -> {
                copy(
                    // A opção Auto da folha já cobre estes.
                    models = read.models.filterNot { model -> model.id in AUTO_IDS || model.displayName == AUTO },
                    selectedId = read.selectedId,
                    params = read.params,
                    problem = if (read.failed) FAILED else null,
                )
            }

            LocalModels.NoKey -> {
                copy(problem = NO_KEY)
            }

            LocalModels.Unreachable -> {
                copy(problem = FAILED)
            }
        }

    fun pick(id: String?): ModelForm =
        copy(
            selectedId = id,
            params =
                models
                    .firstOrNull { model -> model.id == id }
                    ?.parameters
                    ?.map { param -> ModelParamSelection(param.id, param.defaultValue) }
                    .orEmpty(),
            openParamId = null,
        )

    fun toggleParam(id: String): ModelForm = copy(openParamId = if (openParamId == id) null else id)

    fun pickParam(
        id: String,
        value: String,
    ): ModelForm =
        copy(
            params = params.filterNot { item -> item.id == id } + ModelParamSelection(id, value),
            openParamId = null,
        )

    companion object {
        const val AUTO: String = "Auto"
        private val AUTO_IDS = setOf("auto", "default")
        const val NO_KEY: String = "Grave a chave no computador para escolher o modelo."
        const val FAILED: String = "A lista de modelos não veio. A conversa começa em Auto."
    }
}
