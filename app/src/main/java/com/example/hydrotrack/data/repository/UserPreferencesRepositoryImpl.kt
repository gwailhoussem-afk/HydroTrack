package com.example.hydrotrack.data.repository

import android.content.Context
import com.example.hydrotrack.domain.model.UserProfile
import com.example.hydrotrack.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferencesRepositoryImpl(context: Context) : UserPreferencesRepository {
    private val sharedPreferences = context.getSharedPreferences("hydrotrack_prefs", Context.MODE_PRIVATE)

    private val _userProfileFlow = MutableStateFlow(getProfileFromPrefs())
    private val _onboardedFlow = MutableStateFlow(sharedPreferences.getBoolean("is_onboarded", false))
    private val _notificationsEnabledFlow = MutableStateFlow(sharedPreferences.getBoolean("notifications_enabled", false))

    override fun getUserProfile(): Flow<UserProfile?> = _userProfileFlow.asStateFlow()

    override suspend fun saveUserProfile(profile: UserProfile) {
        sharedPreferences.edit()
            .putInt("age", profile.age)
            .putFloat("weight", profile.weight)
            .putString("activity_level", profile.activityLevel)
            .putString("gender", profile.gender)
            .putBoolean("is_onboarded", true)
            .apply()
            
        _userProfileFlow.value = profile
        _onboardedFlow.value = true
    }

    override fun isOnboarded(): Flow<Boolean> = _onboardedFlow.asStateFlow()

    override fun getNotificationsEnabled(): Flow<Boolean> = _notificationsEnabledFlow.asStateFlow()

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("notifications_enabled", enabled).apply()
        _notificationsEnabledFlow.value = enabled
    }

    private fun getProfileFromPrefs(): UserProfile? {
        val age = sharedPreferences.getInt("age", -1)
        if (age == -1) return null
        return UserProfile(
            age = age,
            weight = sharedPreferences.getFloat("weight", 0f),
            activityLevel = sharedPreferences.getString("activity_level", "Medium") ?: "Medium",
            gender = sharedPreferences.getString("gender", null)
        )
    }
}
