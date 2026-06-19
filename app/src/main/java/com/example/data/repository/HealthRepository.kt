package com.example.data.repository

import com.example.data.db.UserDao
import com.example.data.db.MeasurementDao
import com.example.data.db.OcrScanDao
import com.example.data.db.UserEntity
import com.example.data.db.MeasurementEntity
import com.example.data.db.OcrScanEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HealthRepository(
    private val userDao: UserDao,
    private val measurementDao: MeasurementDao,
    private val ocrScanDao: OcrScanDao
) {
    // Collect user flow; emit empty template if db hasn't saved one yet
    val userFlow: Flow<UserEntity> = userDao.getUserFlow().map { it ?: UserEntity() }

    suspend fun getUserDirect(): UserEntity {
        return userDao.getUserDirect() ?: UserEntity()
    }

    suspend fun saveUser(user: UserEntity) {
        userDao.insertOrUpdateUser(user)
    }

    val allMeasurementsFlow: Flow<List<MeasurementEntity>> = measurementDao.getAllMeasurementsFlow()

    fun getMeasurementsForIndicatorFlow(indicatorId: String): Flow<List<MeasurementEntity>> {
        return measurementDao.getMeasurementsForIndicatorFlow(indicatorId)
    }

    suspend fun insertMeasurement(measurement: MeasurementEntity) {
        measurementDao.insertMeasurement(measurement)
    }

    suspend fun deleteMeasurement(id: Int) {
        measurementDao.deleteMeasurementById(id)
    }

    suspend fun clearAllData() {
        measurementDao.clearAllMeasurements()
        userDao.insertOrUpdateUser(UserEntity(id = 1)) // reset settings but maintain entry ID 1
    }

    val allScansFlow: Flow<List<OcrScanEntity>> = ocrScanDao.getAllScansFlow()

    suspend fun insertScan(scan: OcrScanEntity) {
        ocrScanDao.insertScan(scan)
    }

    suspend fun deleteScan(id: Int) {
        ocrScanDao.deleteScanById(id)
    }
}
