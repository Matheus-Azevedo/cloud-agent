package dev.remoteagent.application

class ReadInstallation(
    private val vault: CredentialVault,
) {
    fun execute(): Session {
        vault.load() ?: return Session.Key(KeyForm.idle())
        return Session.Agents(AgentsForm.loading(notice = null))
    }
}
