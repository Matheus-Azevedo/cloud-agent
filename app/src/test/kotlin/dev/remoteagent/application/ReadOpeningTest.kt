package dev.remoteagent.application

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ReadOpeningTest {
    @Test
    fun readOpeningReturnsTheRemoteAgentSentence() {
        val opening = ReadOpening().execute()

        assertEquals(
            "Remote-Agent é o cliente Android da Cloud Agents API.",
            opening.sentence,
        )
    }

    @Test
    fun readOpeningDoesNotOfferProduct() {
        val opening = ReadOpening().execute()

        assertFalse(opening.asksForKey)
        assertFalse(opening.listsAgents)
        assertFalse(opening.offersPairing)
    }
}
