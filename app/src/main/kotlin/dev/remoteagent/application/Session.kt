package dev.remoteagent.application

sealed class Session {
    data class Key(
        val form: KeyForm,
    ) : Session()

    data class Settings(
        val form: SettingsForm,
    ) : Session()
}
