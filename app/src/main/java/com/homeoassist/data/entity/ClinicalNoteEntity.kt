package com.homeoassist.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clinical_notes")
data class ClinicalNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
