package dev.remoteagent.domain

/** O que o Claude quer fazer e espera. O `id` diz a qual pedido a resposta pertence. */
data class Permission(
    val id: String,
    val title: String,
    val where: String,
    val preview: String,
    /** O computador cortou o texto. */
    val truncated: Boolean,
)
