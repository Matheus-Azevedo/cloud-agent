package dev.remoteagent.application

sealed class Session {
    data class Folders(
        val form: FoldersForm,
    ) : Session()

    data class Conversation(
        val form: ConversationForm,
    ) : Session()
}
