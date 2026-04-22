package com.example.hydrotrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.hydrotrack.data.repository.UserPreferencesRepositoryImpl
import com.example.hydrotrack.presentation.home.HomeScreen
import com.example.hydrotrack.presentation.onboarding.OnboardingScreen
import com.example.hydrotrack.presentation.onboarding.OnboardingViewModel
import com.example.hydrotrack.presentation.viewmodel.WaterTrackerViewModel
import com.example.hydrotrack.domain.worker.ReminderManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val userPrefsRepository = UserPreferencesRepositoryImpl(applicationContext)
        val reminderManager = ReminderManager(applicationContext)
        val onboardingViewModel = OnboardingViewModel(userPrefsRepository)
        val waterTrackerViewModel = WaterTrackerViewModel(userPrefsRepository, reminderManager)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val isOnboarded by userPrefsRepository.isOnboarded().collectAsState(initial = false)
                    
                    if (isOnboarded) {
                        HomeScreen(viewModel = waterTrackerViewModel)
                    } else {
                        OnboardingScreen(viewModel = onboardingViewModel)
                    }
                }
            }
        }
    }
}
