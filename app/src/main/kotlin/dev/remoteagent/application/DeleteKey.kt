package dev.remoteagent.application

class DeleteKey(
    private val vault: CredentialVault,
) {
    fun confirm(): Session {
        vault.delete()
        return Session.Key(KeyForm.needsCredential())
    }

    fun cancel(form: SettingsForm): Session = Session.Settings(form.copy(confirming = false))
}
