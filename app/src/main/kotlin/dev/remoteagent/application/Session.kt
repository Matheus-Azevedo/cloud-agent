package dev.remoteagent.application

sealed class Session {
    data class Key(
        val form: KeyForm,
    ) : Session()

    data class Agents(
        val form: AgentsForm,
    ) : Session()

    data class Settings(
        val form: SettingsForm,
    ) : Session()
}
