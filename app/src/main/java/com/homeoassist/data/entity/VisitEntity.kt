package com.homeoassist.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "visits",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("patientId")]
)
data class VisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val visitDate: Long = System.currentTimeMillis(),
    val chiefComplaint: String,
    val symptoms: String = "",
    val diagnosis: String? = null,
    val miasm: String? = null,
    val totality: String? = null,
    val advice: String? = null,
    val doctorNotes: String? = null,
    val nextReview: String? = null,
    val mentalSymptoms: String? = null,
    val physicalGenerals: String? = null,
    val desiresAversions: String? = null,
    val modalities: String? = null,
    val investigations: String? = null,
    val aggravationLogger: String? = null,
    val ameliorationLogger: String? = null,
    val directionOfCure: String? = null
)
