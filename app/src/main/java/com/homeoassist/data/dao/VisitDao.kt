package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.homeoassist.data.entity.VisitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE patientId = :patientId ORDER BY visitDate DESC")
    fun observeVisits(patientId: Long): Flow<List<VisitEntity>>

    @Query("SELECT * FROM visits WHERE id = :id")
    suspend fun getVisit(id: Long): VisitEntity?

    @Query("SELECT * FROM visits WHERE patientId = :patientId ORDER BY visitDate DESC")
    suspend fun getVisits(patientId: Long): List<VisitEntity>

    @Query("SELECT * FROM visits WHERE patientId = :patientId ORDER BY visitDate DESC LIMIT 1")
    suspend fun lastVisit(patientId: Long): VisitEntity?

    @Query("SELECT * FROM visits ORDER BY visitDate DESC LIMIT 50")
    suspend fun recentVisits(): List<VisitEntity>

    @Query("SELECT * FROM visits")
    suspend fun getAllVisits(): List<VisitEntity>

    @Query("SELECT * FROM visits WHERE LOWER(chiefComplaint) LIKE '%' || LOWER(:query) || '%' OR LOWER(symptoms) LIKE '%' || LOWER(:query) || '%' ORDER BY visitDate DESC LIMIT 10")
    suspend fun searchVisits(query: String): List<VisitEntity>

    @Insert
    suspend fun insertVisit(visit: VisitEntity): Long

    @Insert
    suspend fun insertAll(visits: List<VisitEntity>)

    @Query("DELETE FROM visits")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM visits")
    suspend fun count(): Int
}
