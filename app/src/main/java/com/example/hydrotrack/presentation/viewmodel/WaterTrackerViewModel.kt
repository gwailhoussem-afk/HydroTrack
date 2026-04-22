package com.example.hydrotrack.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hydrotrack.domain.calculator.WaterIntakeCalculator
import com.example.hydrotrack.domain.repository.UserPreferencesRepository
import com.example.hydrotrack.domain.worker.ReminderManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WaterTrackerViewModel(
    private val userPrefsRepository: UserPreferencesRepository,
    private val reminderManager: ReminderManager
) : ViewModel() {

    private val _consumedWaterMl = MutableStateFlow(0)
    val consumedWaterMl: StateFlow<Int> = _consumedWaterMl.asStateFlow()

    private val _dailyGoalMl = MutableStateFlow(2500) // Default 2.5L
    val dailyGoalMl: StateFlow<Int> = _dailyGoalMl.asStateFlow()

    init {
        viewModelScope.launch {
            userPrefsRepository.getUserProfile().collect { profile ->
                if (profile != null) {
                    val goalLiters = WaterIntakeCalculator.calculateDailyGoal(
                        weightKg = profile.weight,
                        activityLevel = profile.activityLevel,
                        isHighTemperature = false
                    )
                    _dailyGoalMl.value = (goalLiters * 1000).toInt()
                }
            }
        }
    }

    fun addWater(amountMl: Int) {
        _consumedWaterMl.value += amountMl
    }

    val notificationsEnabled: StateFlow<Boolean> = userPrefsRepository.getNotificationsEnabled()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            userPrefsRepository.setNotificationsEnabled(enabled)
            if (enabled) {
                reminderManager.scheduleWaterReminders()
            } else {
                reminderManager.cancelWaterReminders()
            }
        }
    }
}
