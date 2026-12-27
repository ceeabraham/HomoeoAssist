package com.homeoassist.ai

data class PrescriptionSafetyInput(
    val remedyName: String,
    val potency: String,
    val timing: String = ""
)

data class RemedySafetyInfo(
    val name: String,
    val inimical: String = "",
    val antidotes: String = "",
    val complementary: String = "",
    val followsWell: String = "",
    val aliases: String = ""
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
        alerts += relationshipWarnings(valid, remedies)
        return alerts.toList()
    }

    fun relationshipReferences(
        prescriptions: List<PrescriptionSafetyInput>,
        remedies: List<RemedySafetyInfo>
    ): List<String> {
        val valid = prescriptions.filter { it.remedyName.isNotBlank() }
        val references = linkedSetOf<String>()
        for (index in valid.indices) {
            for (otherIndex in (index + 1) until valid.size) {
                val first = valid[index]
                val second = valid[otherIndex]
                val firstInfo = findRemedy(remedies, first.remedyName)
                val secondInfo = findRemedy(remedies, second.remedyName)
                if (firstInfo.references(second.remedyName, Relationship.COMPLEMENTARY) ||
                    secondInfo.references(first.remedyName, Relationship.COMPLEMENTARY)
                ) {
                    references += "Complementary reference: ${first.remedyName} + ${second.remedyName}."
                }
                if (firstInfo.references(second.remedyName, Relationship.FOLLOWS_WELL) ||
                    secondInfo.references(first.remedyName, Relationship.FOLLOWS_WELL)
                ) {
                    references += "Follows-well reference: ${first.remedyName} + ${second.remedyName}."
                }
            }
        }
        return references.toList()
    }

    private fun relationshipWarnings(
        prescriptions: List<PrescriptionSafetyInput>,
        remedies: List<RemedySafetyInfo>
    ): List<String> {
        val warnings = linkedSetOf<String>()
        for (index in prescriptions.indices) {
            for (otherIndex in (index + 1) until prescriptions.size) {
                val first = prescriptions[index]
                val second = prescriptions[otherIndex]
                val firstInfo = findRemedy(remedies, first.remedyName)
                val secondInfo = findRemedy(remedies, second.remedyName)
                if (firstInfo.references(second.remedyName, Relationship.INIMICAL) ||
                    secondInfo.references(first.remedyName, Relationship.INIMICAL)
                ) {
                    warnings += "Inimical combination warning: ${first.remedyName} and ${second.remedyName}. Verify before combining."
                }
                if (firstInfo.references(second.remedyName, Relationship.ANTIDOTE) ||
                    secondInfo.references(first.remedyName, Relationship.ANTIDOTE)
                ) {
                    warnings += "Antidote interaction warning: ${first.remedyName} and ${second.remedyName}. Verify before combining."
                }
            }
        }
        return warnings.toList()
    }

    private fun findRemedy(remedies: List<RemedySafetyInfo>, name: String): RemedySafetyInfo? =
        remedies.firstOrNull { remedy ->
            remedy.name.equals(name.trim(), ignoreCase = true) ||
                remedy.aliases.split(',').any { alias ->
                    alias.isNotBlank() && alias.trim().equals(name.trim(), ignoreCase = true)
                }
        }

    private fun RemedySafetyInfo?.references(remedyName: String, relationship: Relationship): Boolean {
        if (this == null) return false
        val reference = when (relationship) {
            Relationship.INIMICAL -> inimical
            Relationship.ANTIDOTE -> antidotes
            Relationship.COMPLEMENTARY -> complementary
            Relationship.FOLLOWS_WELL -> followsWell
        }
        return reference.split(Regex("[,;]")).any { item ->
            item.trim().equals(remedyName.trim(), ignoreCase = true)
        }
    }

    private enum class Relationship {
        INIMICAL,
        ANTIDOTE,
        COMPLEMENTARY,
        FOLLOWS_WELL
    }
}
