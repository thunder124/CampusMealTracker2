package com.example.campusmealtracker.data.repository

import com.example.campusmealtracker.data.model.MealRecord
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

interface MealRepository {
    val mealsFlow: StateFlow<List<MealRecord>>
    suspend fun addMeal(record: MealRecord)
    suspend fun deleteMeal(id: String)
    suspend fun seedDemoMonthMeals(today: LocalDate)
    suspend fun clearAll()
}
