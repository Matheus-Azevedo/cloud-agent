package dev.remoteagent.domain

data class Conversation(
    val agentId: String,
    val runId: String,
    val folder: String,
    val status: String,
)

data class ConversationLine(
    val kind: String,
    val text: String = "",
    val name: String = "",
    val state: String = "",
)
