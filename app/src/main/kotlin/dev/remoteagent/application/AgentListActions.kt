package dev.remoteagent.application

class AgentListActions {
    fun create(form: AgentsForm): Session = Session.Create(CreateForm.opening(form, null))

    fun open(form: AgentsForm): Session = Session.Agents(form)
}
