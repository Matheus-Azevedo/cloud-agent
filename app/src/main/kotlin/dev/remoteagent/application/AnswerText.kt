package dev.remoteagent.application

data class AnswerPiece(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val code: Boolean = false,
    val link: String? = null,
)

/** Um trecho da resposta, já sem as marcas de formatação. */
sealed interface AnswerBlock {
    data class Paragraph(
        val pieces: List<AnswerPiece>,
        val depth: Int = 0,
    ) : AnswerBlock

    data class Heading(
        val level: Int,
        val pieces: List<AnswerPiece>,
    ) : AnswerBlock

    /** `mark` é o ponto ou o número da lista. */
    data class Item(
        val mark: String,
        val depth: Int,
        val pieces: List<AnswerPiece>,
    ) : AnswerBlock

    data class Quote(
        val pieces: List<AnswerPiece>,
    ) : AnswerBlock

    data class Code(
        val text: String,
    ) : AnswerBlock

    data class Table(
        val header: List<List<AnswerPiece>>,
        val rows: List<List<List<AnswerPiece>>>,
    ) : AnswerBlock

    data object Rule : AnswerBlock
}

fun answerBlocks(source: String): List<AnswerBlock> = AnswerReader(source).read()

private class AnswerReader(
    source: String,
) {
    private val lines = source.replace("\r\n", "\n").split('\n')
    private val blocks = mutableListOf<AnswerBlock>()

    // Recuo de cada lista aberta, da de fora para a de dentro.
    private val indents = mutableListOf<Int>()
    private var index = 0

    fun read(): List<AnswerBlock> {
        while (index < lines.size) {
            val line = lines[index]
            if (line.isBlank()) {
                index += 1
            } else if (!code(line) && !table(line)) {
                single(line)
                index += 1
            }
        }
        return blocks
    }

    private fun code(line: String): Boolean {
        val open = FENCE.find(line) ?: return false
        val indent = open.groupValues[1].length
        val fence = open.groupValues[2]
        val body = mutableListOf<String>()
        index += 1
        // Sem a marca do fim, a resposta ainda está chegando: o resto é código.
        while (index < lines.size && !closes(lines[index], fence)) {
            body += lines[index].let { text -> text.drop(minOf(indent, indentOf(text))) }
            index += 1
        }
        index += 1
        if (body.any { text -> text.isNotBlank() }) {
            blocks += AnswerBlock.Code(body.joinToString("\n").trimEnd())
        }
        return true
    }

    private fun closes(
        line: String,
        fence: String,
    ): Boolean = line.trim().let { text -> text.length >= fence.length && text.all { char -> char == fence[0] } }

    private fun table(line: String): Boolean {
        val divider = lines.getOrNull(index + 1)
        if ('|' !in line || divider == null || '|' !in divider || !DIVIDER.matches(divider)) {
            return false
        }
        val header = cells(line)
        if (header.size != cells(divider).size) {
            return false
        }
        index += 2
        val rows = mutableListOf<List<List<AnswerPiece>>>()
        while (index < lines.size && lines[index].isNotBlank() && '|' in lines[index]) {
            val row = cells(lines[index])
            rows += List(header.size) { column -> answerPieces(row.getOrElse(column) { "" }) }
            index += 1
        }
        indents.clear()
        blocks += AnswerBlock.Table(header.map(::answerPieces), rows)
        return true
    }

    private fun single(line: String) {
        val text = line.trim()
        val heading = HEADING.matchEntire(text)
        val item = ITEM.matchEntire(text)
        when {
            RULE.matches(text) -> {
                indents.clear()
                blocks += AnswerBlock.Rule
            }

            heading != null -> {
                indents.clear()
                add(heading.groupValues[2]) { pieces -> AnswerBlock.Heading(heading.groupValues[1].length, pieces) }
            }

            item != null -> {
                val depth = depthOf(indentOf(line))
                val mark = item.groupValues[1].let { found -> if (found[0].isDigit()) found else "•" }
                add(item.groupValues[2]) { pieces -> AnswerBlock.Item(mark, depth, pieces) }
            }

            text.startsWith(">") -> {
                add(text.dropWhile { char -> char == '>' || char == ' ' }) { AnswerBlock.Quote(it) }
            }

            else -> {
                val indent = indentOf(line)
                indents.removeAll { open -> open >= indent }
                add(text) { pieces -> AnswerBlock.Paragraph(pieces, indents.size) }
            }
        }
    }

    private fun depthOf(indent: Int): Int {
        indents.removeAll { open -> open >= indent }
        indents += indent
        return indents.size - 1
    }

    private fun add(
        text: String,
        block: (List<AnswerPiece>) -> AnswerBlock,
    ) {
        val pieces = answerPieces(text)
        if (pieces.isNotEmpty()) {
            blocks += block(pieces)
        }
    }

    private fun indentOf(line: String): Int = line.replace("\t", "    ").let { text -> text.length - text.trimStart().length }

    private fun cells(line: String): List<String> =
        line
            .trim()
            .removePrefix("|")
            .let { text -> if (text.endsWith("|") && !text.endsWith("\\|")) text.dropLast(1) else text }
            .split(CELL)
            .map { cell -> cell.trim().replace("\\|", "|") }

    private companion object {
        val FENCE = Regex("^(\\s*)(`{3,}|~{3,})[^`]*$")
        val DIVIDER = Regex("^\\s*\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)*\\|?\\s*$")
        val HEADING = Regex("^(#{1,6})\\s+(.*?)(?:\\s+#+)?$")
        val ITEM = Regex("^([-*+•]|\\d{1,9}[.)])\\s+(.*)$")
        val RULE = Regex("^(?:(?:-\\s*){3,}|(?:\\*\\s*){3,}|(?:_\\s*){3,})$")
        val CELL = Regex("(?<!\\\\)\\|")
    }
}

