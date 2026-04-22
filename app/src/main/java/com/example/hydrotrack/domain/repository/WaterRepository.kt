package com.example.hydrotrack.domain.repository

import com.example.hydrotrack.domain.model.WaterIntake
import kotlinx.coroutines.flow.Flow

interface WaterRepository {
    fun getDailyWaterIntake(dateInMillis: Long): Flow<List<WaterIntake>>
    suspend fun addWaterIntake(waterIntake: WaterIntake)
}
