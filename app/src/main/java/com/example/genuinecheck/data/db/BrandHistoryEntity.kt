package com.example.genuinecheck.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "brand_history")
data class BrandHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val productName: String,
    val brandName: String,
    val category: String = "General",
    val registrationDate: String,
    val lastUpdatedDate: String,
    val action: String = "Registered"
)
