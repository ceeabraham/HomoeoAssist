package com.homeoassist.data.repository

data class GroupedPrescription(
    val timing: String,
    val administration: String,
    val remedies: List<String>
)

object PrescriptionGrouper {
    fun group(prescriptions: List<PrescriptionInput>): List<GroupedPrescription> =
        prescriptions
            .filter { it.remedyName.isNotBlank() }
            .groupBy { it.timing to it.administration }
            .map { (key, rows) ->
                GroupedPrescription(
                    timing = key.first,
                    administration = key.second,
                    remedies = rows.map { "${it.remedyName} ${it.potency}" }
                )
            }
}
