package dev.remoteagent.domain

data class Folder(
    val name: String,
    val path: String,
)

data class FolderCommand(
    val name: String,
    val description: String,
)
