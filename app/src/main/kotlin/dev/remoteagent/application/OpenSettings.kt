package dev.remoteagent.application

class OpenSettings(
    private val vault: CredentialVault,
) {
    fun execute(agents: AgentsForm): Session {
        val account = vault.load() ?: return Session.Key(KeyForm.needsCredential())
        return Session.Settings(
            SettingsForm(
                keyName = account.keyName,
                email = account.email,
                notice = null,
                confirming = false,
                agents = agents,
            ),
        )
    }
}