fun answerPieces(source: String): List<AnswerPiece> =
    buildList { pieces(source, AnswerPiece(""), this) }.filter { piece -> piece.text.isNotEmpty() }

/** `style` traz o que as marcas de fora já ligaram, como o negrito em volta de um link. */
private fun pieces(
    source: String,
    style: AnswerPiece,
    out: MutableList<AnswerPiece>,
) {
    var plain = 0
    var index = 0
    while (index < source.length) {
        val mark = markAt(source, index, style)
        if (mark == null) {
            index += 1
            continue
        }
        out += style.copy(text = source.substring(plain, index))
        if (mark.style.code) {
            out += mark.style.copy(text = mark.inner)
        } else {
            pieces(mark.inner, mark.style, out)
        }
        index = mark.end
        plain = index
    }
    out += style.copy(text = source.substring(plain))
}

private class Mark(
    val inner: String,
    val style: AnswerPiece,
    val end: Int,
)

private fun markAt(
    source: String,
    index: Int,
    style: AnswerPiece,
): Mark? =
    when (source[index]) {
        '`' -> {
            between(source, index, "`", style.copy(code = true))
        }

        '*' -> {
            if (source.startsWith("**", index)) {
                between(source, index, "**", style.copy(bold = true))
            } else {
                italic(source, index, style)
            }
        }

        '[' -> {
            link(source, index, style)
        }

        else -> {
            null
        }
    }

private fun between(
    source: String,
    index: Int,
    mark: String,
    style: AnswerPiece,
): Mark? {
    val start = index + mark.length
    val end = source.indexOf(mark, start)
    return if (end > start) Mark(source.substring(start, end), style, end + mark.length) else null
}

/** `2 * 3 * 4` não é itálico: a marca encosta no texto dos dois lados. */
private fun italic(
    source: String,
    index: Int,
    style: AnswerPiece,
): Mark? {
    val found = between(source, index, "*", style.copy(italic = true)) ?: return null
    val touches = !found.inner.first().isWhitespace() && !found.inner.last().isWhitespace()
    val loose = index == 0 || !source[index - 1].isLetterOrDigit()
    return found.takeIf { touches && loose }
}

/** Só endereço da web abre. Caminho de arquivo do computador fica com o nome, sem toque. */
private fun link(
    source: String,
    index: Int,
    style: AnswerPiece,
): Mark? {
    val found = LINK.matchAt(source, index) ?: return null
    val (name, target) = found.destructured
    val web = target.startsWith("https://", ignoreCase = true) || target.startsWith("http://", ignoreCase = true)
    return Mark(name, if (web) style.copy(link = target) else style, found.range.last + 1)
}

private val LINK = Regex("\\[([^\\[\\]]+)\\]\\(<?((?:[^()\\s<>]|\\([^()\\s]*\\))+)>?(?:\\s+\"[^\"]*\")?\\)")

fun toolStateLabel(state: String): String =
    when (state.lowercase()) {
        "running" -> "em andamento"
        "completed", "complete", "done", "success" -> "concluída"
        "error", "failed" -> "falhou"
        else -> state
    }
