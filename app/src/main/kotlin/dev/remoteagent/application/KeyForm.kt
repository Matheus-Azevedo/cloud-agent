package dev.remoteagent.application

data class KeyForm(
    val phase: Phase,
    val draft: String,
) {
    val title: String = "Remote-Agent"
    val phrase: String = "A chave é da sua conta e fica só neste aparelho."
    val label: String = "Chave da API"
    val placeholder: String = "crsr_…"
    val buttonLabel: String = "Validar"
    val asksForKey: Boolean = true
    val listsAgents: Boolean = false

    val help: String =
        when (phase) {
            Phase.Validating -> {
                "Conferindo a conta."
            }

            Phase.Rejected -> {
                "Esta chave não serve."
            }

            Phase.Forbidden -> {
                "Esta chave não tem permissão para a API."
            }

            Phase.Idle, Phase.NeedsCredential, Phase.Offline, Phase.Unexpected -> {
                "Crie em Grok Dashboard → API Keys."
            }
        }

    val helpIsError: Boolean = phase == Phase.Rejected || phase == Phase.Forbidden

    val notice: String? =
        when (phase) {
            Phase.Rejected, Phase.Forbidden, Phase.Unexpected -> "Não gravamos a chave."
            Phase.Offline -> "Sem rede. A chave não foi gravada."
            Phase.NeedsCredential -> "Entre com a sua chave para ver os agentes."
            Phase.Idle, Phase.Validating -> null
        }

    val noticeIsError: Boolean =
        phase == Phase.Rejected ||
            phase == Phase.Forbidden ||
            phase == Phase.Offline ||
            phase == Phase.Unexpected
    val busy: Boolean = phase == Phase.Validating
    val fieldEnabled: Boolean = phase != Phase.Validating
    val masked: Boolean =
        phase == Phase.Validating || phase == Phase.Offline || phase == Phase.Unexpected
    val visibleField: String = if (masked) MASK else draft

    enum class Phase {
        Idle,
        Validating,
        Rejected,
        Forbidden,
        Offline,
        Unexpected,
        NeedsCredential,
    }

    companion object {
        const val MASK: String = "••••••••••••"

        fun idle(): KeyForm = KeyForm(Phase.Idle, "")

        fun needsCredential(): KeyForm = KeyForm(Phase.NeedsCredential, "")

        fun validating(draft: String): KeyForm = KeyForm(Phase.Validating, draft)
    }
}
