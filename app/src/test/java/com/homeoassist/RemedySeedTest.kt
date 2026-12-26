package com.homeoassist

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
