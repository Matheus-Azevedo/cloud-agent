package dev.remoteagent.application

data class SettingsForm(
    val keyName: String,
    val email: String?,
    val notice: String?,
    val confirming: Boolean,
    val agents: AgentsForm? = null,
) {
    val title: String = "Configurações"
    val phrase: String = "A chave desta instalação. Apagar tira o acesso deste aparelho."
    val about: String =
        "Projeto não oficial. A API está em beta. Cada pessoa usa a própria chave. " +
            "Iniciar um agente pede um plano com cloud agents. " +
            "Este app não tem vínculo com o Remote Control do iOS."
    val missingEmail: String = "Sem e-mail nesta chave."
    val deleteLabel: String = "Apagar chave"
    val confirmTitle: String = "Apagar a chave deste aparelho?"
    val confirmBody: String = "A conta continua. Para usar de novo, cole a chave outra vez."
    val cancelLabel: String = "Cancelar"
    val backLabel: String = "Voltar"
    val listsAgents: Boolean = false
    val showsBack: Boolean = agents != null
}
