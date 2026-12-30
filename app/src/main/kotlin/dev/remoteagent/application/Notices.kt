package dev.remoteagent.application

object Notices {
    const val UNREACHABLE: String = "O processo desta máquina não respondeu."
    const val OUTDATED: String =
        "O app e o computador estão em versões diferentes. Atualize os dois e suba o guia de novo, em Celular."
    const val REFUSED: String = "Segredo recusado."
    const val NEED_PROMPT: String = "Informe o prompt."
    const val MISSING: String = "Esse diretório não está na lista."
    const val NO_KEY: String = "Sem chave gravada, uma run local não começa."
    const val NOT_STARTED: String = "A run não começou."
    const val BUSY: String = "Já existe uma run."
    const val NOT_STOPPABLE: String = "Essa run já não pode ser cancelada."
    const val READ_ONLY: String =
        "Só leitura. Para enviar daqui, ligue “Claude pelo celular” na página Celular do Início."
    const val QUESTION_DONE: String = "Essa pergunta já foi respondida."
    const val QUESTION_INCOMPLETE: String = "Responda todas as perguntas."
    const val PERMISSION_DONE: String = "Esse pedido já foi respondido."
    const val UNKNOWN_MODEL: String = "Esse modelo não está na lista."
    const val NO_CONVERSATIONS_READ: String = "As conversas não vieram. Puxe a lista para tentar de novo."
}
