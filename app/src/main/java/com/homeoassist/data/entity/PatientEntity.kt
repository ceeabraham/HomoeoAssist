package com.homeoassist.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "patients",
    indices = [Index(value = ["patientNumber"], unique = true)]
)
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientNumber: String,
    val name: String,
    val gender: String,
    val dateOfBirth: String? = null,
    val age: Int? = null,
    val phone: String? = null,
    val address: String? = null,
    val allergies: String? = null,
    val medicalHistory: String? = null,
    val familyHistory: String? = null,
    val pregnancyStatus: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
