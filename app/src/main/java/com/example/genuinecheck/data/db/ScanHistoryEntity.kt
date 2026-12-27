package com.example.genuinecheck.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String = "",
    val productName: String,
    val brandName: String,
    val uniqueCode: String,
    val status: String, // "VERIFIED", "SUSPICIOUS", "INVALID"
    val scanType: String = "FIRST SCAN", // "FIRST SCAN", "REPEATED SCAN", "SUSPICIOUS ACTIVITY"
    val scanCount: Int = 1,
    val firstScanTimestamp: Long = System.currentTimeMillis(),
    val latestScanTimestamp: Long = System.currentTimeMillis(),
    val location: String = "Location Not Recorded",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isBrandRegistration: Boolean = false
)
