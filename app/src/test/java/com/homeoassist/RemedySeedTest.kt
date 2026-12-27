package com.homeoassist

import com.homeoassist.data.entity.RemedyEntity
import com.homeoassist.data.repository.RemedySeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun matchingUsesWordBoundariesForShortAliases() {
        val sulphur = RemedySeed.items.first { it.name == "Sulphur" }
        val rhusTox = RemedySeed.items.first { it.name == "Rhus Tox" }
        assertFalse(RemedySeed.contains("can blend Bryonia and Rhus Tox", sulphur))
        assertTrue(RemedySeed.contains("S", sulphur))
        assertTrue(RemedySeed.contains("Can I blend Bryonia and Rhus Tox?", rhusTox))
        assertTrue(RemedySeed.contains("bell + rhus ஒன்றாக கலக்கலாமா", rhusTox))
    }

    @Test
    fun commonAliasesResolveToFullRemedyNames() {
        val belladonna = RemedySeed.items.first { it.name == "Belladonna" }
        val rhusTox = RemedySeed.items.first { it.name == "Rhus Tox" }
        val sulphur = RemedySeed.items.first { it.name == "Sulphur" }

        assertEquals("Belladonna", RemedySeed.find("Bell", listOf(belladonna))?.name)
        assertEquals("Rhus Tox", RemedySeed.find("Rhus", listOf(rhusTox))?.name)
        assertEquals("Sulphur", RemedySeed.find("Sulp", listOf(sulphur))?.name)
    }

    @Test
    fun tamilRemedyAliasesRequireRemedyContext() {
        val belladonna = RemedySeed.items.first { it.name == "Belladonna" }
        assertTrue(RemedySeed.contains("பெண் antidotes சொல்", belladonna))
        assertFalse(RemedySeed.contains("பெண்", belladonna))
        assertEquals(
            listOf("Belladonna"),
            RemedySeed.findAll("பெண் antidotes சொல்", RemedySeed.items).map { it.name }
        )
    }

    @Test
    fun uniquePrefixesResolveAndAmbiguousPrefixesStayUnmatched() {
        assertEquals("Belladonna", RemedySeed.find("Bellad", RemedySeed.items)?.name)
        assertEquals("Rhus Tox", RemedySeed.find("Rhu", RemedySeed.items)?.name)
        assertEquals("Sulphur", RemedySeed.find("Sulp", RemedySeed.items)?.name)
        assertTrue(RemedySeed.findAll("Calc", RemedySeed.items).none { it.name.startsWith("Calc") })
    }

    @Test
    fun relationshipReferencesIncludeSafetyOnlyRemedies() {
        val remedies = RemedySeed.withRelationshipReferences(emptyList())
        assertTrue(remedies.any { it.name == "Camphor" })
        assertTrue(remedies.any { it.name == "Coffee" })
    }

    @Test
    fun relationshipMergeFillsBlankRoomDetails() {
        val remedies = RemedySeed.withRelationshipReferences(listOf(RemedyEntity(name = "Sulphur")))
        val sulphur = remedies.first { it.name == "Sulphur" }
        assertTrue(sulphur.inimical.isNotBlank())
        assertTrue(sulphur.antidotes.isNotBlank())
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
