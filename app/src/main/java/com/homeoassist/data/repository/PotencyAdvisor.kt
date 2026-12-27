package com.homeoassist.data.repository

data class PotencyInput(
    val age: Int? = null,
    val sensitivity: String = "Normal",
    val acuteChronic: String = "Chronic",
    val pastResponse: String = "Unknown",
    val pathologyDepth: String = "Superficial"
)

object PotencyAdvisor {
    fun suggest(input: PotencyInput): List<String> {
        val suggestions = mutableListOf<String>()
        val age = input.age
        if (age != null && (age < 12 || age > 65)) {
            suggestions += "Children/elderly: consider lower potency or LM potency."
        }
        if (input.sensitivity.equals("High", ignoreCase = true)) {
            suggestions += "High sensitivity: consider LM or low potency."
        }
        when (input.acuteChronic.lowercase()) {
            "acute" -> suggestions += "Acute condition: 30C is a common reference."
            "chronic" -> suggestions += "Chronic condition: 200C or 1M may be considered as per the case."
        }
        if (input.pastResponse.equals("Good", ignoreCase = true)) {
            suggestions += "Previous good response: repeat the same potency."
        }
        if (input.pathologyDepth.equals("Deep", ignoreCase = true)) {
            suggestions += "Deep pathology: constitutional high potency may be considered."
        }
        if (suggestions.isEmpty()) {
            suggestions += "No specific suggestion; assess the full case before prescribing."
        }
        return suggestions
    }
}
