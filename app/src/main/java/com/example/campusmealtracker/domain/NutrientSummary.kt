package com.example.campusmealtracker.domain

data class NutrientSummary(
    val totalCalories: Double,
    val totalCarbs: Double,
    val totalProtein: Double,
    val totalFat: Double,
    val carbCalorieRatio: Double,
    val proteinCalorieRatio: Double,
    val fatCalorieRatio: Double
)
