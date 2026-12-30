package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationGroup
import dev.remoteagent.domain.Folder
import dev.remoteagent.domain.conversationGroups
import java.time.LocalDate
import java.time.ZoneId

data class StartChoice(
    val label: String,
    val path: String,
    val folder: String,
)

data class SpaceForm(
    val spaces: SpacesForm,
    val folder: Folder,
    /** O índice escolhido na folha Onde começar, ou `null` com a folha fechada. */
    val starting: Int? = null,
) {
    val title: String = folder.name
    val conversations: List<Conversation> = spaces.conversations.orEmpty().filter(folder::owns)
    val readOnly: Boolean = folder.readOnly(conversations)
    val showsNew: Boolean = !readOnly
    val emptyCopy: String? =
        when {
            spaces.conversations == null -> "As conversas não vieram."
            conversations.isEmpty() -> "Nenhuma conversa neste espaço."
            else -> null
        }
    val choices: List<StartChoice> =
        listOf(StartChoice("${folder.name} inteiro", folder.path, folder.name)) +
            folder.dirs.map { item -> StartChoice(item.name, item.path, item.name) }

    fun groups(
        today: LocalDate,
        zone: ZoneId,
    ): List<ConversationGroup> = conversationGroups(conversations, today, zone)
}
