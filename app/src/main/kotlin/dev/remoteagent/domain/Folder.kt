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
    /** Só num espaço Claude: se o computador aceita pedidos do celular. Nulo nos outros e num computador antigo. */
    val canSend: Boolean? = null,
) {
    val accountLabel: String? = accountName ?: account

    fun sameSpace(other: Folder): Boolean = if (id != null && other.id != null) id == other.id else name == other.name

    fun owns(conversation: Conversation): Boolean =
        if (id != null && conversation.space != null) {
            conversation.space == id
        } else {
            conversation.folder == name
        }

    val isClaude: Boolean = canSend != null || provider == EXTENSION_PROVIDER

    fun readOnly(conversations: List<Conversation>): Boolean =
        canSend != true && (isClaude || conversations.any { item -> owns(item) && item.fromClaude })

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
