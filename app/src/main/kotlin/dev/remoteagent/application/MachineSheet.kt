package dev.remoteagent.application

import dev.remoteagent.domain.MachinePath

/** O caminho em uso e se a última leitura por ele respondeu. */
data class Link(
    val path: MachinePath,
    val up: Boolean = true,
)

data class PathRow(
    val path: MachinePath,
    val address: String?,
    val active: Boolean,
    val badge: String?,
) {
    val detail: String = address ?: "Sem endereço. Toque para incluir."
}

data class MachineSheet(
    val step: Step,
    val active: MachinePath,
    val addresses: Map<MachinePath, String> = emptyMap(),
    val answered: Set<MachinePath> = emptySet(),
    val editing: MachinePath = active,
    val draft: String = "",
    val secret: String = "",
    /** A folha do segredo aberta direto pela tela de recusa: `Voltar` fecha, em vez de mostrar os caminhos. */
    val direct: Boolean = false,
    val saving: Boolean = false,
    val notice: String? = null,
    val alternative: MachinePath? = null,
) {
    val rows: List<PathRow> =
        MachinePath.entries.map { path ->
            PathRow(
                path = path,
                address = addresses[path],
                active = path == active,
                badge =
                    when {
                        path == active -> "Em uso"
                        path in answered -> "No ar"
                        else -> null
                    },
            )
        }
    val addressTitle: String = "Endereço do ${editing.label}"
    val addressHelp: String =
        when (editing) {
            MachinePath.Tunnel -> "Copie o endereço da página Túnel. O segredo continua o mesmo."
            else -> "Copie o endereço da página Celular. O segredo continua o mesmo."
        }
    val fallenTitle: String = "O ${active.label} não responde"
    val canSave: Boolean = draft.isNotBlank() && !saving
    val canSaveSecret: Boolean = secret.isNotBlank() && !saving

    fun edit(path: MachinePath): MachineSheet =
        copy(
            step = Step.Address,
            editing = path,
            draft = addresses[path] ?: if (path == MachinePath.Cable) MachinePath.CABLE_ADDRESS else "",
            notice = null,
        )

    fun replaceSecret(direct: Boolean = false): MachineSheet = copy(step = Step.Secret, secret = "", direct = direct, notice = null)

    fun paths(): MachineSheet = copy(step = Step.Paths, secret = "", notice = null, saving = false)

    /** `null` fecha a folha. */
    fun back(): MachineSheet? = if (direct) null else paths()

    override fun toString(): String = "MachineSheet(step=$step, active=$active)"

    enum class Step {
        Paths,
        Address,
        Secret,
        Forget,
        Fallen,
    }
}
