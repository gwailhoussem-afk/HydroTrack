package com.example.hydrotrack.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hydrotrack.domain.model.UserProfile
import com.example.hydrotrack.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val userPrefsRepository: UserPreferencesRepository
) : ViewModel() {

    private val _age = MutableStateFlow("")
    val age: StateFlow<String> = _age.asStateFlow()

    private val _weight = MutableStateFlow("")
    val weight: StateFlow<String> = _weight.asStateFlow()

    private val _activityLevel = MutableStateFlow("Medium")
    val activityLevel: StateFlow<String> = _activityLevel.asStateFlow()

    private val _gender = MutableStateFlow("")
    val gender: StateFlow<String> = _gender.asStateFlow()

    private val _ageError = MutableStateFlow(false)
    val ageError: StateFlow<Boolean> = _ageError.asStateFlow()

    private val _weightError = MutableStateFlow(false)
    val weightError: StateFlow<Boolean> = _weightError.asStateFlow()

    fun updateAge(newAge: String) {
        _age.value = newAge
        _ageError.value = false
    }

    fun updateWeight(newWeight: String) {
        _weight.value = newWeight
        _weightError.value = false
    }

    fun updateActivityLevel(newLevel: String) {
        _activityLevel.value = newLevel
    }

    fun updateGender(newGender: String) {
        _gender.value = newGender
    }

    fun saveProfile() {
        val parsedAge = _age.value.toIntOrNull()
        val parsedWeight = _weight.value.toFloatOrNull()

        var isValid = true

        if (parsedAge == null || parsedAge <= 0) {
            _ageError.value = true
            isValid = false
        }
        
        if (parsedWeight == null || parsedWeight <= 0f) {
            _weightError.value = true
            isValid = false
        }

        if (isValid && parsedAge != null && parsedWeight != null) {
            viewModelScope.launch {
                val profile = UserProfile(
                    age = parsedAge,
                    weight = parsedWeight,
                    activityLevel = _activityLevel.value,
                    gender = _gender.value.ifBlank { null }
                )
                userPrefsRepository.saveUserProfile(profile)
            }
        }
    }
}
