package dev.remoteagent.domain

/** A pergunta que segura a run. O `id` diz a qual pergunta a resposta pertence. */
data class Question(
    val id: String,
    val title: String,
    val items: List<QuestionItem>,
) {
    /** O texto que o `workspace-agent` grava na linha `question` da conversa. */
    val heading: String = title.ifBlank { items.firstOrNull()?.prompt.orEmpty() }
}

data class QuestionItem(
    val prompt: String,
    val options: List<String>,
    val multiple: Boolean,
    /** Uma entrada por opção, na mesma ordem, ou nenhuma. */
    val details: List<OptionDetail> = emptyList(),
) {
    /** Sem opções, a resposta é um texto livre. */
    val open: Boolean = options.isEmpty()
}

data class OptionDetail(
    val description: String = "",
    val recommended: Boolean = false,
)
