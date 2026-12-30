package dev.remoteagent.domain

data class Folder(
    val name: String,
    val path: String,
    val id: String? = null,
    val provider: String? = null,
    val account: String? = null,
    val accountName: String? = null,
    val color: String? = null,
    val dirs: List<Directory> = emptyList(),
) {
    val accountLabel: String? = accountName ?: account

    fun sameSpace(other: Folder): Boolean = if (id != null && other.id != null) id == other.id else name == other.name

    fun owns(conversation: Conversation): Boolean =
        if (id != null && conversation.space != null) {
            conversation.space == id
        } else {
            conversation.folder == name
        }

    fun readOnly(conversations: List<Conversation>): Boolean =
        provider == EXTENSION_PROVIDER || conversations.any { item -> owns(item) && item.readOnly }

    companion object {
        const val EXTENSION_PROVIDER: String = "claude-extension"
    }
}

data class Directory(
    val name: String,
    val path: String,
)

data class FolderCommand(
    val name: String,
    val description: String,
)
