package com.example.hydrotrack.domain.calculator

object WaterIntakeCalculator {
    /**
     * Calculates the daily water intake goal in liters.
     *
     * @param weightKg User's weight in kilograms.
     * @param activityLevel User's activity level ("Low", "Medium", "High").
     * @param isHighTemperature True if the weather/environment is hot.
     * @return The recommended daily water intake in liters.
     */
    fun calculateDailyGoal(
        weightKg: Float,
        activityLevel: String,
        isHighTemperature: Boolean
    ): Float {
        // Base calculation: 33ml per kg of body weight
        var dailyWaterLiters = weightKg * 0.033f

        // Enhancement: Increase intake if activity level is high
        // Adding 0.5 liters (500ml) for high physical activity
        if (activityLevel.equals("High", ignoreCase = true)) {
            dailyWaterLiters += 0.5f
        }

        // Enhancement: Increase intake if temperature is high
        // Adding 0.5 liters (500ml) for hot environmental conditions
        if (isHighTemperature) {
            dailyWaterLiters += 0.5f
        }

        // Round the result to 2 decimal places (e.g., 2.35 liters) for clean presentation
        return Math.round(dailyWaterLiters * 100) / 100f
    }
}
