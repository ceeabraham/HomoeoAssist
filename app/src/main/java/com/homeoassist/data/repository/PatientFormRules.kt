package com.homeoassist.data.repository

object PatientFormRules {
    val genderOptions = listOf("Not specified", "Male", "Female")

    fun isPregnancyEnabled(gender: String): Boolean = !gender.equals("Male", ignoreCase = true)

    fun pregnancyStatusForSave(gender: String, pregnancyStatus: String?): String? =
        if (isPregnancyEnabled(gender)) pregnancyStatus?.trim()?.ifEmpty { null } else null
}
