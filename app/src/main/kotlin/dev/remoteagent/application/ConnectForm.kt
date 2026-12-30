package dev.remoteagent.application

import dev.remoteagent.domain.MachinePath

data class ConnectForm(
    val path: MachinePath = MachinePath.Wifi,
    val address: String = "",
    val secret: String = "",
    val connecting: Boolean = false,
    val notice: String? = null,
) {
    val title: String = "Conectar"
    val phrase: String =
        "Ligue este celular ao computador. O endereço e o segredo estão na página Celular do workspace-agent."
    val help: String =
        when (path) {
            MachinePath.Cable -> "Vale enquanto o celular está no cabo deste computador."
            MachinePath.Wifi -> "O celular e o computador estão na mesma rede. Copie o endereço da página Celular."
            MachinePath.Tunnel -> "Fora de casa. Copie o endereço da página Túnel. O segredo é o da página Celular."
        }
    val ready: Boolean = address.isNotBlank() && secret.isNotBlank() && !connecting

    fun choose(next: MachinePath): ConnectForm {
        val filled =
            when {
                next == MachinePath.Cable -> MachinePath.CABLE_ADDRESS
                address == MachinePath.CABLE_ADDRESS -> ""
                else -> address
            }
        return copy(path = next, address = filled)
    }

    override fun toString(): String = "ConnectForm(path=$path)"
}
