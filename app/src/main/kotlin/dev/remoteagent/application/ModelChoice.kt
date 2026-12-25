package dev.remoteagent.application

data class ModelParameterValue(
    val value: String,
    val displayName: String,
)

data class ModelParameter(
    val id: String,
    val displayName: String,
    val values: List<ModelParameterValue>,
    val defaultValue: String,
)

data class ModelParamSelection(
    val id: String,
    val value: String,
)

data class ModelChoice(
    val id: String,
    val displayName: String,
    val parameters: List<ModelParameter> = emptyList(),
)
