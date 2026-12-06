package dev.remoteagent.application

class DeleteKey(
    private val vault: CredentialVault,
    private val repositories: RepositoryMemory? = null,
) {
    fun confirm(): Session {
        vault.delete()
        repositories?.clear()
        return Session.Key(KeyForm.needsCredential())
    }

    fun cancel(form: SettingsForm): Session = Session.Settings(form.copy(confirming = false))
}
