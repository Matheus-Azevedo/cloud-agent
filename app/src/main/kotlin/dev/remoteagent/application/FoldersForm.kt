package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.Folder

data class FoldersForm(
    val list: AgentsForm,
    val phase: Phase,
    val folders: List<Folder>,
    val addressDraft: String,
    val secretDraft: String,
    val selected: String?,
    val prompt: String,
    val notice: String?,
    val noticeIsError: Boolean,
    val path: MachinePath = MachinePath.Wifi,
    val conversations: List<Conversation> = emptyList(),
) {
    val title: String = "Diretório local"
    val phrase: String = PHRASE
    val emptyCopy: String = EMPTY
    val retryLabel: String = "Tentar de novo"
    val refreshLabel: String = "Atualizar"
    val saveLabel: String = "Usar esta máquina"
    val addressLabel: String = "Endereço"
    val secretLabel: String = "Segredo"
    val promptLabel: String = "Prompt"
    val openLabel: String = "Abrir run"
    val disconnectLabel: String = "Desconectar"
    val cableLabel: String = MachinePath.Cable.label
    val wifiLabel: String = MachinePath.Wifi.label
    val tunnelLabel: String = MachinePath.Tunnel.label
    val pathHelp: String =
        when (path) {
            MachinePath.Cable -> CABLE_HELP
            MachinePath.Wifi -> WIFI_HELP
            MachinePath.Tunnel -> TUNNEL_HELP
        }
    val connectedLine: String = "Conectado por ${path.label}."
    val showsAsk: Boolean = phase == Phase.Ask
    val showsDisconnect: Boolean = !showsAsk
    val showsFolders: Boolean = phase == Phase.Ready
    val showsEmpty: Boolean = phase == Phase.Empty
    val showsRetry: Boolean = phase == Phase.Unreachable
    val showsRefresh: Boolean = phase == Phase.Ready || phase == Phase.Empty
    val showsPrompt: Boolean = false
    val showsConversationList: Boolean = phase == Phase.Ready || phase == Phase.Empty
    val emptyConversations: String = "Nenhuma conversa ainda."
    val foldersLabel: String = "Diretórios"
    val conversationsLabel: String = "Conversas"

    fun listed(folders: List<Folder>): FoldersForm =
        copy(
            phase = Phase.Ready,
            folders = folders,
            selected = null,
            prompt = "",
            notice = null,
            noticeIsError = false,
            addressDraft = "",
            secretDraft = "",
        )

    fun emptied(): FoldersForm =
        copy(
            phase = Phase.Empty,
            folders = emptyList(),
            selected = null,
            prompt = "",
            notice = null,
            noticeIsError = false,
            addressDraft = "",
            secretDraft = "",
        )

    fun unreachable(): FoldersForm =
        copy(
            phase = Phase.Unreachable,
            folders = emptyList(),
            selected = null,
            notice = UNREACHABLE,
            noticeIsError = true,
            addressDraft = "",
            secretDraft = "",
        )

    fun choose(path: MachinePath): FoldersForm {
        val address =
            when {
                path == MachinePath.Cable -> MachinePath.CABLE_ADDRESS
                addressDraft == MachinePath.CABLE_ADDRESS -> ""
                else -> addressDraft
            }
        return copy(path = path, addressDraft = address)
    }

    fun told(
        text: String,
        error: Boolean,
    ): FoldersForm = copy(notice = text, noticeIsError = error)

    enum class Phase {
        Ask,
        Ready,
        Empty,
        Unreachable,
    }

    companion object {
        const val PHRASE: String =
            "Diretórios cadastrados neste computador. Para incluir outro, use a página aberta nele."
        const val EMPTY: String = "Nenhum diretório ainda."
        const val UNREACHABLE: String = "O processo desta máquina não respondeu."
        const val OPENED: String = "Run aberta neste diretório."
        const val NEED_PROMPT: String = "Informe o prompt."
        const val MISSING: String = "Esse diretório não está na lista."
        const val NO_KEY: String = "Sem chave gravada, uma run local não começa."
        const val NOT_STARTED: String = "A run não começou."
        const val CABLE_HELP: String =
            "Vale enquanto o tablet está no cabo deste computador. O endereço é http://127.0.0.1:8765."
        const val WIFI_HELP: String =
            "O tablet e o computador estão na mesma rede. Copie o endereço da página Celular."
        const val TUNNEL_HELP: String =
            "Fora de casa. Copie o endereço da página Túnel. O segredo é o da página Celular."

        fun asking(list: AgentsForm): FoldersForm =
            FoldersForm(
                list = list,
                phase = Phase.Ask,
                folders = emptyList(),
                addressDraft = "",
                secretDraft = "",
                selected = null,
                prompt = "",
                notice = null,
                noticeIsError = false,
            )
    }
}
