package com.homeoassist

import com.homeoassist.ai.RemedyRelationshipDetails
import com.homeoassist.data.repository.RemedySeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemedyRelationshipDetailsTest {
    @Test
    fun formatsDirectAntidoteAndInimicalDetails() {
        val rhusTox = RemedySeed.items.first { it.name == "Rhus Tox" }

        val antidote = RemedyRelationshipDetails.format("Rhus antidote சொல்", rhusTox)
        val inimical = RemedyRelationshipDetails.format("Rhus inimical", rhusTox)

        assertTrue(antidote.contains("Rhus Tox"))
        assertTrue(antidote.contains("Camphor, Coffee"))
        assertTrue(inimical.contains("Inimical: Camphor"))
        assertFalse(antidote.contains("Enter a remedy"))
    }

    @Test
    fun returnsEmptyForNonRelationshipQuestions() {
        val rhusTox = RemedySeed.items.first { it.name == "Rhus Tox" }

        assertEquals("", RemedyRelationshipDetails.format("blend Rhus", rhusTox))
    }
}
