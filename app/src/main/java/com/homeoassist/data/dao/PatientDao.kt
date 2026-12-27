package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.homeoassist.data.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY name")
    fun observePatients(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients")
    suspend fun getAllPatients(): List<PatientEntity>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getPatient(id: Long): PatientEntity?

    @Query("SELECT * FROM patients WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' OR LOWER(patientNumber) LIKE '%' || LOWER(:query) || '%' ORDER BY name")
    suspend fun searchPatients(query: String): List<PatientEntity>

    @Insert
    suspend fun insertPatient(patient: PatientEntity): Long

    @Insert
    suspend fun insertAll(patients: List<PatientEntity>)

    @Query("DELETE FROM patients")
    suspend fun deleteAll()

    @Query("DELETE FROM patients WHERE id = :id")
    suspend fun deletePatient(id: Long)

    @Update
    suspend fun updatePatient(patient: PatientEntity)

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun count(): Int
}
