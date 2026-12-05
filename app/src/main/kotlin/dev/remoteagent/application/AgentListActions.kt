package dev.remoteagent.application

class AgentListActions {
    fun create(form: AgentsForm): Session = Session.Agents(form)

    fun open(form: AgentsForm): Session = Session.Agents(form)
}
