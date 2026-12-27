package com.example.genuinecheck.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val companyName: String,
    val email: String?,
    val phone: String?,
    val passwordHash: String,
    val status: String = "pending",
    val rejectionReason: String? = null,
    val documentFilename: String? = null,
    val createdAt: String
)
