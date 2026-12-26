package com.homeoassist.data.repository

data class PrescriptionInput(
    val remedyName: String = "",
    val potency: String = "30",
    val drops: Int? = null,
    val quantityText: String? = null,
    val temperature: String? = null,
    val administration: String = "Before Food",
    val timing: String = "Morning",
    val durationDays: Int = 7,
    val remarks: String = "",
    val repeatFrequency: String = "Daily"
)

data class FollowUpInput(
    val symptom: String = "",
    val status: String = "Same"
)

data class VisitInput(
    val patientId: Long,
    val chiefComplaint: String,
    val symptoms: String = "",
    val diagnosis: String = "",
    val miasm: String = "",
    val totality: String = "",
    val advice: String = "",
    val doctorNotes: String = "",
    val nextReview: String = "",
    val mentalSymptoms: String = "",
    val physicalGenerals: String = "",
    val desiresAversions: String = "",
    val modalities: String = "",
    val investigations: String = "",
    val aggravationLogger: String = "",
    val ameliorationLogger: String = "",
    val directionOfCure: String = "",
    val prescriptions: List<PrescriptionInput> = emptyList(),
    val followUps: List<FollowUpInput> = emptyList()
)
