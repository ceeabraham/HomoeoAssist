package com.homeoassist

import com.homeoassist.ai.PrescriptionSafetyInput
import com.homeoassist.ai.RemedySafetyInfo
import com.homeoassist.ai.SafetyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyEngineTest {
    @Test
    fun detectsDuplicateMedicine() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(
                PrescriptionSafetyInput("Sulphur", "30"),
                PrescriptionSafetyInput("sulphur", "200")
            ),
            allergies = null,
            remedies = emptyList()
        )
        assertTrue(alerts.any { it.contains("Duplicate medicine") })
    }

    @Test
    fun detectsAllergyMatch() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(PrescriptionSafetyInput("Sulphur", "30")),
            allergies = "Sulphur allergy",
            remedies = emptyList()
        )
        assertTrue(alerts.any { it.contains("Allergy warning") })
    }

    @Test
    fun detectsConfiguredInimicalCombination() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(
                PrescriptionSafetyInput("A", "30"),
                PrescriptionSafetyInput("B", "30")
            ),
            allergies = null,
            remedies = listOf(
                RemedySafetyInfo("A", "B"),
                RemedySafetyInfo("B", "")
            )
        )
        assertTrue(alerts.any { it.contains("Inimical combination") })
    }

    @Test
    fun detectsRepeatedHighPotency() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(
                PrescriptionSafetyInput("Sulphur", "1M"),
                PrescriptionSafetyInput("Nat Mur", "1M")
            ),
            allergies = null,
            remedies = emptyList()
        )
        assertTrue(alerts.any { it.contains("High potency repeat") })
    }

    @Test
    fun detectsDuplicatePotencyAcrossTimings() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(
                PrescriptionSafetyInput("A", "30", "Morning"),
                PrescriptionSafetyInput("B", "30", "Night")
            ),
            allergies = null,
            remedies = emptyList()
        )
        assertTrue(alerts.any { it.contains("Duplicate potency") })
    }

    @Test
    fun detectsPregnancyHighPotencyWarning() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(PrescriptionSafetyInput("Sulphur", "1M")),
            allergies = null,
            remedies = emptyList(),
            pregnancy = true
        )
        assertTrue(alerts.any { it.contains("Pregnancy warning") })
    }

    @Test
    fun allowsSingleUnmatchedRemedy() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(PrescriptionSafetyInput("Sulphur", "30")),
            allergies = null,
            remedies = emptyList()
        )
        assertEquals(emptyList<String>(), alerts)
    }
}
