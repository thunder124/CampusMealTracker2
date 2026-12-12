package com.example.campusmealtracker

import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.data.repository.InMemoryMealRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MealRepositoryTest {

    @Test
    fun testMealRecordNutrientCalculations() {
        val entries = listOf(
            MealFoodEntry("쌀밥", 200.0, 294.0, 66.8, 5.2, 0.6),
            MealFoodEntry("제육볶음", 150.0, 322.5, 9.8, 24.3, 20.7)
        )
        val record = MealRecord(
            id = "1",
            date = "2025-02-28",
            time = "12:30",
            mealType = MealType.LUNCH,
            entries = entries
        )

        assertEquals(616.5, record.totalCalories, 0.01)
        assertEquals(76.6, record.totalCarbs, 0.01)
        assertEquals(29.5, record.totalProtein, 0.01)
        assertEquals(21.3, record.totalFat, 0.01)
    }

    @Test
    fun testInMemoryRepositoryOperations() = runBlocking {
        val repo = InMemoryMealRepository()
        assertEquals(0, repo.mealsFlow.value.size)

        val record = MealRecord(
            id = "test-1",
            date = "2025-02-28",
            time = "12:00",
            mealType = MealType.LUNCH,
            entries = listOf(
                MealFoodEntry("쌀밥", 200.0, 294.0, 66.8, 5.2, 0.6)
            )
        )

        repo.addMeal(record)
        assertEquals(1, repo.mealsFlow.value.size)

        repo.seedDemoMonthMeals(LocalDate.of(2025, 2, 28))
        assertTrue(repo.mealsFlow.value.size >= 30)

        repo.deleteMeal(repo.mealsFlow.value.first().id)
        assertTrue(repo.mealsFlow.value.isNotEmpty())

        repo.clearAll()
        assertEquals(0, repo.mealsFlow.value.size)
    }
}
