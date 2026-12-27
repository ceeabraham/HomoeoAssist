package com.homeoassist.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "prescriptions",
    foreignKeys = [
        ForeignKey(
            entity = VisitEntity::class,
            parentColumns = ["id"],
            childColumns = ["visitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("visitId")]
)
data class PrescriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val visitId: Long,
    val remedyName: String,
    val potency: String,
    val drops: Int? = null,
    val quantityText: String? = null,
    val temperature: String? = null,
    val administration: String = "Before Food",
    val timing: String = "Morning",
    val durationDays: Int = 7,
    val remarks: String? = null,
    val repeatFrequency: String = "Daily",
    val sortOrder: Int = 0
)
