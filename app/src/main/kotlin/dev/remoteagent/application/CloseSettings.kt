package dev.remoteagent.application

class CloseSettings {
    fun execute(form: SettingsForm): Session {
        val agents = form.agents ?: return Session.Key(KeyForm.idle())
        return Session.Agents(agents)
    }
}
