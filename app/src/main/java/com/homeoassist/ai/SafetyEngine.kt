package com.homeoassist.ai

data class PrescriptionSafetyInput(
    val remedyName: String,
    val potency: String,
    val timing: String = ""
)

data class RemedySafetyInfo(
    val name: String,
    val inimical: String = ""
)

object SafetyEngine {
    fun check(
        prescriptions: List<PrescriptionSafetyInput>,
        allergies: String?,
        remedies: List<RemedySafetyInfo>,
        pregnancy: Boolean = false
    ): List<String> {
        val alerts = linkedSetOf<String>()
        val valid = prescriptions.filter { it.remedyName.isNotBlank() }
        val counts = valid.groupingBy { it.remedyName.trim().lowercase() }.eachCount()
        counts.filterValues { it > 1 }.keys.forEach { name ->
            alerts += "Duplicate medicine warning: $name is prescribed more than once."
        }
        val highPotencyCount = valid.count {
            it.potency.trim().uppercase() in setOf("1M", "10M", "CM")
        }
        if (highPotencyCount > 1) {
            alerts += "High potency repeat warning: 1M or higher potency is repeated."
        }
        val potencyGroups = valid.groupBy { it.potency.trim().uppercase() }
        potencyGroups.forEach { (potency, rows) ->
            if (potency.isNotBlank() && rows.size > 1) {
                val differentRemedies = rows.map { it.remedyName.trim().lowercase() }.distinct().size > 1
                val differentTimings = rows.map { it.timing.trim().lowercase() }.distinct().size > 1
                if (differentRemedies || differentTimings) {
                    alerts += "Duplicate potency warning: $potency is repeated across remedies or timings."
                }
            }
        }
        if (pregnancy && valid.any { it.potency.trim().uppercase() in setOf("1M", "10M", "CM") }) {
            alerts += "Pregnancy warning: high potency remedy is prescribed to a pregnant patient."
        }
        val allergyText = allergies?.lowercase().orEmpty()
        valid.forEach { prescription ->
            val name = prescription.remedyName.trim()
            if (allergyText.contains(name.lowercase())) {
                alerts += "Allergy warning: $name matches the patient allergy record."
            }
        }
        valid.forEach { prescription ->
            val remedy = remedies.firstOrNull {
                it.name.equals(prescription.remedyName.trim(), ignoreCase = true)
            }
            val inimical = remedy?.inimical.orEmpty()
            if (inimical.isNotBlank()) {
                valid.filter { it !== prescription }.forEach { other ->
                    if (inimical.contains(other.remedyName.trim(), ignoreCase = true)) {
                        alerts += "Inimical combination warning: ${prescription.remedyName} and ${other.remedyName}."
                    }
                }
            }
        }
        return alerts.toList()
    }
}
