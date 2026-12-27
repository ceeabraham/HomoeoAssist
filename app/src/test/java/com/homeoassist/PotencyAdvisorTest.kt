package com.homeoassist

import com.homeoassist.data.repository.PotencyAdvisor
import com.homeoassist.data.repository.PotencyInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PotencyAdvisorTest {
    @Test
    fun suggestsForClinicalFactors() {
        val suggestions = PotencyAdvisor.suggest(
            PotencyInput(
                age = 8,
                sensitivity = "High",
                acuteChronic = "Acute",
                pastResponse = "Good",
                pathologyDepth = "Deep"
            )
        )
        assertTrue(suggestions.any { it.contains("LM") })
        assertTrue(suggestions.any { it.contains("30C") })
        assertTrue(suggestions.any { it.contains("repeat") })
        assertTrue(suggestions.any { it.contains("constitutional") })
    }

    @Test
    fun defaultInputHasGeneralSuggestion() {
        val suggestions = PotencyAdvisor.suggest(PotencyInput(acuteChronic = ""))
        assertEquals(1, suggestions.size)
        assertTrue(suggestions.single().contains("No specific suggestion"))
    }
}
