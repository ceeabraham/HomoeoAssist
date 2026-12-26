package com.homeoassist.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favourite_remedies",
    indices = [Index(value = ["remedyName"], unique = true)]
)
data class FavouriteRemedyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remedyName: String
)
