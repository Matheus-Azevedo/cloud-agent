package dev.remoteagent.application

class ReadInstallation(
    private val vault: CredentialVault,
) {
    fun execute(): Session {
        val account = vault.load() ?: return Session.Key(KeyForm.idle())
        return Session.Settings(
            SettingsForm(
                keyName = account.keyName,
                email = account.email,
                notice = null,
                confirming = false,
            ),
        )
    }
}
