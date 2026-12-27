package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.homeoassist.data.entity.PrescriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrescriptionDao {
    @Query("SELECT * FROM prescriptions WHERE visitId = :visitId ORDER BY sortOrder")
    fun observePrescriptions(visitId: Long): Flow<List<PrescriptionEntity>>

    @Query("SELECT * FROM prescriptions WHERE visitId = :visitId ORDER BY sortOrder")
    suspend fun getPrescriptions(visitId: Long): List<PrescriptionEntity>

    @Query("SELECT * FROM prescriptions")
    suspend fun getAllPrescriptions(): List<PrescriptionEntity>

    @Query("SELECT * FROM prescriptions WHERE LOWER(remedyName) LIKE '%' || LOWER(:query) || '%' ORDER BY visitId DESC")
    suspend fun findByRemedy(query: String): List<PrescriptionEntity>

    @Insert
    suspend fun insertPrescription(prescription: PrescriptionEntity): Long

    @Insert
    suspend fun insertAll(prescriptions: List<PrescriptionEntity>)

    @Query("DELETE FROM prescriptions")
    suspend fun deleteAll()

    @Query("DELETE FROM prescriptions WHERE visitId = :visitId")
    suspend fun deleteForVisit(visitId: Long)
}
