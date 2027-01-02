package dev.remoteagent.application

import dev.remoteagent.domain.Question

/** O cartão da pergunta. Por pergunta, `picked` guarda as posições das opções marcadas e `written`, o texto livre. */
data class QuestionForm(
    val question: Question,
    val picked: Map<Int, Set<Int>> = emptyMap(),
    val written: Map<Int, String> = emptyMap(),
    val sending: Sending? = null,
) {
    enum class Sending { Answer, Skip }

    val title: String? = question.title.takeIf { title -> title.isNotBlank() && question.items.size > 1 }
    val multipleHint: String = "Pode marcar mais de uma."
    val skipLabel: String = "Pular"
    val continueLabel: String = "Continuar"
    val canAnswer: Boolean =
        sending == null &&
            question.items.withIndex().all { (index, item) ->
                if (item.open) written[index].orEmpty().isNotBlank() else picked[index].orEmpty().isNotEmpty()
            }

    /** Uma resposta por pergunta. Várias opções vão num texto só, na ordem da lista; o texto livre, sem espaço nas pontas. */
    val answers: List<String> =
        question.items.mapIndexed { index, item ->
            if (item.open) {
                written[index].orEmpty().trim()
            } else {
                picked[index]
                    .orEmpty()
                    .sorted()
                    .mapNotNull { option -> item.options.getOrNull(option) }
                    .joinToString(", ")
            }
        }

    fun pick(
        item: Int,
        option: Int,
    ): QuestionForm {
        if (sending != null) {
            return this
        }
        val before = picked[item].orEmpty()
        val after =
            when {
                question.items.getOrNull(item)?.multiple != true -> setOf(option)
                option in before -> before - option
                else -> before + option
            }
        return copy(picked = picked + (item to after))
    }

    fun write(
        item: Int,
        text: String,
    ): QuestionForm = if (sending != null) this else copy(written = written + (item to text))

    fun answered(skip: Boolean): AnsweredQuestion =
        AnsweredQuestion(
            id = question.id,
            heading = question.heading,
            rows =
                question.items.mapIndexed { index, item ->
                    AnswerRow(item.prompt, if (skip) SKIPPED else answers[index])
                },
        )

    companion object {
        const val SKIPPED: String = "Pulada"
        const val RECOMMENDED: String = "Recomendada"
        const val WRITE_HINT: String = "Escreva a resposta"
    }
}

data class AnswerRow(
    val prompt: String,
    /** `null` quando a resposta foi dada fora desta visita: o computador manda só a pergunta. */
    val answer: String?,
)

/** A resposta dada nesta visita, guardada enquanto a conversa está aberta. */
data class AnsweredQuestion(
    val id: String,
    val heading: String,
    val rows: List<AnswerRow>,
)
