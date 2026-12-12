package com.example.campusmealtracker.domain

import com.example.campusmealtracker.data.model.MealRecord

data class DailyMealSummary(
    val date: String,
    val mealCount: Int,
    val totalCalories: Double,
    val totalCarbs: Double,
    val totalProtein: Double,
    val totalFat: Double,
    val meals: List<MealRecord>
)
