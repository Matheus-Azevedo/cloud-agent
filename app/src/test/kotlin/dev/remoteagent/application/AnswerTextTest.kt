package dev.remoteagent.application

import org.junit.Assert.assertEquals
import org.junit.Test

class AnswerTextTest {
    @Test
    fun boldCodeAndBulletsBecomeBlocks() {
        val blocks =
            answerBlocks(
                "Há **4 repositórios Git** dentro de `Acme`:\n" +
                    "\n" +
                    "- `acme-chat`\n" +
                    "- `acme-core`",
            )

        assertEquals(false, blocks[0].bullet)
        assertEquals("4 repositórios Git", blocks[0].pieces[1].text)
        assertEquals(true, blocks[0].pieces[1].bold)
        assertEquals("Acme", blocks[0].pieces[3].text)
        assertEquals(true, blocks[0].pieces[3].code)
        assertEquals(true, blocks[1].bullet)
        assertEquals("acme-chat", blocks[1].pieces.single().text)
        assertEquals("acme-core", blocks[2].pieces.single().text)
    }

    @Test
    fun toolStatesUsePlainWords() {
        assertEquals("em andamento", toolStateLabel("running"))
        assertEquals("concluída", toolStateLabel("completed"))
        assertEquals("concluída", toolStateLabel("done"))
        assertEquals("falhou", toolStateLabel("failed"))
    }
}
