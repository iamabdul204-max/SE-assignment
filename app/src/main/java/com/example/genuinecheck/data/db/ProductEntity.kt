package com.example.genuinecheck.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val uniqueCode: String,
    val signature: String,
    val name: String,
    val brand: String,
    val category: String,
    val sealFormat: String = "QR Code",
    val description: String = "",
    val price: String = "",
    val quantity: String = "",
    val countryOfOrigin: String = "India",
    val manufacturingDate: String = "",
    val expiryDate: String = "",
    val batchNumber: String = "",
    val serialNumber: String = "",
    val manufacturerDetails: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
