package com.homeoassist

import com.homeoassist.repertory.RepertoryCandidate
import com.homeoassist.repertory.RepertoryRanker
import com.homeoassist.repertory.RepertoryRemedyLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepertoryRankerTest {
    @Test
    fun aggregatesOptionsAcrossRepertoriesAndAcceptsNullGrades() {
        val candidates = listOf(
            candidate(1, "kent", "Kent", "headache"),
            candidate(2, "hering", "Hering", "headache"),
            candidate(3, "other", "Other", "fever")
        )
        val links = mapOf(
            1L to listOf(RepertoryRemedyLink("Belladonna", null)),
            2L to listOf(RepertoryRemedyLink("Belladonna", 3)),
            3L to listOf(RepertoryRemedyLink("Aconitum napellus", null))
        )
        val result = RepertoryRanker.rank(candidates, links, listOf("headache"), 5, "headache")
        assertEquals("Belladonna", result.options.first().name)
        assertEquals(setOf("Kent", "Hering"), result.options.first().sources.toSet())
        assertEquals(2, result.rubrics.size)
        assertTrue(result.options.none { it.name == "Aconitum napellus" })
    }

    @Test
    fun printedHigherGradeCanIncreaseRankingWithoutInventingMissingGrades() {
        val candidates = listOf(
            candidate(1, "one", "Source one", "headache"),
            candidate(2, "two", "Source two", "headache")
        )
        val links = mapOf(
            1L to listOf(RepertoryRemedyLink("Remedy A", null)),
            2L to listOf(RepertoryRemedyLink("Remedy B", 3))
        )
        val result = RepertoryRanker.rank(candidates, links, listOf("headache"), 2)
        assertEquals("Remedy B", result.options.first().name)
        assertTrue(result.options.first().score > result.options.last().score)
    }

    @Test
    fun emptyInputReturnsNoOptions() {
        val result = RepertoryRanker.rank(emptyList(), emptyMap(), listOf("headache"), 5)
        assertTrue(result.options.isEmpty())
        assertTrue(result.rubrics.isEmpty())
    }

    private fun candidate(id: Long, sourceId: String, sourceTitle: String, text: String) =
        RepertoryCandidate(
            id = id,
            sourceId = sourceId,
            sourceTitle = sourceTitle,
            section = "Head",
            parent = null,
            text = text,
            rank = -id.toDouble()
        )
}
