package com.example.genuinecheck.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ScanHistoryEntity): Long

    @Update
    suspend fun updateHistory(history: ScanHistoryEntity)

    @Query("SELECT * FROM scan_history WHERE isBrandRegistration = 0 ORDER BY timestamp DESC")
    fun getConsumerScanHistoryFlow(): Flow<List<ScanHistoryEntity>>

    @Query("SELECT * FROM scan_history WHERE isBrandRegistration = 0 ORDER BY timestamp DESC")
    suspend fun getConsumerScanHistory(): List<ScanHistoryEntity>

    @Query("SELECT * FROM scan_history WHERE uniqueCode = :uniqueCode AND isBrandRegistration = 0 ORDER BY timestamp DESC")
    suspend fun getScansByCode(uniqueCode: String): List<ScanHistoryEntity>

    @Query("SELECT COUNT(*) FROM scan_history WHERE uniqueCode = :uniqueCode AND isBrandRegistration = 0")
    suspend fun getScanCountByCode(uniqueCode: String): Int

    @Query("DELETE FROM scan_history WHERE isBrandRegistration = 0")
    suspend fun clearScanHistory()
}
