package com.example.campusmealtracker.data.repository

import com.example.campusmealtracker.data.model.MealRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

class InMemoryMealRepository(initialRecords: List<MealRecord> = emptyList()) : MealRepository {
    private val _mealsFlow = MutableStateFlow(initialRecords)
    override val mealsFlow: StateFlow<List<MealRecord>> = _mealsFlow.asStateFlow()

    override suspend fun addMeal(record: MealRecord) {
        val current = _mealsFlow.value.toMutableList()
        current.removeAll { it.id == record.id }
        current.add(0, record)
        _mealsFlow.value = current.sortedWith(compareByDescending<MealRecord> { it.date }.thenByDescending { it.time })
    }

    override suspend fun deleteMeal(id: String) {
        _mealsFlow.value = _mealsFlow.value.filterNot { it.id == id }
    }

    override suspend fun seedDemoMonthMeals(today: LocalDate) {
        val demoMeals = DemoMealGenerator.generateDemoMonthMeals(today)
        _mealsFlow.value = demoMeals
    }

    override suspend fun clearAll() {
        _mealsFlow.value = emptyList()
    }
}
