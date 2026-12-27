package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.homeoassist.data.entity.FavouriteRemedyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteRemedyDao {
    @Query("SELECT * FROM favourite_remedies ORDER BY remedyName")
    fun observeAll(): Flow<List<FavouriteRemedyEntity>>

    @Query("SELECT * FROM favourite_remedies ORDER BY remedyName")
    suspend fun getAll(): List<FavouriteRemedyEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favourite: FavouriteRemedyEntity): Long

    @Insert
    suspend fun insertAll(favourites: List<FavouriteRemedyEntity>)

    @Query("DELETE FROM favourite_remedies WHERE remedyName = :remedyName")
    suspend fun deleteByName(remedyName: String)

    @Query("DELETE FROM favourite_remedies")
    suspend fun deleteAll()
}
