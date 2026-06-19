package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val firstName: String = "",
    val lastName: String = "",
    val gender: String = "female", // default
    val birthDate: String = "",
    val bloodType: String = "",
    val chronicDiseases: String = "",
    val onboardingCompleted: Boolean = false,
    val registered: Boolean = false,
    val language: String = "en",
    val theme: String = "system",
    val notificationsEnabled: Boolean = true,
    val biometricsEnabled: Boolean = false,
    val units: String = "metric"
)

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val indicatorId: String,
    val value: Double,
    val date: Long, // timestamp
    val notes: String = ""
)

@Entity(tableName = "ocr_scans")
data class OcrScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUri: String?,
    val rawText: String,
    val extractedJson: String, // format: [{"indicatorId":"HGB","value":124.0}]
    val createdAt: Long = System.currentTimeMillis()
)
