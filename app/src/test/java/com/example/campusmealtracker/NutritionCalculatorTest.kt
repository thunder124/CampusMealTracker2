package com.example.campusmealtracker

import com.example.campusmealtracker.data.model.FoodInfo
import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.domain.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class NutritionCalculatorTest {

    @Test
    fun testCalculateEntry() {
        val food = FoodInfo(1, "쌀밥", "주식", 147.0, 33.4, 2.6, 0.3)
        
        // 200g
        val entry = NutritionCalculator.calculateEntry(food, 200.0)
        assertEquals(294.0, entry.calories, 0.01)
        assertEquals(66.8, entry.carbs, 0.01)
        assertEquals(5.2, entry.protein, 0.01)
        assertEquals(0.6, entry.fat, 0.01)

        // 0g or negative
        val zeroEntry = NutritionCalculator.calculateEntry(food, -50.0)
        assertEquals(0.0, zeroEntry.calories, 0.01)
    }

    @Test
    fun testSummarizeNutrients() {
        val entries = listOf(
            MealFoodEntry("쌀밥", 200.0, 294.0, 66.8, 5.2, 0.6),
            MealFoodEntry("제육볶음", 150.0, 322.5, 9.8, 24.3, 20.7)
        )
        val summary = NutritionCalculator.summarizeNutrients(entries)

        assertEquals(616.5, summary.totalCalories, 0.01)
        assertEquals(76.6, summary.totalCarbs, 0.01)
        assertEquals(29.5, summary.totalProtein, 0.01)
        assertEquals(21.3, summary.totalFat, 0.01)

        // Macros calculation: Carbs(76.6*4=306.4), Pro(29.5*4=118.0), Fat(21.3*9=191.7) = Total(616.1)
        // Note: ratios might slightly differ due to rounding in each step, testing basic logic.
        val totalMacroCals = (76.6 * 4) + (29.5 * 4) + (21.3 * 9)
        assertEquals(306.4 / totalMacroCals * 100, summary.carbCalorieRatio, 0.5)
        assertEquals(118.0 / totalMacroCals * 100, summary.proteinCalorieRatio, 0.5)
        assertEquals(191.7 / totalMacroCals * 100, summary.fatCalorieRatio, 0.5)
    }

    @Test
    fun testAnalyzePeriod() {
        val records = listOf(
            MealRecord("1", "2025-02-28", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("A", 100.0, 500.0, 50.0, 30.0, 20.0))),
            MealRecord("2", "2025-02-27", "18:00", MealType.DINNER, "", listOf(MealFoodEntry("B", 100.0, 400.0, 40.0, 20.0, 10.0))),
            MealRecord("3", "2025-02-20", "08:00", MealType.BREAKFAST, "", listOf(MealFoodEntry("C", 100.0, 300.0, 30.0, 10.0, 5.0))) // Out of 7 days
        )

        val targetDate = LocalDate.of(2025, 2, 28)
        val analysis = NutritionCalculator.analyzePeriod(records, targetDate, 7)

        // Only records 1 and 2 should be included
        assertEquals(900.0, analysis.totalCalories, 0.01)
        assertEquals(90.0, analysis.totalCarbs, 0.01)
        assertEquals(50.0, analysis.totalProtein, 0.01)
        assertEquals(30.0, analysis.totalFat, 0.01)
        
        // MealType stats
        assertEquals(500.0, analysis.mealTypeStats[MealType.LUNCH]?.totalCalories ?: 0.0, 0.01)
        assertEquals(400.0, analysis.mealTypeStats[MealType.DINNER]?.totalCalories ?: 0.0, 0.01)
        assertEquals(0.0, analysis.mealTypeStats[MealType.BREAKFAST]?.totalCalories ?: 0.0, 0.01)
    }
}
