package com.homeoassist.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "remedies",
    indices = [Index(value = ["name"], unique = true)]
)
data class RemedyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val aliases: String = "",
    val remedyType: String = "Single Remedy",
    val keyNotes: String = "",
    val complementary: String = "",
    val antidotes: String = "",
    val inimical: String = "",
    val followsWell: String = "",
    val durationOfAction: String = "Medium",
    val miasm: String = "",
    val thermals: String = ""
)
