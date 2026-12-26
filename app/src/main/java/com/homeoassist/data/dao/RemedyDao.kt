package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.homeoassist.data.entity.RemedyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RemedyDao {
    @Query("SELECT * FROM remedies ORDER BY name")
    fun observeRemedies(): Flow<List<RemedyEntity>>

    @Query("SELECT * FROM remedies ORDER BY name")
    suspend fun getAllRemedies(): List<RemedyEntity>

    @Query("SELECT * FROM remedies WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' OR LOWER(aliases) LIKE '%' || LOWER(:query) || '%' ORDER BY name")
    suspend fun searchRemedies(query: String): List<RemedyEntity>

    @Query("SELECT * FROM remedies WHERE id = :id")
    suspend fun getRemedy(id: Long): RemedyEntity?

    @Query("SELECT * FROM remedies WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): List<RemedyEntity>

    @Insert
    suspend fun insertAll(remedies: List<RemedyEntity>)

    @Update
    suspend fun updateRemedy(remedy: RemedyEntity)

    @Query("SELECT COUNT(*) FROM remedies")
    suspend fun count(): Int

    @Query("DELETE FROM remedies")
    suspend fun deleteAll()
}
