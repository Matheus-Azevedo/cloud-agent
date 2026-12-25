package dev.remoteagent.application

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
