package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    suspend fun getUserDirect(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)
}

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM measurements ORDER BY date DESC")
    fun getAllMeasurementsFlow(): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements WHERE indicatorId = :indicatorId ORDER BY date ASC")
    fun getMeasurementsForIndicatorFlow(indicatorId: String): Flow<List<MeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: MeasurementEntity)

    @Query("DELETE FROM measurements WHERE id = :id")
    suspend fun deleteMeasurementById(id: Int)

    @Query("DELETE FROM measurements")
    suspend fun clearAllMeasurements()
}

@Dao
interface OcrScanDao {
    @Query("SELECT * FROM ocr_scans ORDER BY createdAt DESC")
    fun getAllScansFlow(): Flow<List<OcrScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: OcrScanEntity)

    @Query("DELETE FROM ocr_scans WHERE id = :id")
    suspend fun deleteScanById(id: Int)
}
