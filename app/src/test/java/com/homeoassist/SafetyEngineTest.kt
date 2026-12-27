package com.homeoassist

import com.homeoassist.ai.PrescriptionSafetyInput
import com.homeoassist.ai.RemedySafetyInfo
import com.homeoassist.ai.SafetyEngine
import com.homeoassist.data.repository.RemedySeed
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
    fun allowsDifferentRemediesWithSamePotencyForDoctorReview() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(
                PrescriptionSafetyInput("A", "30", "Morning"),
                PrescriptionSafetyInput("B", "30", "Night")
            ),
            allergies = null,
            remedies = emptyList()
        )
        assertEquals(emptyList<String>(), alerts)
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

    @Test
    fun detectsConfiguredAntidoteInteraction() {
        val alerts = SafetyEngine.check(
            prescriptions = listOf(
                PrescriptionSafetyInput("A", "30"),
                PrescriptionSafetyInput("B", "30")
            ),
            allergies = null,
            remedies = listOf(
                RemedySafetyInfo("A", antidotes = "B"),
                RemedySafetyInfo("B")
            )
        )
        assertTrue(alerts.any { it.contains("Antidote interaction") })
    }

    @Test
    fun bryoniaAndRhusToxHaveConfiguredRelationshipReferences() {
        val remedies = RemedySeed.items.map {
            RemedySafetyInfo(it.name, it.inimical, it.antidotes, it.complementary, it.followsWell, it.aliases)
        }
        val references = SafetyEngine.relationshipReferences(
            listOf(
                PrescriptionSafetyInput("Bryonia", ""),
                PrescriptionSafetyInput("Rhus Tox", "")
            ),
            remedies
        )

        assertTrue(references.any { it.contains("Complementary") })
        assertTrue(references.any { it.contains("Follows-well") })
    }

    @Test
    fun bellAndRhusToxHaveConfiguredRelationshipReferences() {
        val remedies = RemedySeed.withRelationshipReferences(emptyList()).map {
            RemedySafetyInfo(it.name, it.inimical, it.antidotes, it.complementary, it.followsWell, it.aliases)
        }
        val references = SafetyEngine.relationshipReferences(
            listOf(
                PrescriptionSafetyInput("Belladonna", ""),
                PrescriptionSafetyInput("Rhus Tox", "")
            ),
            remedies
        )

        assertTrue(references.any { it.contains("Complementary") })
        assertTrue(references.none { it.contains("Follows-well") })
    }

    @Test
    fun detectsSeedAntidoteAndInimicalBlendWarnings() {
        val remedies = RemedySeed.withRelationshipReferences(emptyList()).map {
            RemedySafetyInfo(it.name, it.inimical, it.antidotes, it.complementary, it.followsWell, it.aliases)
        }
        val alerts = SafetyEngine.check(
            listOf(
                PrescriptionSafetyInput("Sulphur", ""),
                PrescriptionSafetyInput("Camphor", "")
            ),
            null,
            remedies
        )

        assertTrue(alerts.any { it.contains("Inimical combination") })
        assertTrue(alerts.any { it.contains("Antidote interaction") })
    }

    @Test
    fun returnsComplementaryAndFollowsWellReferences() {
        val prescriptions = listOf(
            PrescriptionSafetyInput("A", "30"),
            PrescriptionSafetyInput("B", "30")
        )
        val remedies = listOf(
            RemedySafetyInfo("A", complementary = "B", followsWell = "B"),
            RemedySafetyInfo("B")
        )

        val references = SafetyEngine.relationshipReferences(prescriptions, remedies)

        assertTrue(references.any { it.contains("Complementary") })
        assertTrue(references.any { it.contains("Follows-well") })
    }
}
