package com.example.genuinecheck.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BrandSecurityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSecurity(security: BrandSecurityEntity)

    @Query("SELECT * FROM brand_security WHERE id = 1 LIMIT 1")
    suspend fun getSecurity(): BrandSecurityEntity?
}
