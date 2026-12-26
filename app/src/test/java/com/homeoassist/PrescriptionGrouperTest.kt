package com.homeoassist

import com.homeoassist.data.repository.PrescriptionGrouper
import com.homeoassist.data.repository.PrescriptionInput
import org.junit.Assert.assertEquals
import org.junit.Test

class PrescriptionGrouperTest {
    @Test
    fun groupsByTimingAndAdministration() {
        val prescriptions = listOf(
            PrescriptionInput(remedyName = "Sulphur", potency = "30", timing = "Morning", administration = "Before Food"),
            PrescriptionInput(remedyName = "Nat Mur", potency = "200", timing = "Morning", administration = "Before Food"),
            PrescriptionInput(remedyName = "Calc Fluor", potency = "6X", timing = "Night", administration = "After Food")
        )

        val groups = PrescriptionGrouper.group(prescriptions)

        assertEquals(2, groups.size)
        val morning = groups.first { it.timing == "Morning" }
        assertEquals(listOf("Sulphur 30", "Nat Mur 200"), morning.remedies)
    }
}
