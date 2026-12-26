package com.homeoassist

import com.homeoassist.data.repository.PrescriptionGrouper
import com.homeoassist.data.repository.PrescriptionInput
import org.junit.Assert.assertEquals
import org.junit.Test

class PrescriptionGrouperTest {
    @Test
    fun includesSuckTabletsInstructionForPills() {
        val groups = PrescriptionGrouper.group(
            listOf(
                PrescriptionInput(
                    remedyName = "Sulphur",
                    potency = "30",
                    quantityText = "4 pills",
                    temperature = "Suck tablets",
                    timing = "Morning",
                    administration = "Before Food"
                )
            )
        )

        assertEquals(listOf("Sulphur 30 | 4 pills | Suck tablets"), groups.single().remedies)
    }

    @Test
    fun groupsByTimingAndAdministration() {
        val prescriptions = listOf(
            PrescriptionInput(remedyName = "Sulphur", potency = "30", quantityText = "4 pills", timing = "Morning", administration = "Before Food"),
            PrescriptionInput(remedyName = "Nat Mur", potency = "200", quantityText = "4 tabs", timing = "Morning", administration = "Before Food"),
            PrescriptionInput(remedyName = "Calc Fluor", potency = "6X", quantityText = "5 drops", temperature = "Lukewarm water", timing = "Night", administration = "After Food")
        )

        val groups = PrescriptionGrouper.group(prescriptions)

        assertEquals(2, groups.size)
        val morning = groups.first { it.timing == "Morning" }
        assertEquals(listOf("Sulphur 30 | 4 pills", "Nat Mur 200 | 4 tabs"), morning.remedies)
    }
}
