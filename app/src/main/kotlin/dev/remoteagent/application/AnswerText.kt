package dev.remoteagent.application

data class AnswerPiece(
    val text: String,
    val bold: Boolean = false,
    val code: Boolean = false,
)

data class AnswerBlock(
    val bullet: Boolean,
    val pieces: List<AnswerPiece>,
)

fun answerBlocks(source: String): List<AnswerBlock> {
    val blocks = mutableListOf<AnswerBlock>()
    for (line in source.replace("\r\n", "\n").split('\n')) {
        if (line.isBlank()) {
            continue
        }
        val trimmed = line.trim()
        val bullet = trimmed.startsWith("- ") || trimmed.startsWith("* ")
        val body = if (bullet) trimmed.drop(2) else trimmed
        val pieces = answerPieces(body)
        if (pieces.isNotEmpty()) {
            blocks += AnswerBlock(bullet, pieces)
        }
    }
    return blocks
}

fun answerPieces(source: String): List<AnswerPiece> {
    val pieces = mutableListOf<AnswerPiece>()
    var index = 0
    while (index < source.length) {
        if (source.startsWith("**", index)) {
            val end = source.indexOf("**", index + 2)
            if (end > index) {
                pieces += AnswerPiece(source.substring(index + 2, end), bold = true)
                index = end + 2
                continue
            }
        }
        if (source[index] == '`') {
            val end = source.indexOf('`', index + 1)
            if (end > index) {
                pieces += AnswerPiece(source.substring(index + 1, end), code = true)
                index = end + 1
                continue
            }
        }
        val next = nextMark(source, index + 1)
        pieces += AnswerPiece(source.substring(index, next))
        index = next
    }
    return pieces.filter { piece -> piece.text.isNotEmpty() }
}

fun toolStateLabel(state: String): String =
    when (state.lowercase()) {
        "running" -> "em andamento"
        "completed", "complete", "done", "success" -> "concluída"
        "error", "failed" -> "falhou"
        else -> state
    }

private fun nextMark(
    source: String,
    start: Int,
): Int {
    val bold = source.indexOf("**", start).let { found -> if (found < 0) source.length else found }
    val code = source.indexOf('`', start).let { found -> if (found < 0) source.length else found }
    return minOf(bold, code)
}
