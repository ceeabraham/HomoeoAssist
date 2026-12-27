package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.homeoassist.data.entity.FollowUpEntity

@Dao
interface FollowUpDao {
    @Query("SELECT * FROM follow_ups WHERE visitId = :visitId")
    suspend fun getFollowUps(visitId: Long): List<FollowUpEntity>

    @Query("SELECT * FROM follow_ups")
    suspend fun getAllFollowUps(): List<FollowUpEntity>

    @Insert
    suspend fun insertFollowUp(followUp: FollowUpEntity): Long

    @Insert
    suspend fun insertAll(followUps: List<FollowUpEntity>)

    @Query("DELETE FROM follow_ups")
    suspend fun deleteAll()

    @Query("DELETE FROM follow_ups WHERE visitId = :visitId")
    suspend fun deleteForVisit(visitId: Long)
}
