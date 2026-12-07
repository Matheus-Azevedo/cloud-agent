package dev.remoteagent.application

sealed class Session {
    data class Key(
        val form: KeyForm,
    ) : Session()

    data class Agents(
        val form: AgentsForm,
    ) : Session()

    data class Settings(
        val form: SettingsForm,
    ) : Session()

    data class Create(
        val form: CreateForm,
    ) : Session()

    data class Run(
        val form: RunForm,
    ) : Session()

    data class Folders(
        val form: FoldersForm,
    ) : Session()

    data class Conversation(
        val form: ConversationForm,
    ) : Session()
}
