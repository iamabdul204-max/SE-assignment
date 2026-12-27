package com.example.genuinecheck.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: BrandHistoryEntity)

    @Query("SELECT * FROM brand_history ORDER BY id DESC")
    fun getAllBrandHistoryFlow(): Flow<List<BrandHistoryEntity>>

    @Query("SELECT * FROM brand_history ORDER BY id DESC")
    suspend fun getAllBrandHistory(): List<BrandHistoryEntity>

    @Query("DELETE FROM brand_history")
    suspend fun clearBrandHistory()
}
