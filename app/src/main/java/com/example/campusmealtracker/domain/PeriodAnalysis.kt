package com.example.campusmealtracker.domain

import com.example.campusmealtracker.data.model.MealType

data class PeriodAnalysis(
    val days: Int,
    val totalCalories: Double,
    val averageDailyCalories: Double,
    val totalCarbs: Double,
    val totalProtein: Double,
    val totalFat: Double,
    val carbCalorieRatio: Double,
    val proteinCalorieRatio: Double,
    val fatCalorieRatio: Double,
    val mealTypeStats: Map<MealType, MealTypeStats>
)

data class MealTypeStats(
    val totalCalories: Double,
    val totalCarbs: Double,
    val totalProtein: Double,
    val totalFat: Double
)
