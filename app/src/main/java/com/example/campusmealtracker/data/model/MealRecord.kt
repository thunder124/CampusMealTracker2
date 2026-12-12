package com.example.campusmealtracker.data.model

data class MealRecord(
    val id: String,
    val date: String,
    val time: String,
    val mealType: MealType,
    val photoUri: String = "",
    val entries: List<MealFoodEntry> = emptyList()
) {
    val totalCalories: Double get() = entries.sumOf { it.calories }
    val totalCarbs: Double get() = entries.sumOf { it.carbs }
    val totalProtein: Double get() = entries.sumOf { it.protein }
    val totalFat: Double get() = entries.sumOf { it.fat }
}
