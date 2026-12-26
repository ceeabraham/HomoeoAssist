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
                    remedies = rows.map { row ->
                        buildString {
                            append(row.remedyName)
                            if (row.potency.isNotBlank()) append(" ${row.potency}")
                            if (!row.quantityText.isNullOrBlank()) append(" | ${row.quantityText}")
                            if (!row.temperature.isNullOrBlank()) append(" | ${row.temperature}")
                        }
                    }
                )
            }
}
