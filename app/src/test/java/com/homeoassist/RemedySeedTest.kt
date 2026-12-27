package com.homeoassist

import com.homeoassist.data.entity.RemedyEntity
import com.homeoassist.data.repository.RemedySeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemedySeedTest {
    @Test
    fun aconiteAliasIsAvailable() {
        val aconitum = RemedySeed.items.first { it.name == "Aconitum" }
        assertTrue(aconitum.aliases.split(',').any { it.trim().equals("Aconite", ignoreCase = true) })
    }

    @Test
    fun remedyLookupFallsBackToSeedAndPrefersPrimaryMatch() {
        val primary = RemedyEntity(name = "Belladonna", aliases = "Bell", keyNotes = "primary")
        val seedMatch = RemedySeed.findWithFallback("Aconite", listOf(primary))
        assertEquals("Aconitum", seedMatch?.name)
        val primaryMatch = RemedySeed.findWithFallback("Belladonna", listOf(primary))
        assertEquals("primary", primaryMatch?.keyNotes)
    }

    @Test
    fun seedHasUniqueNamesAndRelationshipDetails() {
        val names = RemedySeed.items.map { it.name.lowercase() }
        assertEquals(names.size, names.distinct().size)
        assertTrue(RemedySeed.items.size >= 25)
        RemedySeed.items.forEach { remedy ->
            assertTrue(remedy.keyNotes.isNotBlank())
            assertTrue(remedy.durationOfAction.isNotBlank())
        }
        assertTrue(RemedySeed.items.any { it.complementary.isNotBlank() })
        assertTrue(RemedySeed.items.any { it.inimical.isNotBlank() })
    }
}
