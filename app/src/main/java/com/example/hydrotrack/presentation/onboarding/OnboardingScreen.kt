package com.example.hydrotrack.presentation.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hydrotrack.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel
) {
    val age by viewModel.age.collectAsState()
    val weight by viewModel.weight.collectAsState()
    val activityLevel by viewModel.activityLevel.collectAsState()
    val gender by viewModel.gender.collectAsState()
    val ageError by viewModel.ageError.collectAsState()
    val weightError by viewModel.weightError.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    val activityOptions = listOf(
        stringResource(R.string.activity_low), 
        stringResource(R.string.activity_medium), 
        stringResource(R.string.activity_high)
    )
    val activityKeys = listOf("Low", "Medium", "High")

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.onboarding_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(
            value = age,
            onValueChange = { viewModel.updateAge(it) },
            label = { Text(stringResource(R.string.age)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = ageError,
            supportingText = { if (ageError) Text(stringResource(R.string.error_invalid_age)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = weight,
            onValueChange = { viewModel.updateWeight(it) },
            label = { Text(stringResource(R.string.weight)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = weightError,
            supportingText = { if (weightError) Text(stringResource(R.string.error_invalid_weight)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = activityOptions[activityKeys.indexOf(activityLevel).takeIf { it >= 0 } ?: 1],
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.activity_level)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                activityOptions.forEachIndexed { index, selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            viewModel.updateActivityLevel(activityKeys[index])
                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = gender,
            onValueChange = { viewModel.updateGender(it) },
            label = { Text(stringResource(R.string.gender_optional)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { viewModel.saveProfile() },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(text = stringResource(R.string.start), style = MaterialTheme.typography.titleMedium)
        }
    }
}
