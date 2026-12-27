package com.homeoassist

import com.homeoassist.data.repository.PatientFormRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PatientFormRulesTest {
    @Test
    fun genderOptionsExcludeTransgender() {
        assertEquals(listOf("Not specified", "Male", "Female"), PatientFormRules.genderOptions)
        assertFalse(PatientFormRules.genderOptions.contains("Transgender"))
    }

    @Test
    fun maleDisablesAndClearsPregnancyStatus() {
        assertFalse(PatientFormRules.isPregnancyEnabled("Male"))
        assertNull(PatientFormRules.pregnancyStatusForSave("Male", "pregnant"))
        assertNull(PatientFormRules.pregnancyStatusForSave("male", "pregnant"))
    }

    @Test
    fun femaleAndNotSpecifiedKeepPregnancyStatus() {
        assertTrue(PatientFormRules.isPregnancyEnabled("Female"))
        assertTrue(PatientFormRules.isPregnancyEnabled("Not specified"))
        assertEquals("pregnant", PatientFormRules.pregnancyStatusForSave("Female", " pregnant "))
        assertNull(PatientFormRules.pregnancyStatusForSave("Not specified", " "))
    }
}
