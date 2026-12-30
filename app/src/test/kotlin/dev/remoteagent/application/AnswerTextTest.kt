package dev.remoteagent.application

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnswerTextTest {
    private fun words(pieces: List<AnswerPiece>) = pieces.joinToString("") { piece -> piece.text }

    @Test
    fun boldCodeAndBulletsBecomeBlocks() {
        val blocks =
            answerBlocks(
                "Há **4 repositórios Git** dentro de `Acme`:\n" +
                    "\n" +
                    "- `acme-chat`\n" +
                    "- `acme-core`",
            )

        val first = blocks[0] as AnswerBlock.Paragraph
        assertEquals(AnswerPiece("4 repositórios Git", bold = true), first.pieces[1])
        assertEquals(AnswerPiece("Acme", code = true), first.pieces[3])
        assertEquals(AnswerBlock.Item("•", 0, listOf(AnswerPiece("acme-chat", code = true))), blocks[1])
        assertEquals(AnswerBlock.Item("•", 0, listOf(AnswerPiece("acme-core", code = true))), blocks[2])
    }

    @Test
    fun tableRowsKeepTheColumnNames() {
        val blocks =
            answerBlocks(
                "Antes\n| PR | Data | Estado |\n|---|:--:|---|\n" +
                    "| #16 | 18/12 | `a \\| b` |\n| #17 | |\n\nDepois | fim",
            )

        assertEquals(3, blocks.size)
        val table = blocks[1] as AnswerBlock.Table
        assertEquals(listOf("PR", "Data", "Estado"), table.header.map(::words))
        assertEquals(listOf("#16", "18/12", "a | b"), table.rows[0].map(::words))
        assertEquals(listOf("#17", "", ""), table.rows[1].map(::words))
        assertEquals("Depois | fim", words((blocks[2] as AnswerBlock.Paragraph).pieces))
    }

    @Test
    fun headingLosesTheMarks() {
        assertEquals(AnswerBlock.Heading(2, listOf(AnswerPiece("Abertas (4)"))), answerBlocks("## Abertas (4)").single())
        assertEquals(AnswerBlock.Paragraph(listOf(AnswerPiece("#1616 pronta"))), answerBlocks("#1616 pronta").single())
    }

    @Test
    fun onlyWebLinksOpen() {
        val pieces = answerPieces("veja **[a PR](https://exemplo.com/a_(b))** e [app.ts](src/app.ts#L3)")

        assertEquals(AnswerPiece("a PR", bold = true, link = "https://exemplo.com/a_(b)"), pieces[1])
        assertEquals("veja a PR e app.ts", words(pieces))
        assertNull(pieces.last().link)
        assertNull(answerPieces("[x](javascript:alert)").single().link)
    }

    @Test
    fun listsKeepNumbersAndDepth() {
        val blocks = answerBlocks("1. um\n   - dentro\n     - mais\n   segue\n2. dois\n\nfim")

        assertEquals(
            listOf("1." to 0, "•" to 1, "•" to 2, "2." to 0),
            blocks.filterIsInstance<AnswerBlock.Item>().map { item -> item.mark to item.depth },
        )
        assertEquals(listOf(1, 0), blocks.filterIsInstance<AnswerBlock.Paragraph>().map { text -> text.depth })
    }

    @Test
    fun codeBlockKeepsTheText() {
        val closed = answerBlocks("```kotlin\nval a = 1\n\n  # **b**\n```\nfim")
        assertEquals(AnswerBlock.Code("val a = 1\n\n  # **b**"), closed[0])
        assertEquals(2, closed.size)
        // A resposta ainda está chegando.
        assertEquals(AnswerBlock.Code("| a |"), answerBlocks("```\n| a |").single())
    }

    @Test
    fun looseMarksStayAsText() {
        for (text in listOf("2 * 3 * 4", "a **b", "um `dois", "[nota] solta", "snake_case_nome", "a*b*c", "****", "``")) {
            assertEquals(text, words(answerPieces(text)))
        }
        assertEquals(AnswerPiece("só isto", italic = true), answerPieces("*só isto*").single())
        assertEquals(AnswerBlock.Rule, answerBlocks("---").single())
        assertEquals(AnswerBlock.Quote(listOf(AnswerPiece("citado"))), answerBlocks("> citado").single())
    }

    @Test
    fun toolStatesUsePlainWords() {
        assertEquals("em andamento", toolStateLabel("running"))
        assertEquals("concluída", toolStateLabel("completed"))
        assertEquals("concluída", toolStateLabel("done"))
        assertEquals("falhou", toolStateLabel("failed"))
    }
}
