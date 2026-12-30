package dev.remoteagent.application

import dev.remoteagent.domain.Permission

/** O cartão da permissão. `sending` guarda a resposta a caminho: `true` permite, `false` nega. */
data class PermissionForm(
    val permission: Permission,
    val sending: Boolean? = null,
) {
    val denyLabel: String = "Negar"
    val allowLabel: String = "Permitir"
    val cutNotice: String? = "O texto foi cortado. Veja inteiro no computador.".takeIf { permission.truncated }

    /** A linha que fica no lugar do cartão. No comando importa o comando; no resto, o arquivo ou a ferramenta. */
    fun done(allow: Boolean): ConversationItem {
        val isCommand = permission.where.isBlank() || permission.where.startsWith("Na pasta ")
        val what = if (isCommand) permission.preview.lineSequence().first() else permission.where
        return ConversationItem.Noted("${if (allow) "Permitido" else "Negado"}: ${what.take(MAX_LINE)}")
    }

    private companion object {
        const val MAX_LINE = 120
    }
}
