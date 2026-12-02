package dev.remoteagent.domain

data class Opening(
    val sentence: String,
    val asksForKey: Boolean,
    val listsAgents: Boolean,
    val offersPairing: Boolean,
)

fun opening(): Opening =
    Opening(
        sentence = "Remote-Agent é o cliente Android da Cloud Agents API.",
        asksForKey = false,
        listsAgents = false,
        offersPairing = false,
    )
