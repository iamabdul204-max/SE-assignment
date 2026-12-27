package com.example.genuinecheck.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "brand_security")
data class BrandSecurityEntity(
    @PrimaryKey val id: Int = 1,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val isBiometricEnabled: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutUntilTimestamp: Long = 0L,
    val lastAuthTimestamp: Long = 0L
)
