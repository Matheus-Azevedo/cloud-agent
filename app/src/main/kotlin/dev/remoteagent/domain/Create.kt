package dev.remoteagent.domain

data class ListedRepository(
    val url: String,
    val label: String,
)

data class CreatedAgent(
    val name: String,
    val webUrl: String,
    val badge: String,
    val leaf: String,
)

fun repositoryLabel(url: String): String =
    url
        .removePrefix("https://")
        .removePrefix("http://")
        .trimEnd('/')

fun repositoryLeaf(url: String): String {
    val label = repositoryLabel(url)
    val leaf = label.substringAfterLast('/')
    return leaf.ifBlank { label }
}

fun runBadge(status: String): String =
    when (status) {
        "CREATING" -> "Preparando"
        "RUNNING" -> "Trabalhando"
        "FINISHED" -> "Concluída"
        "CANCELLED" -> "Cancelada"
        "ERROR" -> "Falhou"
        else -> "Preparando"
    }

fun createdAgent(
    name: String,
    webUrl: String,
    runStatus: String,
    repositoryUrl: String,
): CreatedAgent =
    CreatedAgent(
        name = name,
        webUrl = webUrl,
        badge = runBadge(runStatus),
        leaf = repositoryLeaf(repositoryUrl),
    )
