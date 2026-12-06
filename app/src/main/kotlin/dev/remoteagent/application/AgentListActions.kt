package dev.remoteagent.application

class AgentListActions {
    fun create(form: AgentsForm): Session = Session.Create(CreateForm.opening(form, null))

    fun open(
        form: AgentsForm,
        line: AgentLine,
    ): Session = Session.Run(RunForm.opening(line.id, form))

    fun machine(form: AgentsForm): Session = Session.Folders(FoldersForm.asking(form))
}
